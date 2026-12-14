package AnimalSystem.manager;

import AnimalSystem.enums.IncidentStatus;
import AnimalSystem.exception.InvalidIncidentException;
import AnimalSystem.exception.TeamAssignException;
import AnimalSystem.model.RescueIncident;
import AnimalSystem.model.RescueTeam;
import AnimalSystem.service.PriorityScoreCalculator;
import AnimalSystem.service.TeamMatcher;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;

public class IncidentManager {


    private final Map<String, RescueIncident> incidents = Collections.synchronizedMap(new LinkedHashMap<>());
    private final Map<String, RescueTeam> teams = Collections.synchronizedMap(new LinkedHashMap<>());
    private final PriorityScoreCalculator priorityCalculator = new PriorityScoreCalculator();
    private final AtomicInteger incidentIdCounter = new AtomicInteger(0);

    private InvalidIncidentException invalid(String message) {
        System.err.println(message);
        return new InvalidIncidentException(message);
    }

    private TeamAssignException assignError(String message) {
        System.err.println(message);
        return new TeamAssignException(message);
    }

    public synchronized void registerIncident(RescueIncident incident) throws InvalidIncidentException {
        if (incident == null) throw invalid("Incident record cannot be null.");
        if (incident.getIncidentId() == null || incident.getIncidentId().trim().isEmpty()) {
            throw invalid("Incident ID cannot be empty.");
        }
        if (incidents.containsKey(incident.getIncidentId())) {
            throw invalid("Duplicate Incident ID rejected: " + incident.getIncidentId());
        }
        if (incident.getAnimalCount() <= 0) throw invalid("Animal count must be at least 1.");
        if (incident.getLocation() == null || incident.getLocation().trim().isEmpty()) {
            throw invalid("Location cannot be empty.");
        }
        if (incident.getReporter() != null) {
            String phoneDigits = incident.getReporter().getPhone() != null
                    ? incident.getReporter().getPhone().replaceAll("\\D", "")
                    : "";
            if (phoneDigits.length() != 10) {
                throw invalid("Phone number must contain exactly 10 digits. Provided: " + incident.getReporter().getPhone());
            }
        }

        trackMaxId(incident.getIncidentId());
        priorityCalculator.evaluate(incident);
        if (incident.getStatus() == IncidentStatus.REPORTED) {
            incident.updateStatus(IncidentStatus.PENDING);
        }
        incidents.put(incident.getIncidentId(), incident);
    }

    public String nextIncidentId() {
        return "INC-" + incidentIdCounter.incrementAndGet();
    }

    private void trackMaxId(String incidentId) {
        if (incidentId != null && incidentId.startsWith("INC-")) {
            try {
                int num = Integer.parseInt(incidentId.substring(4));
                incidentIdCounter.updateAndGet(current -> Math.max(current, num));
            } catch (NumberFormatException ignored) {}
        }
    }

    public synchronized void registerTeam(RescueTeam team) throws InvalidIncidentException {
        if (team == null) throw invalid("Team cannot be null.");
        if (team.getTeamId() == null || team.getTeamId().trim().isEmpty()) {
            throw invalid("Team ID cannot be empty.");
        }
        if (teams.containsKey(team.getTeamId())) {
            throw invalid("Duplicate Team ID rejected: " + team.getTeamId());
        }
        if (team.getTeamName() == null || team.getTeamName().trim().isEmpty()) {
            throw invalid("Team name cannot be empty.");
        }
        if (team.getMaxWorkload() <= 0) {
            throw invalid("Team workload capacity must be at least 1.");
        }
        teams.put(team.getTeamId(), team);
    }

