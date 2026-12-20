package model;

import java.io.Serializable;

public abstract class User implements Serializable, Searchable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String name;
    private String email;
    private String phone;
    private String password;

    public User(int id, String name, String email, String phone, String password) {
        setId(id);
        setName(name);
        setEmail(email);
        setPhone(phone);
        setPassword(password);
    }

    public int getId() { return id; }
    public void setId(int id) {
        if (id < 1) {
            throw new IllegalArgumentException("User ID must be positive.");
        }
        this.id = id;
    }

    public String getName() { return name; }
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        this.name = name.trim();
    }

    public String getEmail() { return email; }
    public void setEmail(String email) {
        if (email == null || email.trim().isEmpty() || !email.contains("@")) {
            throw new IllegalArgumentException("A valid email is required.");
        }
        this.email = email.trim();
    }

    public String getPhone() { return phone; }
    public void setPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            throw new IllegalArgumentException("Phone cannot be empty.");
        }
        this.phone = phone.trim();
    }

    public String getPassword() { return password; }
    public void setPassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }
        this.password = password;
    }

    public abstract String getRole();

    @Override
    public boolean matches(String keyword) {
        if (keyword == null) {
            return true;
        }
        String value = keyword.trim().toLowerCase();
        if (value.isEmpty()) {
            return true;
        }
        return name.toLowerCase().contains(value) || email.toLowerCase().contains(value);
    }
}
