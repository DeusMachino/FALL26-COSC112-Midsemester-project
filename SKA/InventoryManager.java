package SKA;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class InventoryManager {
    private final Path inventoryFile;
    private final Path reorderReportFile;
    private final ArrayList<InventoryItem> items = new ArrayList<>();

    public InventoryManager() {
        this(Paths.get("inventory.csv"), Paths.get("reorder-report.csv"));
    }

    public InventoryManager(Path inventoryFile, Path reorderReportFile) {
        this.inventoryFile = inventoryFile;
        this.reorderReportFile = reorderReportFile;
    }

    public void loadInventory() throws IOException {
        items.clear();
        if (!Files.exists(inventoryFile)) {
            return;
        }
        List<String> lines = Files.readAllLines(inventoryFile, StandardCharsets.UTF_8);
        for (int lineNumber = 0; lineNumber < lines.size(); lineNumber++) {
            String line = lines.get(lineNumber);
            if (line.trim().isEmpty()) {
                continue;
            }
            if (lineNumber == 0 && line.startsWith("id,")) {
                continue;
            }
            try {
                List<String> columns = parseCsvLine(line);
                if (columns.size() != 5) {
                    throw new IllegalArgumentException("Expected 5 columns.");
                }
                InventoryItem item = new InventoryItem(
                        Integer.parseInt(columns.get(0)),
                        columns.get(1),
                        Integer.parseInt(columns.get(2)),
                        Double.parseDouble(columns.get(3)),
                        Integer.parseInt(columns.get(4)));
                if (findById(item.getId()) != null) {
                    throw new IllegalArgumentException("Duplicate item ID " + item.getId() + ".");
                }
                items.add(item);
            } catch (IllegalArgumentException exception) {
                throw new IOException("Invalid inventory record at line " + (lineNumber + 1)
                        + ": " + exception.getMessage(), exception);
            }
        }
    }

    public void saveInventory() throws IOException {
        createParentDirectory(inventoryFile);
        try (BufferedWriter writer = Files.newBufferedWriter(inventoryFile, StandardCharsets.UTF_8)) {
            writer.write("id,name,quantity,price,reorderLevel");
            writer.newLine();
            for (InventoryItem item : items) {
                writer.write(item.getId() + "," + escapeCsv(item.getName()) + ","
                        + item.getQuantity() + "," + item.getPrice() + "," + item.getReorderLevel());
                writer.newLine();
            }
        }
    }

    public void exportReorderReport() throws IOException {
        createParentDirectory(reorderReportFile);
        try (BufferedWriter writer = Files.newBufferedWriter(reorderReportFile, StandardCharsets.UTF_8)) {
            writer.write("id,name,currentQuantity,reorderLevel,unitPrice,inventoryValue,unitsToReachTarget,targetCost");
            writer.newLine();
            for (InventoryItem item : items) {
                if (item.needsReorder()) {
                    int targetQuantity = item.getReorderLevel() + 1;
                    writer.write(item.getId() + "," + escapeCsv(item.getName()) + ","
                            + item.getQuantity() + "," + item.getReorderLevel() + ","
                            + item.getPrice() + "," + item.inventoryValue() + ","
                            + item.replenishmentQtyToReachTarget(targetQuantity) + ","
                            + item.costToReachTarget(targetQuantity));
                    writer.newLine();
                }
            }
        }
    }

    public InventoryItem addItem(String name, int quantity, double price, int reorderLevel) {
        int id = 1;
        for (InventoryItem item : items) {
            id = Math.max(id, item.getId() + 1);
        }
        InventoryItem item = new InventoryItem(id, name, quantity, price, reorderLevel);
        items.add(item);
        return item;
    }

    public void updateItem(int id, String name, int quantity, double price, int reorderLevel) {
        InventoryItem item = findById(id);
        if (item == null) {
            throw new IllegalArgumentException("The selected item no longer exists.");
        }
        item.update(name, quantity, price, reorderLevel);
    }

    public InventoryItem findById(int id) {
        for (InventoryItem item : items) {
            if (item.getId() == id) {
                return item;
            }
        }
        return null;
    }

    public List<InventoryItem> getItems() {
        return new ArrayList<>(items);
    }

    public Path getInventoryFile() {
        return inventoryFile;
    }

    public Path getReorderReportFile() {
        return reorderReportFile;
    }

    private static void createParentDirectory(Path file) throws IOException {
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
    }

    private static String escapeCsv(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private static List<String> parseCsvLine(String line) {
        List<String> values = new ArrayList<>();
        StringBuilder value = new StringBuilder();
        boolean quoted = false;
        for (int index = 0; index < line.length(); index++) {
            char character = line.charAt(index);
            if (quoted) {
                if (character == '"' && index + 1 < line.length() && line.charAt(index + 1) == '"') {
                    value.append('"');
                    index++;
                } else if (character == '"') {
                    quoted = false;
                } else {
                    value.append(character);
                }
            } else if (character == ',' ) {
                values.add(value.toString());
                value.setLength(0);
            } else if (character == '"' && value.length() == 0) {
                quoted = true;
            } else {
                value.append(character);
            }
        }
        if (quoted) {
            throw new IllegalArgumentException("Unclosed quoted field.");
        }
        values.add(value.toString());
        return values;
    }
}
