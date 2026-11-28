public class StockOut extends InventoryTransaction {
    private static final long serialVersionUID = 1L;

    public StockOut(Product product, int quantity) {
        super("STOCK OUT", product, quantity);
    }

    @Override
    public void process(Product product) {
        product.removeQuantity(getQuantity());
    }
}
