
import java.io.*;
import java.util.*;

class Item {

    private int productCode;
    private String productName;
    private int stockQty;
    private double unitPrice;

    // Default constructor
    public Item() {
    }

    // Parameterized constructor
    public Item(int productCode, String productName, int stockQty, double unitPrice) {
        this.productCode = productCode;
        this.productName = productName;
        this.stockQty = stockQty;
        this.unitPrice = unitPrice;
    }

    public int getProductCode() {
        return productCode;
    }

    public double calculateStockAmount() {
        return stockQty * unitPrice;
    }

    // Method Overloading
    public void showDetails() {
        System.out.println(productCode + " | " + productName
                + " | Qty: " + stockQty
                + " | Price: " + unitPrice);
    }

    public void showDetails(boolean showTotal) {
        showDetails();
        if (showTotal) {
            System.out.println("Total Value: " + calculateStockAmount());
        }
    }

    // Convert object to file format
    public String convertToFileFormat() {
        return productCode + "|" + productName + "|" + stockQty + "|" + unitPrice;
    }

    // Convert file line to object
    public static Item convertFromFile(String record) {
        String[] data = record.split("\\|");
        return new Item(
                Integer.parseInt(data[0]),
                data[1],
                Integer.parseInt(data[2]),
                Double.parseDouble(data[3])
        );
    }
}

public class InventoryApp {

    private static final String DATA_FILE = "inventory_data.txt";
    private static Scanner input = new Scanner(System.in);

    public static void main(String[] args) {

        int option;

        do {
            System.out.println("\n===== Inventory Control System =====");
            System.out.println("1. Insert New Product");
            System.out.println("2. View All Products");
            System.out.println("3. Find Product by Code");
            System.out.println("4. Compute Total Inventory Value");
            System.out.println("5. Exit");
            System.out.print("Choose option: ");

            option = input.nextInt();

            switch (option) {
                case 1:
                    insertProductRecord();
                    break;
                case 2:
                    displayAllRecords();
                    break;
                case 3:
                    searchByProductCode();
                    break;
                case 4:
                    computeTotalInventoryWorth();
                    break;
                case 5:
                    System.out.println("Program terminated.");
                    break;
                default:
                    System.out.println("Invalid option selected.");
            }

        } while (option != 5);
    }

    // Add Product
    private static void insertProductRecord() {

        try {
            System.out.print("Enter Product Code: ");
            int code = input.nextInt();
            input.nextLine();

            if (isDuplicate(code)) {
                System.out.println("Product Code already exists.");
                return;
            }

            System.out.print("Enter Product Name: ");
            String name = input.nextLine();

            System.out.print("Enter Quantity: ");
            int qty = input.nextInt();

            if (qty < 0) {
                System.out.println("Quantity cannot be negative.");
                return;
            }

            System.out.print("Enter Unit Price: ");
            double price = input.nextDouble();

            if (price < 0) {
                System.out.println("Price cannot be negative.");
                return;
            }

            Item item = new Item(code, name, qty, price);

            BufferedWriter writer = new BufferedWriter(new FileWriter(DATA_FILE, true));
            writer.write(item.convertToFileFormat());
            writer.newLine();
            writer.close();

            System.out.println("Product successfully stored.");

        } catch (Exception e) {
            System.out.println("Error occurred while inserting product.");
        }
    }

    // Display All
    private static void displayAllRecords() {

        try {
            BufferedReader reader = new BufferedReader(new FileReader(DATA_FILE));
            String line;

            System.out.println("\n--- Product List ---");

            while ((line = reader.readLine()) != null) {
                Item item = Item.convertFromFile(line);
                item.showDetails();
            }

            reader.close();

        } catch (FileNotFoundException e) {
            System.out.println("No inventory records available.");
        } catch (IOException e) {
            System.out.println("Error while reading file.");
        }
    }

    // Search
    private static void searchByProductCode() {

        System.out.print("Enter Product Code to search: ");
        int searchCode = input.nextInt();
        boolean found = false;

        try {
            BufferedReader reader = new BufferedReader(new FileReader(DATA_FILE));
            String line;

            while ((line = reader.readLine()) != null) {
                Item item = Item.convertFromFile(line);
                if (item.getProductCode() == searchCode) {
                    System.out.println("Product Found:");
                    item.showDetails(true);
                    found = true;
                    break;
                }
            }

            reader.close();

            if (!found) {
                System.out.println("No product found with given code.");
            }

        } catch (Exception e) {
            System.out.println("Error during search operation.");
        }
    }

    // Total Stock Value
    private static void computeTotalInventoryWorth() {

        double totalWorth = 0;

        try {
            BufferedReader reader = new BufferedReader(new FileReader(DATA_FILE));
            String line;

            while ((line = reader.readLine()) != null) {
                Item item = Item.convertFromFile(line);
                totalWorth += item.calculateStockAmount();
            }

            reader.close();
            System.out.println("Total Inventory Worth: " + totalWorth);

        } catch (Exception e) {
            System.out.println("Unable to compute inventory value.");
        }
    }

    // Check Duplicate ID
    private static boolean isDuplicate(int code) {

        try {
            BufferedReader reader = new BufferedReader(new FileReader(DATA_FILE));
            String line;

            while ((line = reader.readLine()) != null) {
                Item item = Item.convertFromFile(line);
                if (item.getProductCode() == code) {
                    reader.close();
                    return true;
                }
            }

            reader.close();
        } catch (Exception e) {
            return false;
        }

        return false;
    }
}
