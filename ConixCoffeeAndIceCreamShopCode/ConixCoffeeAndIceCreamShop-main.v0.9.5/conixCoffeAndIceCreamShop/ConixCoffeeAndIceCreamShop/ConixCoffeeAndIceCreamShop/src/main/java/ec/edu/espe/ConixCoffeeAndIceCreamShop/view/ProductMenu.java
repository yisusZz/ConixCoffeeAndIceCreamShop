
package ec.edu.espe.ConixCoffeeAndIceCreamShop.view;

import ec.edu.espe.ConixCoffeeAndIceCreamShop.model.*;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.ProductJsonManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.ProductFileManager;
import ec.edu.espe.ConixCoffeeAndIceCreamShop.persistence.ProductMongoManager;

import java.io.IOException;
import java.util.List;
import com.mongodb.MongoException;
import java.util.Scanner;

public class ProductMenu {

    private final List<Product> products;
    private final Scanner scanner;
    private final ProductJsonManager productJsonManager;
    private final ProductFileManager productFileManager;

    private final ProductMongoManager productMongoManager =
            new ProductMongoManager();
    private final List<Order> orders;

    public ProductMenu(List<Product> products, List<Order> orders,
            Scanner scanner) {
    this.orders = orders;
    this.products = products;
    this.scanner = scanner;
    this.productJsonManager = new ProductJsonManager();
    this.productFileManager = new ProductFileManager();
    }
    

    public void showMenu() {
        int option;

        do {
            System.out.println("\n--- PRODUCTS ---");
            System.out.println("1. Register product");
            System.out.println("2. List products");
            System.out.println("3. Check profitability");
            System.out.println("4. Update product");
            System.out.println("5. Delete product");
            System.out.println("0. Return");

            option = readInt("Select an option: ");

            switch (option) {
                case 1:
                    registerProduct();
                    break;
                case 2:
                    listProducts();
                    break;
                case 3:
                    showProductProfit();
                    break;
                case 4:
                    updateProduct();
                    break;
                case 5:
                    deleteProduct();
                    break;
                case 0:
                    System.out.println("Returning to main menu.");
                    break;
                default:
                    System.out.println("Invalid option.");
                    break;
            }

        } while (option != 0);
    }

    private void registerProduct() {
        System.out.println("\n1. General product");
        System.out.println("2. Ice cream");
        System.out.println("3. Beverage");

        int type = readInt("Product type: ");

        if (type < 1 || type > 3) {
            System.out.println("Invalid product type.");
            return;
        }

        int id = products.stream()
                .mapToInt(Product::getId)
                .max()
                .orElse(0) + 1;

        String name = readText("Name: ");
        float price = readNonNegativeFloat("Selling price: ");
        float cost = readNonNegativeFloat("Cost: ");

        Product product;

        switch (type) {
            case 2:
                int portions = readPositiveInt("Number of portions: ");
                float extras = readNonNegativeFloat("Extra cost: ");
                String flavour = readText("Flavor: ");

                product = new IceCream(
                        portions, extras, flavour,
                        id, name, price, cost
                );
                break;

            case 3:
                String sizeInput = readText("Size (S, M or L): ");
                char size = Character.toUpperCase(sizeInput.charAt(0));

                if (size != 'S' && size != 'M' && size != 'L') {
                    System.out.println("Invalid size.");
                    return;
                }

                String temperatureInput =
                        readText("Hot beverage? (Y/N): ");

                if (!temperatureInput.equalsIgnoreCase("Y")
                        && !temperatureInput.equalsIgnoreCase("N")) {
                    System.out.println("Enter Y or N.");
                    return;
                }

                boolean hot = temperatureInput.equalsIgnoreCase("Y");

                product = new Beverage(
                        size, hot, id, name, price, cost
                );
                break;

            default:
                product = new OtherProduct(id, name, price, cost);
                break;
        }

        try {
            productMongoManager.createProduct(product);
        } catch (MongoException | IllegalStateException e) {
            System.out.println("Error saving product: " + e.getMessage());
            return;
        }

        products.add(product);
        saveLocalCopies();
        System.out.println("Product registered successfully.");
    }