    public List<RescueTeam> findSuitableTeamsConcurrently(RescueIncident incident) {
        if (incident == null) return Collections.emptyList();
        List<RescueTeam> allTeams = getAllTeams();
        List<CompletableFuture<RescueTeam>> futures = new ArrayList<>();
        for (RescueTeam team : allTeams) {
            // Start a separate matching task for each team.
            CompletableFuture<RescueTeam> future = CompletableFuture.supplyAsync(() -> {
                List<RescueTeam> matches = TeamMatcher.findSuitableTeams(incident, List.of(team));
                if (matches.isEmpty()) return null;
                return matches.get(0);
            });
            futures.add(future);
        }
        List<RescueTeam> suitable = new ArrayList<>();
        // Wait for every task and collect matching teams.
        for (CompletableFuture<RescueTeam> future : futures) {
            RescueTeam team = future.join();
            if (team != null) suitable.add(team);
        }
        suitable.sort((a, b) -> Integer.compare(a.getOngoingIncidents().size(), b.getOngoingIncidents().size()));
        return suitable;
    }

    public void recalculatePrioritiesConcurrently() {
        List<RescueIncident> pending = getAllPendingIncidents();
        List<CompletableFuture<Void>> futures = new ArrayList<>();
        for (RescueIncident inc : pending) {
            CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                try {
                    priorityCalculator.evaluate(inc);
                } catch (InvalidIncidentException e) {
                    System.err.println("Priority recalculation skipped for " + inc.getIncidentId() + ": " + e.getMessage());
                }
            });
            futures.add(future);
        }
        for (CompletableFuture<Void> future : futures) {
            future.join();
        }
    }

    public synchronized boolean assignTeamToIncident(String incidentId, RescueTeam team) throws TeamAssignException {
        RescueIncident incident = incidents.get(incidentId);
        if (incident == null) throw assignError("Incident not found: " + incidentId);
        if (team == null) throw assignError("Target team cannot be null.");
        if (incident.getStatus() != IncidentStatus.PENDING && incident.getStatus() != IncidentStatus.REPORTED) {
            throw assignError("Only pending incidents can be assigned.");
        }
        if (!team.isAvailable()) {
            throw assignError("Team is unavailable or has reached maximum workload capacity.");
        }

        List<RescueTeam> suitable = TeamMatcher.findSuitableTeams(incident, List.of(team));
        if (suitable.isEmpty()) {
            throw assignError("Team does not support required species, skills, or equipment for incident " + incidentId);
        }

        incident.assignTeam(team);
        team.assignIncident(incidentId);
        return true;
    }

    public synchronized boolean updateIncidentStatus(String incidentId, IncidentStatus newStatus) throws InvalidIncidentException {
        RescueIncident incident = incidents.get(incidentId);
        if (incident == null) return false;
        if (newStatus == null) throw invalid("New status cannot be null.");
        IncidentStatus currentStatus = incident.getStatus();

        if (newStatus == IncidentStatus.PENDING && currentStatus == IncidentStatus.ASSIGNED) {
            RescueTeam currentTeam = incident.getAssignedTeam();
            if (currentTeam != null) currentTeam.completeIncident(incidentId);
            incident.setAssignedTeamDirectly(null);
            incident.updateStatus(IncidentStatus.PENDING);
            return true;
        }

        if (!currentStatus.canTransitionTo(newStatus)) {
            throw invalid(String.format("Cannot transition incident %s from %s to %s", incidentId, currentStatus, newStatus));
        }

        incident.updateStatus(newStatus);
        if (newStatus.isTerminal() && incident.getAssignedTeam() != null) {
            incident.getAssignedTeam().completeIncident(incidentId);
        }
        return true;
    }

    public RescueIncident getIncident(String incidentId) { return incidents.get(incidentId); }
    public RescueTeam getTeam(String teamId) { return teams.get(teamId); }

    public List<RescueIncident> getAllIncidents() {
        synchronized (incidents) {
            List<RescueIncident> list = new ArrayList<>(incidents.values());
            list.sort((a, b) -> Integer.compare(b.getPriorityScore(), a.getPriorityScore()));
            return list;
        }
    }

    public List<RescueTeam> getAllTeams() { synchronized (teams) { return new ArrayList<>(teams.values()); } }

    public List<RescueIncident> getAllPendingIncidents() {
        synchronized (incidents) {
            List<RescueIncident> pending = new ArrayList<>();
            for (RescueIncident i : incidents.values()) {
                if (i.isPending()) pending.add(i);
            }
            pending.sort((a, b) -> Integer.compare(b.getPriorityScore(), a.getPriorityScore()));
            return pending;
        }
    }
}
