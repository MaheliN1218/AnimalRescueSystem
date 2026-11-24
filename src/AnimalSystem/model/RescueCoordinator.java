package AnimalSystem.model;

public class RescueCoordinator extends User{

    private String staffId;

    public RescueCoordinator(String staffId, String name, String phoneNumber, String email,boolean isStaff) {
        super(staffId, name, phoneNumber, email);
        this.staffId= staffId;
    }

    public assignTeam(String incidentId , String teamId){


    }


    @Override
    public String getContactDetails() {
        return name+ ":"+ "\n" + phoneNumber + "\n"+ email; }}
