package com.example.importer;

import com.example.domain.CatalogueProduct;

import java.util.List;

/**
 * The result of importing the test catalogue of a shop (USLP09).
 *
 * @param storeInMall false if the store name of the filter is not a shop of the mall: its lines are
 *                    ignored and the file is not read (forum, 30/10)
 * @param products    the distinct products of that store in the file
 * @param created     how many of them were new in the catalogue
 * @param updated     how many of them were already in the catalogue and were updated
 * @param errors      the problems found in the file
 * @param warnings    the products with different values in the file (worst case kept), and the products
 *                    above 30 kg or 80 l, saved but not shown to customers (forum, 05/11)
 */
public record CatalogueImportResult(boolean storeInMall, List<CatalogueProduct> products,
                                    int created, int updated, List<String> errors, List<String> warnings) {

    /** @return the result for a store name that is not a shop of the mall */
    public static CatalogueImportResult storeNotInMall() {
        return new CatalogueImportResult(false, List.of(), 0, 0, List.of(), List.of());
    }
}
