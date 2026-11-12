package com.example.importer;

import com.example.domain.CatalogueProduct;

import java.util.List;

/**
 * The result of importing the test catalogue of a shop (USLP09).
 *
 * @param shopFound true if the shop exists in the database
 * @param products  the distinct products of the shop in the file
 * @param saved     how many of them were new in the catalogue
 * @param errors    the problems found in the file
 */
public record CatalogueImportResult(boolean shopFound, List<CatalogueProduct> products, int saved,
                                    List<String> errors) {

    /** @return the result for a shop that is not in the database */
    public static CatalogueImportResult shopNotFound() {
        return new CatalogueImportResult(false, List.of(), 0, List.of());
    }
}