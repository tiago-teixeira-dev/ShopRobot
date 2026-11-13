package com.example.importer;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Reads the distinct products of one store from the orders file (USLP09).
 *
 * <p>When a product appears in several lines with different values, the worst case is kept:
 * the highest weight, the highest volume, and cooling if any line needs it; and a warning
 * is added (forum, 30/10).</p>
 */
public class ProductCatalogueReader {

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
        throw new UnsupportedOperationException("USLP09: implemented in #137");
    }
}
