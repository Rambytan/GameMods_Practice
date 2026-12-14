package gamemods;

public class Client {
    private int clientId;
    private String name;
    private String email;
    private String contactInfo;

    public Client(int clientId, String name, String email, String contactInfo) {
        this.clientId = clientId;
        this.name = name;
        this.email = email;
        this.contactInfo = contactInfo;
    }

    public Client(String name, String email, String contactInfo) {
        this(0, name, email, contactInfo);
    }

    public int getClientId() { return clientId; }
    public void setClientId(int clientId) { this.clientId = clientId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getContactInfo() { return contactInfo; }

    @Override
    public String toString() {
        return clientId + ": " + name + " | " + email + " | " + contactInfo;
    }
}
