import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private Inventory inventory;
    private JTextField username = new JTextField();
    private JPasswordField password = new JPasswordField();

    public LoginFrame(Inventory inventory) {
        this.inventory = inventory;
        setTitle("Inventory System - Login");
        setSize(350, 260);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(5, 1, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        panel.add(new JLabel("SMART INVENTORY SYSTEM", SwingConstants.CENTER));
        panel.add(new JLabel("Username"));
        panel.add(username);
        panel.add(new JLabel("Password"));
        panel.add(password);

        JButton login = new JButton("Login");
        login.addActionListener(e -> checkLogin());

        add(panel, BorderLayout.CENTER);
        add(login, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(login);
    }

    private void checkLogin() {
        String user = username.getText().trim();
        String pass = new String(password.getPassword());
        User account = null;

        Admin admin = new Admin();
        Staff staff = new Staff();
        if (admin.login(user, pass)) account = admin;
        else if (staff.login(user, pass)) account = staff;

        if (account == null) {
            JOptionPane.showMessageDialog(this, "Incorrect username or password.");
        } else {
            dispose();
            new DashboardFrame(inventory, account).setVisible(true);
        }
    }
}
