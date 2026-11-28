public class Staff extends User {
    public Staff() {
        super("staff", "staff123", "Inventory Staff");
    }

    @Override
    public String getRole() {
        return "Staff";
    }
}
