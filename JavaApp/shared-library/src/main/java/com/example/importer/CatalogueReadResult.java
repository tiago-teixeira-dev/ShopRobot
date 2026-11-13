package com.example.importer;

import com.example.domain.CatalogueProduct;

import java.util.List;

/**
 * The result of reading the orders file for one store name (USLP09).
 *
 * @param products the distinct products of the store, sorted by name
 * @param errors   the problems found in the lines of the file (one message per bad line)
 * @param warnings one message per product whose lines have different weight, volume or cooling;
 *                 the worst case was kept (forum, 30/10)
 */
public record CatalogueReadResult(List<CatalogueProduct> products, List<String> errors, List<String> warnings) {
}
