package com.example.importer;

import com.example.domain.CatalogueProduct;

import java.util.List;

/**
 * The result of reading the orders file for one shop (USLP09).
 *
 * @param products the distinct products of the shop, sorted by name
 * @param errors   the problems found in the lines of the file (one message per bad line)
 */
public record CatalogueReadResult(List<CatalogueProduct> products, List<String> errors) {
}