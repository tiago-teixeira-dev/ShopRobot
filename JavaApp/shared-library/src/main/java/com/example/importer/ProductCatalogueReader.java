package com.example.importer;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Reads the distinct products of one shop from the orders file (USLP09).
 */
public class ProductCatalogueReader {

    /**
     * Reads the products of the given shop.
     *
     * @param ordersFile the orders file
     * @param shopName   the name of the shop (case and surrounding spaces are ignored)
     * @return the distinct products of the shop and the problems found
     * @throws IOException if the file cannot be read
     */
    public CatalogueReadResult read(Path ordersFile, String shopName) throws IOException {
        throw new UnsupportedOperationException("USLP09: implemented in #137");
    }
}