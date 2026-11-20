package com.example.mallmap;

import com.example.dao.MallPlaceDao;
import com.example.indoor.MapReadException;

import java.nio.file.Path;

/**
 * Imports every shop, craft, amenity and elevator of a map file into the database (USLP07).
 *
 * <p>Reads the file with {@link MallPlaceReader}, then saves each place with {@link MallPlaceDao}.
 * A place that cannot be saved is reported in the errors and the others are still saved.</p>
 */
public class MallPlaceImporter {

    private final MallPlaceDao dao;
    private final MallPlaceReader reader;

    /**
     * Creates the importer.
     *
     * @param dao    where the places are saved
     * @param reader reads the map file
     */
    public MallPlaceImporter(MallPlaceDao dao, MallPlaceReader reader) {
        this.dao = dao;
        this.reader = reader;
    }

    /**
     * Imports a map file into a shopping location.
     *
     * @param file       the GeoJSON file
     * @param locationId the shopping location the places belong to
     * @return the saved places, every error found and the summary of the saved places
     * @throws MapReadException if the file is missing, cannot be read or is not valid JSON
     */
    public MallPlaceImportResult importFile(Path file, int locationId) throws MapReadException {
        throw new UnsupportedOperationException("USLP07 in progress: implemented in #126");
    }
}
