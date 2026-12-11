package AnimalSystem.enums;

public enum IncidentStatus {
    REPORTED,
    PENDING,
    ASSIGNED,
    IN_PROGRESS,
    RESOLVED,
    CANCELLED;

    public boolean canTransitionTo(IncidentStatus next) {
        if (this == next) return true;
        return switch (this) {
            case REPORTED -> next == PENDING || next == CANCELLED;
            case PENDING -> next == ASSIGNED || next == CANCELLED;
            case ASSIGNED -> next == IN_PROGRESS || next == PENDING || next == CANCELLED;
            case IN_PROGRESS -> next == RESOLVED || next == CANCELLED;
            case RESOLVED, CANCELLED -> false;
        };
    }

    public boolean isTerminal() {
        return this == RESOLVED || this == CANCELLED;
    }
}
