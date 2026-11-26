package AnimalSystem.enums;

public enum AnimalCondition {
    INJURED(5), TRAPPED(4), DISPLACED(2), ABANDONED(3);

    private final int severityWeight;

    AnimalCondition(int severityWeight) {
        this.severityWeight = severityWeight;
    }

    public int getSeverityWeight() {
        return severityWeight;
    }
}