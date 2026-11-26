package AnimalSystem.manager;

import AnimalSystem.enums.IncidentStatus;
import AnimalSystem.service.PriorityScoreCalculator;
import AnimalSystem.model.RescueIncident;
import AnimalSystem.model.RescueTeam;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class IncidentManager {
    private final Map<String, RescueIncident> incidents = new LinkedHashMap<>();
    private final Map<String, RescueTeam> teams = new LinkedHashMap<>();

    private final PriorityScoreCalculator priorityCalculator = new PriorityScoreCalculator();

    public void registerIncident(RescueIncident incident) {
        if (incident == null) {
            return;
        }

        priorityCalculator.evaluate(incident);

        if (incident.getStatus() == IncidentStatus.REPORTED) {
            incident.updateStatus(IncidentStatus.PENDING);
        }
        incidents.put(incident.getIncidentId(), incident);
    }

    public void registerTeam(RescueTeam team) {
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
        return new ArrayList<>(incidents.values());
    }

    public List<RescueTeam> getAllTeams() {
        return new ArrayList<>(teams.values());
    }

    public List<RescueIncident> getAllPendingIncidents() {
        List<RescueIncident> pending = new ArrayList<>();
        for (RescueIncident i : incidents.values()) {
            if (i.isPending()) {
                pending.add(i);
            }
        }
        return pending;
    }

    public void autoMatchPendingIncidents() {
        List<RescueIncident> pending = getAllPendingIncidents();
        pending.sort(Comparator.comparingInt(RescueIncident::getPriorityScore).reversed());

        for (RescueIncident incident : pending) {
            List<RescueTeam> suitable =
                    findSuitableTeams(incident, new ArrayList<>(teams.values()));
            if (!suitable.isEmpty()) {
                RescueTeam chosen = suitable.get(0);
                incident.assignTeam(chosen);
                chosen.assignIncident(incident.getIncidentId());
            }
        }
    }

    private static List<RescueTeam> findSuitableTeams(RescueIncident incident, List<RescueTeam> rescueTeams) {
        List<RescueTeam> suitable = new ArrayList<>();
        if (incident == null || rescueTeams == null) {
            return suitable;
        }

        for (RescueTeam team : rescueTeams) {
            if (team != null && team.isAvailable()) {
                suitable.add(team);
            }
        }
        return suitable;
    }
}