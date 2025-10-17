package entity;

public class Client extends Entity {
    private String fullName;
    private String contacts;

    public Client() {}

    public Client(int id, String fullName, String contacts) {
        super(id);
        this.fullName = fullName;
        this.contacts = contacts;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getContacts() {
        return contacts;
    }

    public void setContacts(String contacts) {
        this.contacts = contacts;
    }

    @Override
    public String toString() {
        return "Client{id=" + id + ", fullName='" + fullName + "', contacts='" + contacts + "'}";
    }
}