package com.example.apptwo.importer;

import com.example.dao.DaoException;
import com.example.dao.ShoppingImportDao;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.SortedSet;
import java.util.TreeSet;

/**
 * Imports the levels and shops of a shopping location from a GeoJSON file (USLP06).
 *
 * <p>Reads the file, saves every level found (also the levels without shops)
 * and then each shop. A level or shop that cannot be read or saved is skipped
 * and reported in the errors; the others are still imported.</p>
 */
public class ShoppingImporter {

    private final JsonFileReader reader;
    private final GeoJsonParser parser;
    private final ShoppingImportDao dao;

    /**
     * Creates the importer.
     *
     * @param dao where the imported data is saved
     */
    public ShoppingImporter(ShoppingImportDao dao) {
        this.reader = new JsonFileReader();
        this.parser = new GeoJsonParser();
        this.dao = dao;
    }

    /**
     * Imports a GeoJSON file into a shopping location.
     *
     * @param file       the GeoJSON file
     * @param locationId the shopping location the levels belong to
     * @return the levels and shops that were saved, and every error found
     * @throws JsonReadException if the file is missing, empty or not valid JSON
     */
    public ImportResult importFile(Path file, int locationId) throws JsonReadException {
        ImportResult parsed = parser.parse(reader.read(file));

        SortedSet<Integer> levels = new TreeSet<>();
        List<ImportedShop> saved = new ArrayList<>();
        List<String> errors = new ArrayList<>(parsed.errors());

        for (int level : parsed.levels()) {
            try {
                dao.saveLevel(locationId, level);
                levels.add(level);
            } catch (DaoException e) {
                errors.add("Level " + level + ": could not be saved in the database.");
            }
        }

        for (ImportedShop shop : parsed.shops()) {
            try {
                dao.saveShop(locationId, shop.name(), shop.type(), shop.levelNumber(), toArrays(shop.polygon()));
                saved.add(shop);
            } catch (DaoException e) {
                errors.add(shop.sourceId() + " (" + shop.name() + "): could not be saved in the database.");
            }
        }
        return new ImportResult(levels, saved, errors);
    }

    /** Converts the corners to {latitude, longitude} pairs, the format of the DAO. */
    private List<double[]> toArrays(List<Coordinate> polygon) {
        List<double[]> points = new ArrayList<>();
        for (Coordinate corner : polygon) {
            points.add(new double[]{corner.latitude(), corner.longitude()});
        }
        return points;
    }
}