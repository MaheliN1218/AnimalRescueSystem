package AnimalSystem.model;

import AnimalSystem.exception.InvalidIncidentException;

public class Reporter {
    private String reporterId;
    private String name;
    private String phone;
    private String email;
    private boolean isAnonymous;

    public Reporter(String reporterId, String name, String phone, String email, boolean isAnonymous) throws InvalidIncidentException {
        if (phone == null || phone.replaceAll("\\D", "").length() != 10) {
            throw new InvalidIncidentException("Phone number must contain exactly 10 digits.");
        }
        this.reporterId = reporterId;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.isAnonymous = isAnonymous;
    }

    public String getReporterId() {
        return reporterId;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public boolean isAnonymous() {
        return isAnonymous;
    }
}