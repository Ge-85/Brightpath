package model;

public class Administrator extends User {
    public Administrator(int id, String name, String email, String phone, String password) {
        super(id, name, email, phone, password);
    }

    @Override
    public String getRole() {
        return "Administrator";
    }
}
