package com.example.importer;

import com.example.dao.ProductCatalogueDao;

import java.io.IOException;
import java.nio.file.Path;

/** Imports the test catalogue of a shop from the orders file (USLP09). */
public class ProductCatalogueImporter {

    /** Price of every imported product, in euros (AC5). */
    public static final double DEFAULT_PRICE = 10.0;
    /** Stock of every imported product, in units (AC5). */
    public static final int DEFAULT_STOCK = 5;

    private final ProductCatalogueDao dao;
    private final ProductCatalogueReader reader;

    public ProductCatalogueImporter(ProductCatalogueDao dao, ProductCatalogueReader reader) {
        this.dao = dao;
        this.reader = reader;
    }

    public CatalogueImportResult importCatalogue(String shopName, Path ordersFile) throws IOException {
        throw new UnsupportedOperationException("USLP09: implemented in #140");
    }
}