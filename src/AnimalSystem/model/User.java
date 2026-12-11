package AnimalSystem.model;

public abstract class User {
    protected String id;
    protected String name;
    protected String phoneNumber;

    protected User(String id, String name, String phoneNumber) {
        this.id = id;
        this.name = name;
        this.phoneNumber = phoneNumber;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getPhoneNumber() { return phoneNumber; }

    public abstract String getContactDetails();
}
