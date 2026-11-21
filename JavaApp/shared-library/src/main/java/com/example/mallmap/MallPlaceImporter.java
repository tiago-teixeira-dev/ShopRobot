package com.example.mallmap;

import com.example.dao.DaoException;
import com.example.dao.MallPlaceDao;
import com.example.indoor.MapReadException;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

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
        MallPlaceReadResult read = reader.read(file);
        List<MallPlace> saved = new ArrayList<>();
        List<String> errors = new ArrayList<>(read.errors());

        for (MallPlace place : read.places()) {
            try {
                dao.savePlace(locationId, place);
                saved.add(place);
            } catch (DaoException e) {
                errors.add(place.sourceId() + " (" + place.name() + "): could not be saved in the database.");
            }
        }
        return new MallPlaceImportResult(saved, errors, PlaceSummary.of(saved));
    }
}
