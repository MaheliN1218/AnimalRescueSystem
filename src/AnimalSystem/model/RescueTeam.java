package AnimalSystem.model;

import AnimalSystem.enums.TeamStatus;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class RescueTeam {
    private String teamId;
    private String teamName;
    private int MaxWorkload;
    private Set<String> rescueSkills = new HashSet<>();
    private List<String> ongoingIncidents = new ArrayList<>();
    private TeamStatus status;

    public RescueTeam(String teamId, String teamName, int MaxWorkload, TeamStatus status) {
        this.teamId = teamId;
        this.teamName = teamName;
        this.MaxWorkload = MaxWorkload;
        this.status = status;
    }

    public boolean isAvailable() {
        if (this.status == TeamStatus.UNAVAILABLE) {
            return false;
        }
        if (ongoingIncidents.size() >= MaxWorkload) {
            return false;
        }
        return true;
    }

    public void assignIncident(String incidentId) {
        if (!ongoingIncidents.contains(incidentId)) {
            ongoingIncidents.add(incidentId);
        }
        if (ongoingIncidents.size() >= MaxWorkload) {
            status = TeamStatus.ASSIGNED;
        }
    }
}