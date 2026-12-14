package AnimalSystem.model;

import AnimalSystem.enums.AnimalType;
import AnimalSystem.enums.TeamStatus;
import AnimalSystem.service.Assignable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class RescueTeam implements Assignable {
    private String teamId;
    private String teamName;
    private int maxWorkload;
    private Set<AnimalType> supportedAnimalTypes = new HashSet<>();
    private Set<String> rescueSkills = new HashSet<>();
    private List<Equipment> equipmentList = new ArrayList<>();
    private List<TeamMember> members = new ArrayList<>();
    private List<String> ongoingIncidents = new ArrayList<>();
    private TeamStatus status;

    public RescueTeam(String teamId, String teamName, int maxWorkload, TeamStatus status) {
        if (teamId == null || !teamId.matches("T-[1-9][0-9]*")) {
            throw new IllegalArgumentException("Invalid Team ID. Use T-1 format.");
        }
        this.teamId = teamId;

        this.teamName = teamName;
        this.maxWorkload = maxWorkload;
        this.status = status;
    }

    public boolean isAvailable() {
        if (this.status == TeamStatus.UNAVAILABLE) return false;
        return this.ongoingIncidents.size() < this.maxWorkload;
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

    public void addSupportedAnimalType(AnimalType type) {
        if (type != null) this.supportedAnimalTypes.add(type);
    }

    public void addSkill(String skill) {
        if (skill != null && !skill.trim().isEmpty()) {
            this.rescueSkills.add(skill.trim().toLowerCase());
        }
    }

    public void addEquipment(Equipment equipment) {
        if (equipment != null) this.equipmentList.add(equipment);
    }

    public void addMember(TeamMember member) {
        if (member != null) this.members.add(member);
    }

    public boolean hasEquipment(String equipmentName) {
        if (equipmentName == null) return false;
        for (Equipment eq : equipmentList) {
            if (eq.getName().equalsIgnoreCase(equipmentName.trim())) return true;
        }
        return false;
    }

    public boolean hasSkill(String skillName) {
        if (skillName == null) return false;
        return rescueSkills.contains(skillName.trim().toLowerCase());
    }

    public String getTeamId() { return this.teamId; }
    public String getTeamName() { return this.teamName; }
    public int getMaxWorkload() { return this.maxWorkload; }
    public TeamStatus getStatus() { return this.status; }
    public void setStatus(TeamStatus status) { this.status = status; }

    public Set<AnimalType> getSupportedAnimalTypes() { return Collections.unmodifiableSet(supportedAnimalTypes); }
    public Set<String> getRescueSkills() { return Collections.unmodifiableSet(rescueSkills); }
    public List<Equipment> getEquipmentList() { return Collections.unmodifiableList(equipmentList); }
    public List<TeamMember> getMembers() { return Collections.unmodifiableList(members); }
    public List<String> getOngoingIncidents() { return Collections.unmodifiableList(ongoingIncidents); }
}
