import java.io.Serializable;

public class Product implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private String name;
    private String category;
    private double price;
    private int quantity;
    private int minimumStock;

    public Product(int id, String name, String category, double price,
                   int quantity, int minimumStock) {
        if (name.trim().isEmpty() || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Name and category are required.");
        }
        if (price < 0 || quantity < 0 || minimumStock < 0) {
            throw new IllegalArgumentException("Numbers cannot be negative.");
        }
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
        this.minimumStock = minimumStock;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public int getMinimumStock() { return minimumStock; }

    public void setName(String name) {
        if (name.trim().isEmpty()) throw new IllegalArgumentException("Name is required.");
        this.name = name;
    }

    public void setCategory(String category) {
        if (category.trim().isEmpty()) throw new IllegalArgumentException("Category is required.");
        this.category = category;
    }

    public void setPrice(double price) {
        if (price < 0) throw new IllegalArgumentException("Price cannot be negative.");
        this.price = price;
    }

    public void setMinimumStock(int minimumStock) {
        if (minimumStock < 0) throw new IllegalArgumentException("Minimum stock cannot be negative.");
        this.minimumStock = minimumStock;
    }

    public void addQuantity(int amount) {
        if (amount <= 0) throw new IllegalArgumentException("Quantity must be greater than zero.");
        quantity += amount;
    }

    public void removeQuantity(int amount) {
        if (amount <= 0) throw new IllegalArgumentException("Quantity must be greater than zero.");
        if (amount > quantity) throw new IllegalArgumentException("Not enough stock available.");
        quantity -= amount;
    }

    public boolean isLowStock() {
        return quantity <= minimumStock;
    }
}
