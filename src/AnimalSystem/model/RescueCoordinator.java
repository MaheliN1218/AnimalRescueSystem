package AnimalSystem.model;

import AnimalSystem.enums.IncidentStatus;
import AnimalSystem.exception.InvalidIncidentException;
import AnimalSystem.exception.TeamAssignException;
import AnimalSystem.manager.IncidentManager;

public class RescueCoordinator extends User {
    private String staffId;
    private IncidentManager manager;

    public RescueCoordinator(String staffId, String name, String phoneNumber) {
        super(staffId, name, phoneNumber);
        this.staffId = staffId;
    }

    public void setIncidentManager(IncidentManager manager) {
        this.manager = manager;
    }

    public boolean assignTeam(String incidentId, String teamId) throws TeamAssignException {
        if (manager == null) {
            throw new TeamAssignException("IncidentManager service is not linked.");
        }
        RescueTeam team = manager.getTeam(teamId);
        if (team == null) {
            throw new TeamAssignException("Team [" + teamId + "] does not exist.");
        }
        return manager.assignTeamToIncident(incidentId, team);
    }

    public boolean updateIncidentStatus(String incidentId, IncidentStatus status) throws InvalidIncidentException {
        if (manager == null) {
            throw new InvalidIncidentException("IncidentManager service is not linked.");
        }
        return manager.updateIncidentStatus(incidentId, status);
    }

    public String getStaffId() { return staffId; }

    @Override
    public String getContactDetails() {
        return getName() + ":\n" + getPhoneNumber() + "\n";
    }
}
