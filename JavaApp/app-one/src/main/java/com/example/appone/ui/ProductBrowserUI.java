package com.example.appone.ui;

import com.example.dao.DaoException;
import com.example.dao.ProductDao;
import com.example.domain.Customer;
import com.example.domain.MallShop;
import com.example.domain.ProductDetails;
import com.example.domain.ProductSummary;

import java.io.PrintStream;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Scanner;

/** browse the products of a shop and add them to the cart. */
public class ProductBrowserUI {

    private final ProductDao productDao;
    private final Customer customer;
    private final Scanner scanner;
    private final PrintStream out;

    public ProductBrowserUI(ProductDao productDao, Customer customer, Scanner scanner, PrintStream out) {
        this.productDao = productDao;
        this.customer = customer;
        this.scanner = scanner;
        this.out = out;
    }

    /** Shows the shops until the customer chooses 0; each chosen shop is browsed. */
    public void run() {
        List<MallShop> shops = productDao.findShops();
        if (shops.isEmpty()) {
            out.println("No shops available.");
            return;
        }
        MallShop shop = chooseShop(shops);
        while (shop != null) {
            browse(shop);
            shop = chooseShop(shops);
        }
    }

    /** Shows the numbered list of shops and returns the chosen one, or null for 0. */
    private MallShop chooseShop(List<MallShop> shops) {
        while (true) {
            out.println("\n--- Shops ---");
            for (int i = 0; i < shops.size(); i++) {
                out.println((i + 1) + ". " + shops.get(i).name());
            }
            out.println("0. Back");
            out.print("Choose a shop: ");
            int choice = readNumber();
            if (choice == 0) {
                return null;
            }
            if (choice >= 1 && choice <= shops.size()) {
                return shops.get(choice - 1);
            }
            out.println("Invalid option! Please try again.");
        }
    }

    /** The beginning of the process for one shop: count, filter, list and product code. */
    private void browse(MallShop shop) {
        while (true) {
            out.println("\n" + shop.name() + " has " + productDao.countProducts(shop.shopId()) + " products.");
            out.print("Start of the product name (Enter for all): ");
            String prefix = scanner.nextLine().trim();
            List<ProductSummary> products = productDao.findProducts(shop.shopId(), prefix);
            out.println(products.size() + " products match.");
            for (ProductSummary product : products) {
                out.println(product.productId() + " - " + product.name());
            }
            out.print("Product code (0 to go back): ");
            int code = readNumber();
            if (code == 0) {
                return;
            }
            if (code < 0) {
                out.println("Enter a product code from the list.");
                continue;
            }
            openProduct(shop, code);
        }
    }

    /** Shows the details of a product of the shop and adds the chosen quantity to the cart (AC4, AC5). */
    private void openProduct(MallShop shop, int code) {
        Optional<ProductDetails> found = productDao.findProduct(shop.shopId(), code);
        if (found.isEmpty()) {
            out.println("Product " + code + " not found.");
            return;
        }
        ProductDetails product = found.get();
        showDetails(product);
        int quantity = askQuantity(product.stock());
        if (quantity > 0) {
            try {
                productDao.addToCart(customer.getCustomerId(), product.productId(), quantity);
                out.println("Added " + quantity + " x " + product.name() + " to your cart.");
            } catch (DaoException e) {
                out.println("Could not add: your cart would have more than the " + product.stock() + " units in stock.");
            }
        }
    }

    /** Prints the description, price, weight, volume, cooling and stock of a product. */
    private void showDetails(ProductDetails product) {
        out.println("\n--- " + product.name() + " ---");
        out.println("Description: " + (product.description() == null ? "-" : product.description()));
        out.println(String.format(Locale.ROOT, "Price: %.2f €", product.price()));
        out.println(String.format(Locale.ROOT, "Weight: %.2f kg", product.weight()));
        out.println(String.format(Locale.ROOT, "Volume: %.2f l", product.volume()));
        out.println("Refrigerated: " + (product.refrigerated() ? "yes" : "no"));
        out.println("Stock: " + product.stock());
    }

    /** Asks until a valid quantity is given; 0 means go back. */
    private int askQuantity(int stock) {
        while (true) {
            out.print("Quantity to add (0 to go back): ");
            int quantity = readNumber();
            if (quantity == 0) {
                return 0;
            }
            if (quantity < 0) {
                out.println("Enter a whole number greater than 0.");
            } else if (quantity > stock) {
                out.println("Only " + stock + " units in stock.");
            } else {
                return quantity;
            }
        }
    }

    /** Reads a whole number; any other text gives -1. */
    private int readNumber() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
