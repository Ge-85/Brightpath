package model;

public class Agent extends User {
    private String department;

    public Agent(int id, String name, String email, String phone, String password, String department) {
        super(id, name, email, phone, password);
        setDepartment(department);
    }

    public String getDepartment() { return department; }
    public void setDepartment(String department) {
        if (department == null || department.trim().isEmpty()) {
            throw new IllegalArgumentException("Department cannot be empty.");
        }
        this.department = department.trim();
    }

    @Override
    public String getRole() {
        return "Agent";
    }
}
