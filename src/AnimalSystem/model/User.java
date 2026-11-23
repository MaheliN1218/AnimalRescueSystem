package AnimalSystem.model;

public abstract class User {
    protected String id;
    protected String name;
    protected String phoneNumber;
    protected String email;

    protected User(String id, String name, String phoneNumber, String email) {
        this.id = id;
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.email = email;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getEmail() { return email; }

    public abstract String getContactDetails();
}
