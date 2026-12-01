package AnimalSystem.model;

import AnimalSystem.exception.InvalidIncidentException;

public class TeamMember extends User {
    private String staffId;
    private String expertise;

    public TeamMember(String staffId, String name, String phoneNumber, String email, String expertise) throws InvalidIncidentException {
        super(staffId, name, phoneNumber, email);
        this.staffId = staffId;
        this.expertise = expertise;
    }

    public String getStaffId() {
        return this.staffId;
    }

    public String getExpertise() {
        return this.expertise;
    }

    @Override
    public String getContactDetails() {
        return name + ":\n" + expertise + "\n" + phoneNumber + "\n" + email;
    }
}