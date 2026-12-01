import java.awt.*;
import java.io.FileWriter;
import java.io.IOException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 * DashboardFrame - the main window shown after login.
 * It only handles the screen (buttons, tables, forms).
 * All inventory work is done by the Inventory and Product classes.
 */
public class DashboardFrame extends JFrame {

    // Colors used in the whole window (kept in one place so they are easy to change)
    private static final Color HEADER_COLOR = new Color(33, 64, 105);
    private static final Color BACKGROUND_COLOR = new Color(244, 246, 249);

    private final Inventory inventory;   // the data and logic of the system
    private final User user;             // the logged-in user (Admin or Staff)

    // Dashboard summary values
    private final JLabel totalProductsLabel = new JLabel();
    private final JLabel totalItemsLabel = new JLabel();
    private final JLabel lowStockLabel = new JLabel();
    private final JLabel inventoryValueLabel = new JLabel();

    // Tables and their data models
    private DefaultTableModel productModel;
    private DefaultTableModel stockModel;
    private DefaultTableModel lowStockModel;
    private JTable productTable;

    // Stock In / Stock Out form fields
    private final JTextField stockIdField = new JTextField(8);
    private final JTextField stockQuantityField = new JTextField(8);

    // Report text area
    private final JTextArea reportArea = new JTextArea();

    public DashboardFrame(Inventory inventory, User user) {
        this.inventory = inventory;
        this.user = user;

        setTitle("Smart Inventory Management System - " + user.getRole());
        setSize(950, 580);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Left-side menu: each tab is one section of the system
        JTabbedPane menu = new JTabbedPane(JTabbedPane.LEFT);
        menu.setFont(new Font("Arial", Font.BOLD, 14));
        menu.addTab("Dashboard", createDashboardPanel());
        menu.addTab("Products", createProductsPanel());
        menu.addTab("Stock In / Out", createStockPanel());
        menu.addTab("Low Stock", createLowStockPanel());
        menu.addTab("Reports", createReportsPanel());

        add(createHeader(), BorderLayout.NORTH);
        add(menu, BorderLayout.CENTER);

        refreshAll();   // show the current data from Inventory
    }

    // ===================== SCREEN SECTIONS =====================

    // Top bar: system title on the left, Logout button on the right
    private JPanel createHeader() {
        JLabel title = new JLabel("SMART INVENTORY MANAGEMENT SYSTEM");
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setForeground(Color.WHITE);

        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> logout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(HEADER_COLOR);
        header.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        header.add(title, BorderLayout.WEST);
        header.add(logoutButton, BorderLayout.EAST);
        return header;
    }

    // Dashboard: four summary cards
    private JPanel createDashboardPanel() {
        JPanel cards = new JPanel(new GridLayout(2, 2, 15, 15));
        cards.setBackground(BACKGROUND_COLOR);
        cards.add(createCard("Total Products", totalProductsLabel));
        cards.add(createCard("Total Items in Stock", totalItemsLabel));
        cards.add(createCard("Low Stock Products", lowStockLabel));
        cards.add(createCard("Inventory Value", inventoryValueLabel));

        JLabel welcome = new JLabel("Welcome, " + user.getName() + " (" + user.getRole() + ")");
        welcome.setFont(new Font("Arial", Font.BOLD, 20));

        JPanel panel = createSectionPanel();
        panel.add(welcome, BorderLayout.NORTH);
        panel.add(cards, BorderLayout.CENTER);
        return panel;
    }

