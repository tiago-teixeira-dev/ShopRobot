package com.example.apptwo.ui;

import com.example.dao.DaoException;
import com.example.domain.CatalogueProduct;
import com.example.domain.MallShop;
import com.example.importer.CatalogueImportResult;
import com.example.importer.ProductCatalogueImporter;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * Back-office option that imports the test product catalogue of a shop from orders.csv (USLP09).
 *
 * <p>The Merchant chooses the shop (from a list when several shops have that name, R3), then
 * the store name that filters the lines of the file (R7) and the file. The result shows the
 * warnings, the problems, a summary and the products.</p>
 */
public class ProductCatalogueUI {

    /** Orders file proposed when the user presses Enter without typing a path. */
    static final String DEFAULT_ORDERS_FILE = "data/orders.csv";

    private final Scanner in;
    private final PrintStream out;
    private final ProductCatalogueImporter importer;

    /**
     * Creates the option.
     *
     * @param in       where the user's answers are read from (the menu's Scanner)
     * @param out      where the messages are written to
     * @param importer finds the shops and imports the catalogue
     */
    public ProductCatalogueUI(Scanner in, PrintStream out, ProductCatalogueImporter importer) {
        this.in = in;
        this.out = out;
        this.importer = importer;
    }

    /** Asks the shop, the filter and the file, imports the catalogue and shows the result. */
    public void run() {
        out.print("Shop name: ");
        String shopName = readLine();
        if (shopName.isEmpty()) {
            out.println("No shop name given.");
            return;
        }

        MallShop shop;
        String storeName;
        Path file = null;
        CatalogueImportResult result;
        try {
            shop = chooseShop(shopName);
            if (shop == null) {
                return;
            }
            out.print("Store name to filter orders.csv [" + shop.name() + "]: ");
            String typed = readLine();
            storeName = typed.isEmpty() ? shop.name() : typed;
            out.print("Orders file [" + DEFAULT_ORDERS_FILE + "]: ");
            String path = readLine();
            file = Path.of(path.isEmpty() ? DEFAULT_ORDERS_FILE : path);
            result = importer.importCatalogue(shop.shopId(), storeName, file);
        } catch (IOException e) {
            out.println("Error: could not read the file " + file);
            return;
        } catch (DaoException e) {
            out.println("Error: " + e.getMessage());
            return;
        }
        printResult(shop, storeName, result);
    }

    /**
     * Finds the shops with that name and, when there are several, asks the Merchant to choose (R3, D7).
     *
     * @param shopName the name typed by the Merchant
     * @return the chosen shop, or null if there is none or the choice is invalid (a message was shown)
     */
    private MallShop chooseShop(String shopName) {
        List<MallShop> shops = importer.findShops(shopName);
        if (shops.isEmpty()) {
            out.println("Shop not found: " + shopName);
            return null;
        }
        if (shops.size() == 1) {
            return shops.get(0);
        }
        for (int i = 0; i < shops.size(); i++) {
            out.println((i + 1) + " - " + describe(shops.get(i)));
        }
        out.print("Choose the shop: ");
        String choice = readLine();
        try {
            int number = Integer.parseInt(choice);
            if (number >= 1 && number <= shops.size()) {
                return shops.get(number - 1);
            }
        } catch (NumberFormatException e) {
            // not a number: same message as a number out of the list
        }
        out.println("Invalid choice.");
        return null;
    }

    /** Shows the warnings, the problems, the summary and the table of products. */
    private void printResult(MallShop shop, String storeName, CatalogueImportResult result) {
        if (!result.storeInMall()) {
            out.println(storeName + " is not a shop of the mall: its lines are ignored.");
            return;
        }
        for (String warning : result.warnings()) {
            out.println("Warning: " + warning);
        }
        for (String error : result.errors()) {
            out.println("Problem: " + error);
        }
        if (result.products().isEmpty()) {
            out.println("The file has no products of " + storeName + ".");
            return;
        }
        out.println("Catalogue of " + shop.name() + " (" + sourceOf(shop) + "): "
                + result.products().size() + " product(s) in the file, "
                + result.created() + " new, " + result.updated() + " updated.");
        out.println(String.format(Locale.ROOT, "%-25s %11s %10s %-7s",
                "Product", "Weight (kg)", "Volume (L)", "Cooling"));
        for (CatalogueProduct p : result.products()) {
            out.println(String.format(Locale.ROOT, "%-25s %11.2f %10.2f %-7s",
                    p.name(), p.weight(), p.volume(), p.refrigerated() ? "yes" : "no"));
        }
        // the price and the stock are not in the table: the updated products keep their own (R5)
        out.println(String.format(Locale.ROOT, "New products: price %.2f euros, stock %d units.",
                ProductCatalogueImporter.DEFAULT_PRICE, ProductCatalogueImporter.DEFAULT_STOCK));
        if (result.updated() > 0) {
            out.println("Updated products: new weight, volume and cooling; price and stock kept.");
        }
    }

    /** A shop as shown in the list, for example "Worten | level 0 | way/1368168053". */
    private static String describe(MallShop shop) {
        return shop.name() + " | level " + level(shop.level()) + " | " + sourceOf(shop);
    }

    private static String sourceOf(MallShop shop) {
        return shop.sourceId() == null ? "no map id" : shop.sourceId();
    }

    /** A level without ".0" when it is whole: 0.0 → "0", 0.5 → "0.5". */
    private static String level(double value) {
        return value == Math.rint(value) ? String.valueOf((long) value) : String.valueOf(value);
    }

    private String readLine() {
        return in.hasNextLine() ? in.nextLine().trim() : "";
    }
}
