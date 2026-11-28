package SKA;

public class InventoryItem {
    private final int id;
    private String name;
    private int quantity;
    private double price;
    private int reorderLevel;

    public InventoryItem(int id, String name, int quantity, double price, int reorderLevel) {
        if (id < 1) {
            throw new IllegalArgumentException("Item ID must be positive.");
        }
        validateName(name);
        if (quantity < 0 || reorderLevel < 0) {
            throw new IllegalArgumentException("Quantity and reorder level must be non-negative.");
        }
        if (!Double.isFinite(price) || price < 0) {
            throw new IllegalArgumentException("Price must be a finite, non-negative number.");
        }
        this.id = id;
        this.name = name.trim();
        this.quantity = quantity;
        this.price = price;
        this.reorderLevel = reorderLevel;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getQuantity() { return quantity; }
    public double getPrice() { return price; }
    public int getReorderLevel() { return reorderLevel; }

    public void update(String name, int quantity, double price, int reorderLevel) {
        validateName(name);
        if (quantity < 0 || reorderLevel < 0) {
            throw new IllegalArgumentException("Quantity and reorder level must be non-negative.");
        }
        if (!Double.isFinite(price) || price < 0) {
            throw new IllegalArgumentException("Price must be a finite, non-negative number.");
        }
        this.name = name.trim();
        this.quantity = quantity;
        this.price = price;
        this.reorderLevel = reorderLevel;
    }

    public double inventoryValue() {
        return quantity * price;
    }

    public boolean needsReorder() {
        return quantity <= reorderLevel;
    }

    
    public double costToReachTarget(int targetQty) {
        if (targetQty < 0) {
            throw new IllegalArgumentException("Target quantity must be non-negative.");
        }
        int replenishmentQty = Math.max(0, targetQty - quantity);
        return replenishmentQty * price;
    }

    public int replenishmentQtyToReachTarget(int targetQty) {
        if (targetQty < 0) {
            throw new IllegalArgumentException("Target quantity must be non-negative.");
        }
        return Math.max(0, targetQty - quantity);
    }

    private static void validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Item name cannot be empty.");
        }
        if (name.indexOf('\n') >= 0 || name.indexOf('\r') >= 0) {
            throw new IllegalArgumentException("Item name cannot contain line breaks.");
        }
    }
}
