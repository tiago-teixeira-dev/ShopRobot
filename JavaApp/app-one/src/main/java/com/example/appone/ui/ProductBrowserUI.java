package com.example.appone.ui;

import com.example.dao.ProductDao;
import com.example.domain.Customer;
import com.example.domain.MallShop;
import com.example.domain.ProductSummary;

import java.io.PrintStream;
import java.util.List;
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
            openProduct(shop, code);
        }
    }

    private void openProduct(MallShop shop, int code) {
        out.println("Product details are not available yet.");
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
