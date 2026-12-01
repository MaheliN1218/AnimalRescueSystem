package AnimalSystem.manager;

import AnimalSystem.enums.IncidentStatus;
import AnimalSystem.exception.InvalidIncidentException;
import AnimalSystem.model.RescueIncident;
import AnimalSystem.model.RescueTeam;
import AnimalSystem.service.PriorityScoreCalculator;
import AnimalSystem.service.TeamMatcher;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class IncidentManager {
    private final Map<String, RescueIncident> incidents = Collections.synchronizedMap(new LinkedHashMap<>());
    private final Map<String, RescueTeam> teams = Collections.synchronizedMap(new LinkedHashMap<>());

    private final PriorityScoreCalculator priorityCalculator = new PriorityScoreCalculator();

    public synchronized void registerIncident(RescueIncident incident) throws InvalidIncidentException {
        if (incident == null) {
            throw new InvalidIncidentException("Incident record cannot be null.");
        }

        if (incident.getIncidentId() == null || incident.getIncidentId().trim().isEmpty()) {
            throw new InvalidIncidentException("Incident ID is required and cannot be empty.");
        }

        if (incident.getAnimalCount() <= 0) {
            throw new InvalidIncidentException("Animal count must be at least 1. Provided: " + incident.getAnimalCount());
        }

        if (incident.getLocation() == null || incident.getLocation().trim().isEmpty()) {
            throw new InvalidIncidentException("Incident location is required.");
        }

        if (incident.getReporter() != null) {
            String phoneDigits = incident.getReporter().getPhone() != null
                    ? incident.getReporter().getPhone().replaceAll("\\D", "")
                    : "";
            if (phoneDigits.length() != 10) {
                throw new InvalidIncidentException("Phone number must contain exactly 10 digits. Provided: " + incident.getReporter().getPhone());
            }
        }

        priorityCalculator.evaluate(incident);

        if (incident.getStatus() == IncidentStatus.REPORTED) {
            incident.updateStatus(IncidentStatus.PENDING);
        }
        incidents.put(incident.getIncidentId(), incident);
    }

    public void processIncidentsConcurrently(List<RescueIncident> reports) {
        if (reports == null || reports.isEmpty()) {
            return;
        }

        List<Thread> workers = new ArrayList<>();

        for (RescueIncident incident : reports) {
            Thread worker = new Thread(() -> {
                String threadName = Thread.currentThread().getName();


                try {
                    registerIncident(incident);
                    System.out.printf(" Completed incident: %s | Priority: %s (%d pts)%n", incident.getIncidentId(),
                            incident.getPriorityLevel(), incident.getPriorityScore());
                } catch (InvalidIncidentException e) {
                    System.err.printf("[%s] Validation failed for %s: %s%n",
                            threadName, incident.getIncidentId(), e.getMessage());
                }
            });

            workers.add(worker);
            worker.start();
        }

        for (Thread worker : workers) {
            try {
                worker.join();
            } catch (InterruptedException e) {
                System.err.println("Thread execution interrupted: " + e.getMessage());
                Thread.currentThread().interrupt();
            }
        }
    }

    public synchronized void registerTeam(RescueTeam team) {
        if (team != null) {
            teams.put(team.getTeamId(), team);
        }
    }

    public RescueIncident getIncident(String incidentId) {
        return incidents.get(incidentId);
    }

    public RescueTeam getTeam(String teamId) {
        return teams.get(teamId);
    }

    public List<RescueIncident> getAllIncidents() {
        synchronized (incidents) {
            return new ArrayList<>(incidents.values());
        }
    }

    public List<RescueTeam> getAllTeams() {
        synchronized (teams) {
            return new ArrayList<>(teams.values());
        }
    }

    public List<RescueIncident> getAllPendingIncidents() {
        List<RescueIncident> pending = new ArrayList<>();
        synchronized (incidents) {
            for (RescueIncident i : incidents.values()) {
                if (i.isPending()) {
                    pending.add(i);
                }
            }
        }
        return pending;
    }

    public synchronized void autoMatchPendingIncidents() {
        List<RescueIncident> pending = getAllPendingIncidents();
        pending.sort(Comparator.comparingInt(RescueIncident::getPriorityScore).reversed());

        int matchCount = 0;
        for (RescueIncident incident : pending) {
            List<RescueTeam> suitable = TeamMatcher.findSuitableTeams(incident, getAllTeams());
            if (suitable.isEmpty() == false) {
                RescueTeam chosen = suitable.get(0);
                incident.assignTeam(chosen);
                chosen.assignIncident(incident.getIncidentId());
                incident.updateStatus(IncidentStatus.ASSIGNED);
                matchCount++;

                // Console output for team assignment tracking
                System.out.printf("[Team Assigned] Incident %s (Priority: %s, Score: %d) -> Assigned to Team %s (%s)%n",
                        incident.getIncidentId(), incident.getPriorityLevel(), incident.getPriorityScore(),
                        chosen.getTeamId(), chosen.getTeamName());
            } else {
                System.out.printf("[Pending Queue] No available team for Incident %s (Priority: %s)%n",
                        incident.getIncidentId(), incident.getPriorityLevel());
            }
        }
        System.out.printf("Auto-matching finished. %d total team assignments completed.%n%n", matchCount);
    }

    public synchronized boolean updateIncidentStatus(String incidentId, IncidentStatus newStatus) {
        RescueIncident incident = incidents.get(incidentId);
        if (incident == null || newStatus == null) {
            return false;
        }

        incident.updateStatus(newStatus);

        // Free team capacity if incident is completed or cancelled
        if ((newStatus == IncidentStatus.RESOLVED || newStatus == IncidentStatus.CANCELLED)
                && incident.getAssignedTeam() != null) {
            incident.getAssignedTeam().completeIncident(incidentId);
        }
        return true;
    }}