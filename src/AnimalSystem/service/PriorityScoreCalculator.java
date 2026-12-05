package AnimalSystem.service;

import AnimalSystem.enums.PriorityLevel;
import AnimalSystem.exception.InvalidIncidentException;
import AnimalSystem.model.RescueIncident;

public class PriorityScoreCalculator {
    private final int thresholdCritical = 75;
    private final int thresholdHigh = 50;
    private final int thresholdMedium = 25;

    public void evaluate(RescueIncident incident) throws InvalidIncidentException {
        if (incident == null) {
            throw new InvalidIncidentException("Cannot calculate priority: incident is missing.");
        }
        if (incident.getCondition() == null) {
            throw new InvalidIncidentException("Invalid priority information: animal condition is missing.");
        }
        if (incident.getAnimalCount() <= 0) {
            throw new InvalidIncidentException("Invalid priority information: animal count must be at least 1.");
        }

        int score = 0;
        score += incident.getCondition().getSeverityWeight();
        score += checkEnvironmentalRisk(incident.getLocation());
        if (incident.isEmergency()) {
            score += 25;
        }

        int totalCount = Math.max(incident.getAnimalCount(), incident.getInvolvedAnimals().size());
        int extraAnimals = totalCount - 1;
        if (extraAnimals > 0) {
            score += Math.min(extraAnimals * 5, 20);
        }

        score = Math.max(0, Math.min(score, 100));
        PriorityLevel level;
        if (score >= thresholdCritical) {
            level = PriorityLevel.CRITICAL;
        } else if (score >= thresholdHigh) {
            level = PriorityLevel.HIGH;
        } else if (score >= thresholdMedium) {
            level = PriorityLevel.MEDIUM;
        } else {
            level = PriorityLevel.LOW;
        }
        incident.setPriority(score, level);
    }

    private int checkEnvironmentalRisk(String location) {
        if (location == null || location.isBlank()) return 0;
        String loc = location.toLowerCase();
        if (loc.contains("highway") || loc.contains("expressway") || loc.contains("main road") ||
                loc.contains("power line") || loc.contains("transformer") || loc.contains("canal") ||
                loc.contains("river") || loc.contains("well") || loc.contains("construction")) {
            return 20;
        }
        if (loc.contains("roof") || loc.contains("drain") || loc.contains("tree") || loc.contains("park")) {
            return 10;
        }
        return 5;
    }
}
