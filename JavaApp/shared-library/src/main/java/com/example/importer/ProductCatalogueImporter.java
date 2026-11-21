package com.example.importer;

import com.example.dao.CatalogueSaveResult;
import com.example.dao.ProductCatalogueDao;
import com.example.domain.CatalogueProduct;
import com.example.domain.MallShop;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Imports the test catalogue of a shop from the orders file (USLP09).
 *
 * <p>The Merchant chooses the shop that gets the catalogue (one of the shops with that name) and,
 * apart, the store name that filters the lines of the file; it may be another shop (forum, 11/11).
 * A store name that is not a shop of the mall is ignored (forum, 30/10).</p>
 *
 * <p>A product above 30 kg or 80 l is saved but not shown to customers, because the robots carry at most
 * 30 kg and 80 l (forum, 05/11): the database saves it as not available, and the import gives a warning.</p>
 */
public class ProductCatalogueImporter {

    /** Price of every new product, in euros (AC5). */
    public static final double DEFAULT_PRICE = 10.0;
    /** Stock of every new product, in units (AC5). */
    public static final int DEFAULT_STOCK = 5;
    /** Heaviest product shown to customers, in kg: what a robot carries (forum, 05/11). */
    public static final double MAX_WEIGHT = 30.0;
    /** Biggest product shown to customers, in litres: what a robot carries (forum, 05/11). */
    public static final double MAX_VOLUME = 80.0;

    private final ProductCatalogueDao dao;
    private final ProductCatalogueReader reader;

    /**
     * Creates the importer.
     *
     * @param dao    finds the shops and saves the products
     * @param reader reads the products from the file
     */
    public ProductCatalogueImporter(ProductCatalogueDao dao, ProductCatalogueReader reader) {
        this.dao = dao;
        this.reader = reader;
    }

    /**
     * The shops of the mall with that name, for the Merchant to choose one (AC1).
     *
     * @param shopName the name typed by the Merchant (surrounding spaces are ignored)
     * @return the shops with that name; empty if there is none
     */
    public List<MallShop> findShops(String shopName) {
        return dao.findShopsByName(shopName.trim());
    }

    /**
     * Imports into the chosen shop the products of a store of the orders file.
     *
     * @param shopId     id of the chosen shop, that gets the catalogue
     * @param storeName  the store name that filters the lines of the file (AC2)
     * @param ordersFile the orders file
     * @return the products, how many were new or updated, the problems and the warnings
     * @throws IOException if the file cannot be read
     */
    public CatalogueImportResult importCatalogue(int shopId, String storeName, Path ordersFile) throws IOException {
        String store = storeName.trim();
        // D2: a store that is not a shop of the mall is ignored before reading the file (forum, 30/10)
        if (dao.findShopsByName(store).isEmpty()) {
            return CatalogueImportResult.storeNotInMall();
        }
        CatalogueReadResult read = reader.read(ordersFile, store);
        if (read.products().isEmpty()) {
            return new CatalogueImportResult(true, read.products(), 0, 0, read.errors(), read.warnings());
        }
        // D3: the defaults are used only for the new products; the DAO keeps the price and stock of the others
        CatalogueSaveResult saved = dao.saveCatalogue(shopId, read.products(), DEFAULT_PRICE, DEFAULT_STOCK);
        return new CatalogueImportResult(true, read.products(), saved.created(), saved.updated(),
                read.errors(), withRobotLimitWarnings(read));
    }

    /**
     * The warnings of the file, followed by one warning per product above 30 kg or 80 l,
     * which the database saves as not available (forum, 05/11).
     *
     * @param read the products and the warnings read from the file
     * @return every warning
     */
    private static List<String> withRobotLimitWarnings(CatalogueReadResult read) {
        List<String> warnings = new ArrayList<>(read.warnings());
        for (CatalogueProduct product : read.products()) {
            if (product.weight() > MAX_WEIGHT || product.volume() > MAX_VOLUME) {
                warnings.add(product.name() + ": " + product.weight() + " kg, " + product.volume()
                        + " l, more than 30 kg or 80 l: not shown to customers");
            }
        }
        return warnings;
    }
}
