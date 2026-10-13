package com.example.apptwo.importer;

import java.util.List;
import java.util.SortedSet;

/**
 * Result of reading a GeoJSON file: the levels and shops found and the problems detected.
 *
 * @param levels levels found, in order
 * @param shops  shops that can be imported
 * @param errors one message per element that could not be imported
 */
public record ImportResult(SortedSet<Integer> levels, List<ImportedShop> shops, List<String> errors) {
}