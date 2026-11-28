package SKA;

import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class SKU {
    private final InventoryManager inventoryManager = new InventoryManager();
    private final NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.US);
    private final JTextField searchField = new JTextField(18);
    private final JTextField nameField = new JTextField(18);
    private final JTextField quantityField = new JTextField(8);
    private final JTextField priceField = new JTextField(8);
    private final JTextField reorderLevelField = new JTextField(8);
    private final JTextField targetQuantityField = new JTextField(8);
    private final JLabel calculationLabel = new JLabel("Select an item to calculate its restock cost.");
    private final JLabel statusLabel = new JLabel(" ");
    private final JCheckBox reorderOnlyCheckBox = new JCheckBox("Show items needing reorder");
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[] {"ID", "Item", "Quantity", "Unit price", "Inventory value", "Reorder at", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable inventoryTable = new JTable(tableModel);
    private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SKU().start());
    }

    private void start() {
        JFrame frame = new JFrame("Stock Keeping Assistant - Grocery & Convenience");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(8, 8));
        frame.add(createSearchPanel(), BorderLayout.NORTH);
        frame.add(new JScrollPane(inventoryTable), BorderLayout.CENTER);
        frame.add(createControlPanel(), BorderLayout.SOUTH);
        frame.setSize(1000, 620);
        frame.setLocationRelativeTo(null);

        inventoryTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        inventoryTable.setRowSorter(sorter);
        inventoryTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                loadSelectedItem();
            }
        });
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent event) {
                applyFilters();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent event) {
                applyFilters();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent event) {
                applyFilters();
            }
        });
        reorderOnlyCheckBox.addActionListener(event -> applyFilters());

        try {
            inventoryManager.loadInventory();
            refreshTable();
            statusLabel.setText("Inventory loaded from " + inventoryManager.getInventoryFile());
        } catch (IOException exception) {
            showError(frame, "Could not load inventory: " + exception.getMessage());
        }

        frame.setVisible(true);
    }

    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        panel.add(new JLabel("Find grocery item:"), BorderLayout.WEST);
        panel.add(searchField, BorderLayout.CENTER);
        panel.add(reorderOnlyCheckBox, BorderLayout.EAST);
        return panel;
    }

    private JPanel createControlPanel() {
        JPanel outer = new JPanel(new BorderLayout(8, 8));
        outer.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Item details"));
        addFormField(form, "Item name:", nameField, 0, 0);
        addFormField(form, "Quantity in stock:", quantityField, 2, 0);
        addFormField(form, "Unit price ($):", priceField, 0, 1);
        addFormField(form, "Reorder when at:", reorderLevelField, 2, 1);
        addFormField(form, "Restock target:", targetQuantityField, 0, 2);

        JButton addButton = new JButton("Add item");
        addButton.addActionListener(event -> addItem());
        JButton updateButton = new JButton("Update selected");
        updateButton.addActionListener(event -> updateSelectedItem());
        JButton clearButton = new JButton("Clear form");
        clearButton.addActionListener(event -> clearForm());
        JButton calculateButton = new JButton("Calculate restock cost");
        calculateButton.addActionListener(event -> calculateRestockCost());
        JButton saveButton = new JButton("Save inventory");
        saveButton.addActionListener(event -> saveInventory());
        JButton reportButton = new JButton("Export reorder report");
        reportButton.addActionListener(event -> exportReorderReport());

        JPanel buttons = new JPanel();
        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(clearButton);
        buttons.add(calculateButton);
        buttons.add(saveButton);
        buttons.add(reportButton);

        JPanel footer = new JPanel(new BorderLayout(4, 4));
        footer.add(calculationLabel, BorderLayout.NORTH);
        footer.add(buttons, BorderLayout.CENTER);
        footer.add(statusLabel, BorderLayout.SOUTH);

        outer.add(form, BorderLayout.CENTER);
        outer.add(footer, BorderLayout.SOUTH);
        return outer;
    }

    private void addFormField(JPanel panel, String label, JTextField field, int column, int row) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = column;
        constraints.gridy = row;
        constraints.anchor = GridBagConstraints.LINE_END;
        constraints.insets = new Insets(4, 6, 4, 4);
        panel.add(new JLabel(label), constraints);
        constraints.gridx = column + 1;
        constraints.anchor = GridBagConstraints.LINE_START;
        panel.add(field, constraints);
    }

    private void addItem() {
        try {
            ItemInput input = readItemInput();
            inventoryManager.addItem(input.name, input.quantity, input.price, input.reorderLevel);
            saveAndRefresh("Item added.");
            clearForm();
        } catch (IllegalArgumentException | IOException exception) {
            showError(null, exception.getMessage());
        }
    }

    private void updateSelectedItem() {
        InventoryItem selected = getSelectedItem();
        if (selected == null) {
            showError(null, "Select an item in the table before updating it.");
            return;
        }
        try {
            ItemInput input = readItemInput();
            inventoryManager.updateItem(selected.getId(), input.name, input.quantity, input.price, input.reorderLevel);
            saveAndRefresh("Item updated.");
        } catch (IllegalArgumentException | IOException exception) {
            showError(null, exception.getMessage());
        }
    }

    private ItemInput readItemInput() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Enter an item name.");
        }
        int quantity = parseNonNegativeInteger(quantityField.getText(), "Quantity");
        double price;
        try {
            price = Double.parseDouble(priceField.getText().trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Enter a valid unit price.");
        }
        int reorderLevel = parseNonNegativeInteger(reorderLevelField.getText(), "Reorder level");
        return new ItemInput(name, quantity, price, reorderLevel);
    }

    private int parseNonNegativeInteger(String value, String fieldName) {
        try {
            int parsed = Integer.parseInt(value.trim());
            if (parsed < 0) {
                throw new NumberFormatException();
            }
            return parsed;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(fieldName + " must be a non-negative whole number.");
        }
    }

    private void calculateRestockCost() {
        InventoryItem selected = getSelectedItem();
        if (selected == null) {
            showError(null, "Select an item in the table before calculating its restock cost.");
            return;
        }
        try {
            int target = parseNonNegativeInteger(targetQuantityField.getText(), "Restock target");
            int units = selected.replenishmentQtyToReachTarget(target);
            double cost = selected.costToReachTarget(target);
            calculationLabel.setText(units + " unit(s) of " + selected.getName() + " to reach "
                    + target + " in stock; estimated cost: " + currency.format(cost));
        } catch (IllegalArgumentException exception) {
            showError(null, exception.getMessage());
        }
    }

    private void saveInventory() {
        try {
            inventoryManager.saveInventory();
            statusLabel.setText("Inventory saved to " + inventoryManager.getInventoryFile());
        } catch (IOException exception) {
            showError(null, "Could not save inventory: " + exception.getMessage());
        }
    }

    private void exportReorderReport() {
        try {
            inventoryManager.exportReorderReport();
            statusLabel.setText("Reorder report saved to " + inventoryManager.getReorderReportFile());
        } catch (IOException exception) {
            showError(null, "Could not save reorder report: " + exception.getMessage());
        }
    }

    private void saveAndRefresh(String message) throws IOException {
        inventoryManager.saveInventory();
        refreshTable();
        statusLabel.setText(message + " Saved to " + inventoryManager.getInventoryFile());
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        List<InventoryItem> items = inventoryManager.getItems();
        for (InventoryItem item : items) {
            tableModel.addRow(new Object[] {
                    item.getId(),
                    item.getName(),
                    item.getQuantity(),
                    currency.format(item.getPrice()),
                    currency.format(item.inventoryValue()),
                    item.getReorderLevel(),
                    item.needsReorder() ? "REORDER" : "In stock"
            });
        }
        applyFilters();
    }

    private void applyFilters() {
        String search = searchField.getText().trim();
        RowFilter<DefaultTableModel, Integer> textFilter = search.isEmpty()
                ? null
                : RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(search), 0, 1);
        RowFilter<DefaultTableModel, Integer> reorderFilter = reorderOnlyCheckBox.isSelected()
                ? new RowFilter<DefaultTableModel, Integer>() {
                    @Override
                    public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> entry) {
                        return "REORDER".equals(entry.getStringValue(6));
                    }
                }
                : null;
        if (textFilter == null) {
            sorter.setRowFilter(reorderFilter);
        } else if (reorderFilter == null) {
            sorter.setRowFilter(textFilter);
        } else {
            sorter.setRowFilter(RowFilter.andFilter(java.util.Arrays.asList(textFilter, reorderFilter)));
        }
    }

    private void loadSelectedItem() {
        InventoryItem item = getSelectedItem();
        if (item == null) {
            return;
        }
        nameField.setText(item.getName());
        quantityField.setText(Integer.toString(item.getQuantity()));
        priceField.setText(Double.toString(item.getPrice()));
        reorderLevelField.setText(Integer.toString(item.getReorderLevel()));
        targetQuantityField.setText(Integer.toString(item.getReorderLevel() + 1));
        calculationLabel.setText("Inventory value: " + currency.format(item.inventoryValue())
                + (item.needsReorder() ? " - this item needs restocking." : ""));
    }

    private InventoryItem getSelectedItem() {
        int viewRow = inventoryTable.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        int modelRow = inventoryTable.convertRowIndexToModel(viewRow);
        int id = (Integer) tableModel.getValueAt(modelRow, 0);
        return inventoryManager.findById(id);
    }

    private void clearForm() {
        inventoryTable.clearSelection();
        nameField.setText("");
        quantityField.setText("");
        priceField.setText("");
        reorderLevelField.setText("");
        targetQuantityField.setText("");
        calculationLabel.setText("Select an item to calculate its restock cost.");
    }

    private void showError(JFrame frame, String message) {
        JOptionPane.showMessageDialog(frame, message, "Stock Keeping Assistant", JOptionPane.ERROR_MESSAGE);
    }

    private static final class ItemInput {
        private final String name;
        private final int quantity;
        private final double price;
        private final int reorderLevel;

        private ItemInput(String name, int quantity, double price, int reorderLevel) {
            this.name = name;
            this.quantity = quantity;
            this.price = price;
            this.reorderLevel = reorderLevel;
        }
    }
}
