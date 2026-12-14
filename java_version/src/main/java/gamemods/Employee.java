package gamemods;

public class Employee {
    private int employeeId;
    private String name;
    private String role;
    private String contactInfo;

    public Employee(int employeeId, String name, String role, String contactInfo) {
        this.employeeId = employeeId;
        this.name = name;
        this.role = role;
        this.contactInfo = contactInfo;
    }

    public Employee(String name, String role, String contactInfo) {
        this(0, name, role, contactInfo);
    }

    public int getEmployeeId() { return employeeId; }
    public String getName() { return name; }
    public String getRole() { return role; }
    public String getContactInfo() { return contactInfo; }

    @Override
    public String toString() {
        return employeeId + ": " + name + " | " + role + " | " + contactInfo;
    }
}
