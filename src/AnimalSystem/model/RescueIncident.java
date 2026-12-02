package AnimalSystem.model;

import AnimalSystem.enums.AnimalCondition;
import AnimalSystem.enums.IncidentStatus;
import AnimalSystem.enums.PriorityLevel;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class RescueIncident {
    private String incidentId;
    private int animalCount;
    private String location;
    private LocalDateTime reportedOn;
    private boolean emergency;
    private int priorityScore;
    private IncidentStatus status;
    private AnimalCondition condition;
    private PriorityLevel priorityLevel;

    private final Reporter reporter;
    private final List<Animal> involvedAnimals = new ArrayList<>();
    private final List<Equipment> toolsNeeded = new ArrayList<>();
    private RescueTeam assignedTeam;

    public RescueIncident(String incidentId, int animalCount, String location,
                          boolean emergency, Reporter reporter) {
        this.incidentId = incidentId;
        this.animalCount = animalCount;
        this.location = location;
        this.emergency = emergency;
        this.reporter = reporter;
        this.reportedOn = LocalDateTime.now();
        this.status = IncidentStatus.REPORTED;
        this.condition = AnimalCondition.DISPLACED;
        this.priorityLevel = PriorityLevel.LOW;
        this.priorityScore = 0;
    }

    public String getIncidentId() {
        return incidentId;
    }

    public int getAnimalCount() {
        return animalCount;
    }

    public String getLocation() {
        return location;
    }

    public LocalDateTime getReportedOn() {
        return reportedOn;
    }

    public void setReportedOn(LocalDateTime reportedOn) {
        this.reportedOn = reportedOn;
    }

    public boolean isEmergency() {
        return emergency;
    }

    public int getPriorityScore() {
        return priorityScore;
    }

    public IncidentStatus getStatus() {
        return status;
    }

    public AnimalCondition getCondition() {
        return condition;
    }

    public void setCondition(AnimalCondition condition) {
        this.condition = condition;
    }

    public PriorityLevel getPriorityLevel() {
        return priorityLevel;
    }

    public Reporter getReporter() {
        return reporter;
    }

    public List<Animal> getInvolvedAnimals() {
        return involvedAnimals;
    }

    public List<Equipment> getToolsNeeded() {
        return toolsNeeded;
    }

    public RescueTeam getAssignedTeam() {
        return assignedTeam;
    }

    public void addInvolvedAnimal(Animal animal) {
        involvedAnimals.add(animal);
    }

    public void addToolsNeeded(Equipment item) {
        toolsNeeded.add(item);
    }

    public void setPriority(int score, PriorityLevel level) {
        this.priorityScore = score;
        this.priorityLevel = level;
    }

    public void assignTeam(RescueTeam team) {
        this.assignedTeam = team;
        this.status = IncidentStatus.ASSIGNED;
    }

    public void updateStatus(IncidentStatus status) {
        this.status = status;
    }

    public boolean isPending() {
        return status == IncidentStatus.REPORTED || status == IncidentStatus.PENDING;
    }

    public boolean isCompleted() {
        return status == IncidentStatus.RESOLVED || status == IncidentStatus.CANCELLED;
    }

    public String getRequiredEquipment() {
        if (toolsNeeded.isEmpty()) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < toolsNeeded.size(); i++) {
            sb.append(toolsNeeded.get(i).getName());
            if (i < toolsNeeded.size() - 1) {
                sb.append(", ");
            }
        }
        return sb.toString();
    }
}