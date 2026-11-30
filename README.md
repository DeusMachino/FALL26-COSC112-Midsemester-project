//vs code
# Stock Keeping Assistant

Stock Keeping Assistant is a desktop inventory application for grocery and convenience-store items. It provides a searchable inventory table, item editing, reorder indicators, restock cost estimates, automatic CSV saves, and CSV reorder reports.

## Download

### Option 1: Download the source

1. Open the project's GitHub page.
2. Select **Code** > **Download ZIP**.
3. Extract the ZIP file to a folder such as `Downloads\StockKeepingAssistant`.
4. Keep the `SKA` source folder and `inventory.csv` file together in the extracted project folder.

### Option 2: Clone with Git

If Git is installed:

```powershell
git clone <repository-url>
cd FALL26-COSC112-Midsemester-project-main
```

Replace `<repository-url>` with the URL of this project's GitHub repository.

## Requirements

- A Java 11 or newer JDK
- A graphical desktop environment

Java must include the Java Development Kit (`javac`), not only the Java Runtime Environment.

### Check and install Java

Open PowerShell or Command Prompt and run:

```powershell
java -version
javac -version
```

Both commands should display a Java 11 or newer version. If Java is missing or the commands are not recognized, 
install a JDK from [Oracle](https://www.oracle.com/java/technologies/downloads/) or your operating system's package manager.

## Run from the command line

1. Open PowerShell or Command Prompt.
2. Change to the extracted or cloned project folder:

   ```powershell
   cd "C:\path\to\FALL26-COSC112-Midsemester-project-main"
   ```

3. Compile the Java source:

   ```powershell
   javac -d out .\SKA\*.java
   ```

4. Start the application:

   ```powershell
   java -cp out SKA.SKU
   ```

The application window should open with the title **Stock Keeping Assistant - Grocery & Convenience**.

## Run in VS Code

1. Install the **Extension Pack for Java** from the VS Code Extensions marketplace.
2. Open the project folder in VS Code.
3. **Open [SKA/SKU.java](SKA/SKU.java).**
4. Open the Java **Run** menu above `public class SKU`, or press `F5`.

Always open the project folder as the workspace root. The app reads and writes CSV files relative to the current working directory.

## Using the app

### Browse and filter inventory

- Use the search field to find items by ID or name.
- Select **Show items needing reorder** to display only items at or below their reorder level.
- Select a row to load that item's values into the form.

### Add an item

1. Enter the item name, quantity, unit price, and reorder level.
3. Select **Add item**.
4. The item receives a new ID, and the inventory is automatically saved.

Quantity and reorder level must be non-negative whole numbers. Unit price must be a valid non-negative number.
  Reorder level is the threshold for when you want to order new items. When you go below the reorder level, it will tell you you need to restock.

### Update an item

1. Select the item in the table.
2. Change the fields in the form.
3. Select **Update selected**.

**The app does not currently provide a delete button.**
Deleting entries from the cvs file also doesn't work

### Clear the form

Select **Clear form** to deselect the table row and reset all entry fields.

### Calculate restock cost

1. Select an item.
2. Enter a restock target in **Restock target**.
3. Select **Calculate restock cost**.

The app reports how many units are needed and the estimated cost based on the item's unit price.

### Save inventory

Select **Save inventory** to write the current inventory to `inventory.csv`.

Changes made with **Add item** or **Update selected** are also saved automatically.

### Export the reorder report

Select **Export reorder report** to create `reorder-report.csv`. The report includes only items whose quantity is at or below the reorder level.

## CSV files

- `inventory.csv` stores the inventory.
- `reorder-report.csv` stores the latest reorder report.

The inventory file header is:

```csv
id, name, quantity, price, reorderLevel
```

Keep CSV values valid before manually editing `inventory.csv`. Item quantities and reorder levels must be non-negative integers, and prices must be valid non-negative numbers. Duplicate item IDs are not allowed.
