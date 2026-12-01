import java.io.Serializable;
import java.util.ArrayList;

/**
 * Inventory - stores all products and stock transactions.
 * Every change is saved to the file through DataManager.
 */
public class Inventory implements Serializable {
    private static final long serialVersionUID = 1L;
    private final ArrayList<Product> products = new ArrayList<>();
    private final ArrayList<InventoryTransaction> transactions = new ArrayList<>();

    public ArrayList<Product> getProducts() { return products; }
    public ArrayList<InventoryTransaction> getTransactions() { return transactions; }

    // Returns the product with this ID, or null if it does not exist
    public Product findProduct(int id) {
        for (Product product : products) {
            if (product.getId() == id) return product;
        }
        return null;
    }

    // Same as findProduct, but shows an error instead of returning null
    private Product getExistingProduct(int id) {
        Product product = findProduct(id);
        if (product == null) throw new IllegalArgumentException("Product not found.");
        return product;
    }

    public void addProduct(Product product) {
        if (findProduct(product.getId()) != null) {
            throw new IllegalArgumentException("Product ID already exists.");
        }
        products.add(product);
        DataManager.save(this);
    }

    public void updateProduct(int id, String name, String category,
                              double price, int minimumStock) {
        Product product = getExistingProduct(id);
        product.setName(name);
        product.setCategory(category);
        product.setPrice(price);
        product.setMinimumStock(minimumStock);
        DataManager.save(this);
    }

    public void deleteProduct(int id) {
        products.remove(getExistingProduct(id));
        DataManager.save(this);
    }

    public void stockIn(int id, int quantity) {
        Product product = getExistingProduct(id);
        recordTransaction(new StockIn(product, quantity), product);
    }

    public void stockOut(int id, int quantity) {
        Product product = getExistingProduct(id);
        recordTransaction(new StockOut(product, quantity), product);
    }

    // POLYMORPHISM: the parameter type is the abstract parent InventoryTransaction.
    // Java runs StockIn.process() (adds) or StockOut.process() (removes)
    // depending on the actual object that was passed in.
    private void recordTransaction(InventoryTransaction transaction, Product product) {
        transaction.process(product);
        transactions.add(transaction);
        DataManager.save(this);
    }

    public int getTotalQuantity() {
        int total = 0;
        for (Product product : products) total += product.getQuantity();
        return total;
    }

    public int getLowStockCount() {
        int count = 0;
        for (Product product : products) {
            if (product.isLowStock()) count++;
        }
        return count;
    }

    public double getTotalValue() {
        double total = 0;
        for (Product product : products) total += product.getPrice() * product.getQuantity();
        return total;
    }
}
