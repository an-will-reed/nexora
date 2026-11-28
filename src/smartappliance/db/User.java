package smartappliance.db;

public record User(int id, String name, String email, String phone, String address, String role) {
    public boolean isAdmin() { return "ADMIN".equals(role); }
}
