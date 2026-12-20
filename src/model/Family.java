package model;

public class Family extends User {
    private String address;

    public Family(int id, String name, String email, String phone, String password, String address) {
        super(id, name, email, phone, password);
        setAddress(address);
    }

    public String getAddress() { return address; }
    public void setAddress(String address) {
        if (address == null || address.trim().isEmpty()) {
            throw new IllegalArgumentException("Address cannot be empty.");
        }
        this.address = address.trim();
    }

    @Override
    public String getRole() {
        return "Family";
    }

    @Override
    public boolean matches(String keyword) {
        return super.matches(keyword) || (address != null && address.toLowerCase().contains(
                keyword == null ? "" : keyword.toLowerCase()));
    }
}
