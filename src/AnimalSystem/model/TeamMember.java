package AnimalSystem.model;

import AnimalSystem.exception.InvalidIncidentException;

public class TeamMember extends User {
    private String staffId;
    private String expertise;

    public TeamMember(String staffId, String name, String phoneNumber, String expertise) throws InvalidIncidentException {
        super(staffId, name, phoneNumber);
        if (phoneNumber == null || phoneNumber.replaceAll("\\D", "").length() != 10) {
            throw new InvalidIncidentException("Phone number must contain exactly 10 digits.");
        }
        this.staffId = staffId;
        this.expertise = expertise;
    }

    public String getStaffId() {
        return this.staffId;
    }

    public String getExpertise() {
        return this.expertise;
    }

    public void setExpertise(String expertise) {
        this.expertise = expertise;
    }

    @Override
    public String getContactDetails() {
        return String.format("%s (%s) | Phone: %s", name, expertise, phoneNumber);
    }
}
