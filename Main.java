import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Inventory inventory = DataManager.load();
            new LoginFrame(inventory).setVisible(true);
        });
    }
}
