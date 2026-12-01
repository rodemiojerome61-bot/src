import java.io.Serializable;
import java.time.LocalDateTime;

public abstract class InventoryTransaction implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String type;
    private final int productId;
    private final String productName;
    private final int quantity;
    private final String date;

    public InventoryTransaction(String type, Product product, int quantity) {
        this.type = type;
        this.productId = product.getId();
        this.productName = product.getName();
        this.quantity = quantity;
        this.date = LocalDateTime.now().toString().substring(0, 16).replace('T', ' ');
    }

    public abstract void process(Product product);
    public String getType() { return type; }
    public int getProductId() { return productId; }
    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }
    public String getDate() { return date; }
}
