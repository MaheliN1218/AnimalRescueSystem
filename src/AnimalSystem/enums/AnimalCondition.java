package AnimalSystem.enums;

public enum AnimalCondition {
    INJURED(30),
    TRAPPED(25),
    ABANDONED(15),
    DISPLACED(10);

    private final int severityWeight;

    AnimalCondition(int severityWeight) {
        this.severityWeight = severityWeight;
    }

    public int getSeverityWeight() {
        return severityWeight;
    }
}
