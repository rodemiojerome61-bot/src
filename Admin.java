public class Admin extends User {
    public Admin() {
        super("admin", "admin123", "Administrator");
    }

    @Override
    public String getRole() {
        return "Admin";
    }
}
