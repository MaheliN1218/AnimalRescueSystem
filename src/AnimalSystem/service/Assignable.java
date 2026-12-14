package AnimalSystem.service;

public interface Assignable {

    boolean isAvailable();

    void assignIncident(String incidentId);

    void completeIncident(String incidentId);
}