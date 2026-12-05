package AnimalSystem.model;

import AnimalSystem.exception.InvalidIncidentException;

public class Reporter extends User {
    private boolean isStaff;

    public Reporter(String reporterId, String name, String phone, boolean isStaff) throws InvalidIncidentException {
        super(reporterId, name, phone);
        this.isStaff = isStaff;
    }

    public String getReporterId() { return getId(); }
    public String getPhone() { return getPhoneNumber(); }
    public boolean isStaff() { return isStaff; }
    public void setStaff(boolean isStaff) { this.isStaff = isStaff; }

    @Override
    public String getContactDetails() {
        return String.format("%s | Phone: %s", name, phoneNumber);
    }
}
