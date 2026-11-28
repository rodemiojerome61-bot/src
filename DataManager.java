import java.io.*;

public class DataManager {
    private static final String FILE = "inventory_data.dat";

    public static void save(Inventory inventory) {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(FILE))) {
            out.writeObject(inventory);
        } catch (IOException e) {
            System.out.println("Could not save data: " + e.getMessage());
        }
    }

    public static Inventory load() {
        File file = new File(FILE);
        if (!file.exists()) return new Inventory();

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            return (Inventory) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            return new Inventory();
        }
    }
}
