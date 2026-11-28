public class StockIn extends InventoryTransaction {
    private static final long serialVersionUID = 1L;

    public StockIn(Product product, int quantity) {
        super("STOCK IN", product, quantity);
    }

    @Override
    public void process(Product product) {
        product.addQuantity(getQuantity());
    }
}
