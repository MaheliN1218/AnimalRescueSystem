package AnimalSystem.model;

public class TeamMember extends User{
    private String staffId;
    private String expertise;


    public TeamMember(String staffId, String name, String phoneNumber,String email, String expertise ){
        super(staffId, name, phoneNumber, email);
        this.staffId= staffId;
    }


    @Override
    public String getContactDetails() {
        return name+ ":"+ "\n" + expertise +"\n"+phoneNumber + "\n"+ email; }}

