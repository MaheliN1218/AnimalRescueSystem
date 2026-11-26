package AnimalSystem.model;

import AnimalSystem.enums.IncidentStatus;
import AnimalSystem.manager.IncidentManager;

public class RescueCoordinator extends User {

    private String staffId;
    private IncidentManager manager;

    public RescueCoordinator(String staffId, String name, String phoneNumber, String email) {
        super(staffId, name, phoneNumber, email);
        this.staffId = staffId;
    }

    public void setIncidentManager(IncidentManager manager) {
        this.manager = manager;
    }

    public boolean assignTeam(String incidentId, String teamId) {
        if (manager == null) {
            return false;
        }

        RescueIncident incident = manager.getIncident(incidentId);
        RescueTeam team = manager.getTeam(teamId);

        if (incident == null || team == null || !team.isAvailable()) {
            return false;
        }

        incident.assignTeam(team);
        team.assignIncident(incidentId);
        return true;
    }

    public void updateIncidentStatus(String incidentId, IncidentStatus status) {
        if (manager == null) {
            return;
        }

        RescueIncident incident = manager.getIncident(incidentId);
        if (incident != null) {
            incident.updateStatus(status);
        }
    }

    public String getStaffId() {
        return staffId;
    }

    @Override
    public String getContactDetails() {
        return getName() + ":\n" + getPhoneNumber() + "\n" + getEmail();
    }
}