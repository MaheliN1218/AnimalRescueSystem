package AnimalSystem.model;

import AnimalSystem.enums.AnimalType;
import AnimalSystem.enums.TeamStatus;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class RescueTeam {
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
        boolean isValidId = incidentId != null;
        boolean isAlreadyAssigned = this.ongoingIncidents.contains(incidentId);

        if (isValidId && isAlreadyAssigned == false) {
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
        if (type != null) {
            this.supportedAnimalTypes.add(type);
        }
    }

    public void addSkill(String skill) {
        boolean isValidSkill = skill != null && skill.trim().isEmpty() == false;
        if (isValidSkill) {
            this.rescueSkills.add(skill.trim());
        }
    }

    public void addEquipment(Equipment equipment) {
        if (equipment != null) {
            this.equipmentList.add(equipment);
        }
    }

    public void addMember(TeamMember member) {
        if (member != null) {
            this.members.add(member);
        }
    }

    public boolean hasEquipment(String equipmentName) {
        if (equipmentName == null) {
            return false;
        }
        for (Equipment eq : equipmentList) {
            if (eq.getName().equalsIgnoreCase(equipmentName)) {
                return true;
            }
        }
        return false;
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

    public Set<AnimalType> getSupportedAnimalTypes() {
        return this.supportedAnimalTypes;
    }

    public Set<String> getRescueSkills() {
        return this.rescueSkills;
    }

    public List<Equipment> getEquipmentList() {
        return this.equipmentList;
    }

    public List<TeamMember> getMembers() {
        return this.members;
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