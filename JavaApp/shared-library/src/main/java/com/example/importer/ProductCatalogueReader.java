package com.example.importer;

import com.example.domain.CatalogueProduct;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Reads the distinct products of one store from the orders file (USLP09).
 *
 * <p>Each line of the file is one ordered item; only the lines of the given store are read.
 * When a product appears in several lines with different values, the worst case is kept:
 * the highest weight, the highest volume, and cooling if any line needs it; and a warning
 * is added (forum, 30/10). A line that cannot be read is skipped and reported.
 * This class does not use the database.</p>
 */
public class ProductCatalogueReader {

    private static final int COLUMNS = 8;
    private static final int PRODUCT = 2;
    private static final int STORE = 3;
    private static final int WEIGHT = 4;
    private static final int VOLUME = 5;
    private static final int COOLING = 6;

    /**
     * Reads the products of the given store.
     *
     * @param ordersFile the orders file
     * @param storeName  the value of the {@code store_name} column to keep (case and surrounding
     *                   spaces are ignored)
     * @return the distinct products of the store, the problems and the warnings
     * @throws IOException if the file cannot be read
     */
    public CatalogueReadResult read(Path ordersFile, String storeName) throws IOException {
        List<String> lines = Files.readAllLines(ordersFile);
        String store = storeName.trim();
        // key: the product name in lower case, so "Livros" and "LIVROS" are the same product
        Map<String, CatalogueProduct> products = new LinkedHashMap<>();
        Set<String> withDifferentValues = new HashSet<>();
        List<String> errors = new ArrayList<>();

        // line 1 is the header; the line number is i + 1 because the list starts at 0
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            int lineNumber = i + 1;
            if (line.isBlank()) {
                continue;
            }
            // -1 keeps the empty columns at the end, so a missing value is not lost
            String[] data = line.split(",", -1);
            if (data.length != COLUMNS) {
                errors.add("Line " + lineNumber + ": expected " + COLUMNS + " columns, found " + data.length + ".");
                continue;
            }
            if (!data[STORE].trim().equalsIgnoreCase(store)) {
                continue;
            }
            CatalogueProduct read = readProduct(data, lineNumber, errors);
            if (read == null) {
                continue;
            }

            String key = read.name().toLowerCase(Locale.ROOT);
            CatalogueProduct known = products.get(key);
            if (known == null) {
                products.put(key, read);
            } else {
                if (known.weight() != read.weight() || known.volume() != read.volume()
                        || known.refrigerated() != read.refrigerated()) {
                    withDifferentValues.add(key);
                }
                products.put(key, worstCase(known, read));
            }
        }

        List<CatalogueProduct> sorted = new ArrayList<>(products.values());
        sorted.sort(Comparator.comparing(CatalogueProduct::name, String.CASE_INSENSITIVE_ORDER));
        List<String> warnings = new ArrayList<>();
        for (CatalogueProduct product : sorted) {
            if (withDifferentValues.contains(product.name().toLowerCase(Locale.ROOT))) {
                warnings.add(warning(product));
            }
        }
        return new CatalogueReadResult(sorted, errors, warnings);
    }

    /**
     * Reads the product of one line of the store, checking its values.
     *
     * @param data       the 8 columns of the line
     * @param lineNumber the number of the line in the file, for the messages
     * @param errors     where a problem of the line is added
     * @return the product of the line, or null if a value is not valid (a problem was added)
     */
    private static CatalogueProduct readProduct(String[] data, int lineNumber, List<String> errors) {
        String name = data[PRODUCT].trim();
        if (name.isEmpty()) {
            errors.add("Line " + lineNumber + ": the product has no name.");
            return null;
        }
        double weight;
        double volume;
        try {
            weight = Double.parseDouble(data[WEIGHT].trim());
            volume = Double.parseDouble(data[VOLUME].trim());
        } catch (NumberFormatException e) {
            errors.add("Line " + lineNumber + ": invalid weight or volume.");
            return null;
        }
        if (weight <= 0 || volume <= 0) {
            errors.add("Line " + lineNumber + ": the weight and the volume must be greater than zero.");
            return null;
        }
        String cooling = data[COOLING].trim();
        if (!cooling.equalsIgnoreCase("true") && !cooling.equalsIgnoreCase("false")) {
            errors.add("Line " + lineNumber + ": needs_cooling must be true or false.");
            return null;
        }
        return new CatalogueProduct(name, weight, volume, Boolean.parseBoolean(cooling));
    }

    /**
     * The worst case of two lines of the same product: the highest weight, the highest volume
     * (each on its own) and cooling if one of them needs it (forum, 30/10). The name of the
     * first line is kept.
     */
    private static CatalogueProduct worstCase(CatalogueProduct known, CatalogueProduct read) {
        return new CatalogueProduct(known.name(),
                Math.max(known.weight(), read.weight()),
                Math.max(known.volume(), read.volume()),
                known.refrigerated() || read.refrigerated());
    }

    /** The warning of a product whose lines had different values, with the values kept. */
    private static String warning(CatalogueProduct product) {
        return product.name() + ": different values in the file, kept " + product.weight() + " kg, "
                + product.volume() + " l, " + (product.refrigerated() ? "cooling" : "no cooling");
    }
}