    // One summary card: a title on top and a big value below
    private JPanel createCard(String title, JLabel valueLabel) {
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 15));
        valueLabel.setFont(new Font("Arial", Font.BOLD, 30));

        JPanel card = new JPanel(new GridLayout(2, 1));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 215, 222)),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)));
        card.add(titleLabel);
        card.add(valueLabel);
        return card;
    }

    // Products: product table + Add, Edit, Delete buttons
    private JPanel createProductsPanel() {
        productModel = new DefaultTableModel(
                new String[]{"ID", "Product", "Category", "Price", "Quantity", "Min Stock"}, 0);
        productTable = createTable(productModel);

        JButton addButton = new JButton("Add Product");
        JButton editButton = new JButton("Edit Selected");
        JButton deleteButton = new JButton("Delete Selected");
        addButton.addActionListener(e -> addProduct());
        editButton.addActionListener(e -> editProduct());
        deleteButton.addActionListener(e -> deleteProduct());

        JPanel buttons = new JPanel();
        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(deleteButton);

        JPanel panel = createSectionPanel();
        panel.add(new JScrollPane(productTable), BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    // Stock In / Out: a small form on top and the transaction history below
    private JPanel createStockPanel() {
        stockModel = new DefaultTableModel(
                new String[]{"Type", "Product ID", "Product", "Quantity", "Date"}, 0);

        JButton stockInButton = new JButton("Stock In (+)");
        JButton stockOutButton = new JButton("Stock Out (-)");
        stockInButton.addActionListener(e -> recordStock(true));
        stockOutButton.addActionListener(e -> recordStock(false));

        JPanel form = new JPanel();
        form.add(new JLabel("Product ID:"));
        form.add(stockIdField);
        form.add(new JLabel("Quantity:"));
        form.add(stockQuantityField);
        form.add(stockInButton);
        form.add(stockOutButton);

        JPanel panel = createSectionPanel();
        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(createTable(stockModel)), BorderLayout.CENTER);
        return panel;
    }

    // Low Stock: products whose quantity is at or below the minimum stock
    private JPanel createLowStockPanel() {
        lowStockModel = new DefaultTableModel(
                new String[]{"ID", "Product", "Quantity", "Minimum Stock"}, 0);

        JPanel panel = createSectionPanel();
        panel.add(new JLabel("These products need to be restocked:"), BorderLayout.NORTH);
        panel.add(new JScrollPane(createTable(lowStockModel)), BorderLayout.CENTER);
        return panel;
    }

    // Reports: Generate and Save buttons + report text
    private JPanel createReportsPanel() {
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 13));

        JButton generateButton = new JButton("Generate Report");
        JButton saveButton = new JButton("Save Report");
        generateButton.addActionListener(e -> reportArea.setText(makeReport()));
        saveButton.addActionListener(e -> saveReport());

        JPanel buttons = new JPanel();
        buttons.add(generateButton);
        buttons.add(saveButton);

        JPanel panel = createSectionPanel();
        panel.add(buttons, BorderLayout.NORTH);
        panel.add(new JScrollPane(reportArea), BorderLayout.CENTER);
        return panel;
    }

    // ===================== SMALL HELPERS =====================

    // Every section uses the same layout, spacing, and background color
    private JPanel createSectionPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        return panel;
    }

    // Creates a read-only table (users cannot type inside the cells)
    private JTable createTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setDefaultEditor(Object.class, null);
        table.setRowHeight(24);
        return table;
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // ===================== PRODUCT ACTIONS =====================

    // Shows a form, creates a Product object, and gives it to Inventory
    private void addProduct() {
        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField categoryField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField quantityField = new JTextField();
        JTextField minimumField = new JTextField();
        Object[] form = {"Product ID:", idField, "Name:", nameField, "Category:", categoryField,
                "Price:", priceField, "Quantity:", quantityField, "Minimum Stock:", minimumField};

        int choice = JOptionPane.showConfirmDialog(this, form, "Add Product", JOptionPane.OK_CANCEL_OPTION);
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            Product product = new Product(
                    Integer.parseInt(idField.getText().trim()),
                    nameField.getText().trim(),
                    categoryField.getText().trim(),
                    Double.parseDouble(priceField.getText().trim()),
                    Integer.parseInt(quantityField.getText().trim()),
                    Integer.parseInt(minimumField.getText().trim()));
            inventory.addProduct(product);
            refreshAll();
            showMessage("Product added.");
        } catch (NumberFormatException ex) {
            showError("ID, price, quantity, and minimum stock must be numbers.");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());   // message comes from Product or Inventory validation
        }
    }

    // Edits the selected product (quantity is changed only through Stock In / Out)
    private void editProduct() {
        Product product = getSelectedProduct();
        if (product == null) {
            return;
        }

        JTextField nameField = new JTextField(product.getName());
        JTextField categoryField = new JTextField(product.getCategory());
        JTextField priceField = new JTextField(String.valueOf(product.getPrice()));
        JTextField minimumField = new JTextField(String.valueOf(product.getMinimumStock()));
        Object[] form = {"Name:", nameField, "Category:", categoryField,
                "Price:", priceField, "Minimum Stock:", minimumField};

        int choice = JOptionPane.showConfirmDialog(this, form, "Edit Product", JOptionPane.OK_CANCEL_OPTION);
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            inventory.updateProduct(product.getId(),
                    nameField.getText().trim(),
                    categoryField.getText().trim(),
                    Double.parseDouble(priceField.getText().trim()),
                    Integer.parseInt(minimumField.getText().trim()));
            refreshAll();
            showMessage("Product updated.");
        } catch (NumberFormatException ex) {
            showError("Price and minimum stock must be numbers.");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    // Deletes the selected product after asking for confirmation
    private void deleteProduct() {
        Product product = getSelectedProduct();
        if (product == null) {
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this,
                "Delete " + product.getName() + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            inventory.deleteProduct(product.getId());
            refreshAll();
        }
    }

    // Returns the Product of the selected table row, or null if no row is selected
    private Product getSelectedProduct() {
        int row = productTable.getSelectedRow();
        if (row < 0) {
            showError("Please select a product in the table first.");
            return null;
        }
        int id = (int) productModel.getValueAt(row, 0);
        return inventory.findProduct(id);
    }

    // ===================== STOCK ACTIONS =====================

    // Reads the form and asks Inventory to do a Stock In (true) or Stock Out (false)
    private void recordStock(boolean isStockIn) {
        try {
            int id = Integer.parseInt(stockIdField.getText().trim());
            int quantity = Integer.parseInt(stockQuantityField.getText().trim());

            if (isStockIn) {
                inventory.stockIn(id, quantity);
            } else {
                inventory.stockOut(id, quantity);
            }

            refreshAll();
            stockIdField.setText("");
            stockQuantityField.setText("");
            showMessage(isStockIn ? "Stock In recorded." : "Stock Out recorded.");
        } catch (NumberFormatException ex) {
            showError("Product ID and quantity must be whole numbers.");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());   // e.g. "Not enough stock available."
        }
    }

    // ===================== REFRESH =====================

    // Reloads the summary cards and all tables from Inventory.
    // Called once at startup and after every change.
    private void refreshAll() {
        totalProductsLabel.setText(String.valueOf(inventory.getProducts().size()));
        totalItemsLabel.setText(String.valueOf(inventory.getTotalQuantity()));
        lowStockLabel.setText(String.valueOf(inventory.getLowStockCount()));
        inventoryValueLabel.setText(String.format("PHP %,.2f", inventory.getTotalValue()));

        productModel.setRowCount(0);    // clear the tables first
        lowStockModel.setRowCount(0);
        for (Product p : inventory.getProducts()) {
            productModel.addRow(new Object[]{p.getId(), p.getName(), p.getCategory(),
                    String.format("%,.2f", p.getPrice()), p.getQuantity(), p.getMinimumStock()});
            if (p.isLowStock()) {
                lowStockModel.addRow(new Object[]{p.getId(), p.getName(),
                        p.getQuantity(), p.getMinimumStock()});
            }
        }

        stockModel.setRowCount(0);
        for (InventoryTransaction t : inventory.getTransactions()) {
            stockModel.addRow(new Object[]{t.getType(), t.getProductId(),
                    t.getProductName(), t.getQuantity(), t.getDate()});
        }
    }

    // ===================== REPORTS =====================

    // Builds the report text using data from Inventory and Product
    private String makeReport() {
        String report = "SMART INVENTORY MANAGEMENT SYSTEM\nINVENTORY REPORT\n\n";
        report += String.format("%-6s %-22s %-15s %10s %6s%n", "ID", "PRODUCT", "CATEGORY", "PRICE", "QTY");
        for (Product p : inventory.getProducts()) {
            report += String.format("%-6d %-22s %-15s %10.2f %6d%n",
                    p.getId(), p.getName(), p.getCategory(), p.getPrice(), p.getQuantity());
        }
        report += "\nTotal Products : " + inventory.getProducts().size();
        report += "\nTotal Items    : " + inventory.getTotalQuantity();
        report += "\nLow Stock      : " + inventory.getLowStockCount();
        report += String.format("%nTotal Value    : PHP %,.2f", inventory.getTotalValue());
        return report;
    }

    // Saves the generated report into InventoryReport.txt
    private void saveReport() {
        if (reportArea.getText().isEmpty()) {
            showError("Generate a report first.");
            return;
        }
        try (FileWriter writer = new FileWriter("InventoryReport.txt")) {
            writer.write(reportArea.getText());
            showMessage("Report saved as InventoryReport.txt");
        } catch (IOException ex) {
            showError("Could not save the report.");
        }
    }

    // ===================== LOGOUT =====================

    // Closes the dashboard and goes back to the login screen (same Inventory object)
    private void logout() {
        dispose();
        new LoginFrame(inventory).setVisible(true);
    }
}
