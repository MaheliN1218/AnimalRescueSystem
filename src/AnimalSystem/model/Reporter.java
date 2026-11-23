package AnimalSystem.model;

public class Reporter extends User{
    private boolean isStaff;
    private String reporterId;

    public Reporter(String reporterId, String name, String phoneNumber, String email,boolean isStaff) {
        super(reporterId, name, phoneNumber, email);
        this.reporterId=reporterId;
        this.isStaff= isStaff;

    }

    public boolean isStaff(){return isStaff;}
    public String getReporterId(){return reporterId;}

    @Override

    public String getContactDetails(){
        return name+ ": \n" + (isStaff ? "Staff" : "Public") + "\n" + phoneNumber + "\n"+ email; }}


