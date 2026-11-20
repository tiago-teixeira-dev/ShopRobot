package com.example.mallmap;

import java.util.List;

/**
 * Result of importing the places of a map file into the database (USLP07).
 *
 * @param saved   the places saved in the database
 * @param errors  the errors of the file and the places that could not be saved, one message each
 * @param summary the summary of the saved places by level, type and category
 */
public record MallPlaceImportResult(List<MallPlace> saved, List<String> errors, PlaceSummary summary) {
}