    private void updateProduct() {
        if (products.isEmpty()) {
            System.out.println("Register products first.");
            return;
        }

        listProducts();
        Product product = findProduct(readInt("Enter product ID: "));

        if (product == null) {
            System.out.println("Product not found.");
            return;
        }

        String oldName = product.getName();
        float oldPrice = product.getSellingPrice();
        float oldCost = product.getCost();

        product.setName(readText("New name: "));
        product.setSellingPrice(readNonNegativeFloat("New selling price: "));
        product.setCost(readNonNegativeFloat("New cost: "));

        boolean updated = false;

        try {
            updated = productMongoManager.updateProduct(product);

            if (!updated) {
                System.out.println("Product not found in MongoDB.");
            }
        } catch (MongoException | IllegalStateException e) {
            System.out.println("Error updating product: " + e.getMessage());
        }

        if (!updated) {
            product.setName(oldName);
            product.setSellingPrice(oldPrice);
            product.setCost(oldCost);
            return;
        }

        saveLocalCopies();
        System.out.println("Product updated successfully.");
    }

    private void deleteProduct() {
        if (products.isEmpty()) {
            System.out.println("Register products first.");
            return;
        }

        listProducts();
        Product product = findProduct(readInt("Enter product ID: "));

        if (product == null) {
            System.out.println("Product not found.");
            return;
        }

        // Orders store the product ID, so a used product cannot be removed.
        boolean usedInOrders = orders.stream()
                .flatMap(order -> order.getOrderDetails().stream())
                .anyMatch(detail ->
                        detail.getProduct().getId() == product.getId());

        if (usedInOrders) {
            System.out.println("This product is part of an order.");
            return;
        }

        if (!readText("Delete " + product.getName() + "? (Y/N): ")
                .equalsIgnoreCase("Y")) {
            return;
        }

        try {
            if (!productMongoManager.deleteProduct(product.getId())) {
                System.out.println("Product not found in MongoDB.");
                return;
            }
        } catch (MongoException | IllegalStateException e) {
            System.out.println("Error deleting product: " + e.getMessage());
            return;
        }

        products.remove(product);
        saveLocalCopies();
        System.out.println("Product deleted successfully.");
    }

    // JSON and CSV files are kept as a local copy.
    private void saveLocalCopies() {
        try {
            productJsonManager.saveProducts(products);
            productFileManager.saveProducts(products);
        } catch (IOException e) {
            System.out.println("Error saving local copy: " + e.getMessage());
        }
    }

    private void listProducts() {
        if (products.isEmpty()) {
            System.out.println("No products registered.");
            return;
        }

        System.out.println("\n--- PRODUCT LIST ---");

        for (Product product : products) {
            System.out.printf(
                    "ID: %d | Name: %s | Price: $%.2f | Cost: $%.2f%n",
                    product.getId(),
                    product.getName(),
                    product.calculateFinalPrice(),
                    product.getCost()
            );
        }
    }

    private void showProductProfit() {
        if (products.isEmpty()) {
            System.out.println("Register products first.");
            return;
        }

        listProducts();

        int id = readInt("Enter product ID: ");
        Product product = findProduct(id);

        if (product == null) {
            System.out.println("Product not found.");
            return;
        }

        System.out.printf(
                "Profit: $%.2f%n",
                product.calculateProfit());

        System.out.printf(
                "Profit margin: %.2f%%%n",
                product.calculateProfitMargin());
    }

    private Product findProduct(int id) {
        for (Product product : products) {
            if (product.getId() == id) {
                return product;
            }
        }

        return null;
    }

    private int readInt(String message) {
        while (true) {
            System.out.print(message);

            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }

    private double readDouble(String message) {
        while (true) {
            System.out.print(message);

            try {
                double value = Double.parseDouble(
                        scanner.nextLine().trim().replace(',', '.'));

                if (Double.isFinite(value)) {
                    return value;
                }

            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }

            System.out.println("The entered value is not valid.");
        }
    }

    private String readText(String message) {
        while (true) {
            System.out.print(message);
            String value = scanner.nextLine().trim();

            if (!value.isEmpty()) {
                return value;
            }

            System.out.println("This field cannot be empty.");
        }
    }

    private float readNonNegativeFloat(String message) {
        while (true) {
            double value = readDouble(message);

            if (value >= 0 && value <= Float.MAX_VALUE) {
                return (float) value;
            }

            System.out.println("Enter a non-negative value.");
        }
    }

    private int readPositiveInt(String message) {
        while (true) {
            int value = readInt(message);

            if (value > 0) {
                return value;
            }

            System.out.println("Enter a number greater than zero.");
        }
    }
}
