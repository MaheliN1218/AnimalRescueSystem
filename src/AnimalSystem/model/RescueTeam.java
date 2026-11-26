package AnimalSystem.model;

import AnimalSystem.enums.TeamStatus;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class RescueTeam {
    private String teamId;
    private String teamName;
    private int maxWorkload;
    private Set<String> rescueSkills = new HashSet<>();
    private List<String> ongoingIncidents = new ArrayList<>();
    private TeamStatus status;

    public RescueTeam(String teamId, String teamName, int maxWorkload, TeamStatus status) {
        this.teamId = teamId;
        this.teamName = teamName;
        this.maxWorkload = maxWorkload;
        this.status = status;
    }

    public boolean isAvailable() {
        if (this.status == TeamStatus.UNAVAILABLE) {
            return false;
        }
        if (this.ongoingIncidents.size() >= this.maxWorkload) {
            return false;
        }
        return true;
    }

    public void assignIncident(String incidentId) {
        if (incidentId != null && !this.ongoingIncidents.contains(incidentId)) {
            this.ongoingIncidents.add(incidentId);
        }
        if (this.ongoingIncidents.size() >= this.maxWorkload) {
            this.status = TeamStatus.ASSIGNED;
        }
    }

    public void completeIncident(String incidentId) {
        this.ongoingIncidents.remove(incidentId);
        if (this.status == TeamStatus.ASSIGNED && this.ongoingIncidents.size() < this.maxWorkload) {
            this.status = TeamStatus.AVAILABLE;
        }
    }

    public void addSkill(String skill) {
        if (skill != null && !skill.trim().isEmpty()) {
            this.rescueSkills.add(skill.trim());
        }
    }

    public String getTeamId() {
        return this.teamId;
    }

    public String getTeamName() {
        return this.teamName;
    }

    public int getMaxWorkload() {
        return this.maxWorkload;
    }

    public Set<String> getRescueSkills() {
        return this.rescueSkills;
    }

    public List<String> getOngoingIncidents() {
        return this.ongoingIncidents;
    }

    public TeamStatus getStatus() {
        return this.status;
    }

    public void setStatus(TeamStatus status) {
        this.status = status;
    }
}