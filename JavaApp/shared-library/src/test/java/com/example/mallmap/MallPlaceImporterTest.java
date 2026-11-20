package com.example.mallmap;

import com.example.dao.DaoException;
import com.example.dao.MallPlaceDao;
import com.example.indoor.GeoPoint;
import com.example.indoor.MapReadException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Tests of {@link MallPlaceImporter} with the DAO and the reader mocked by Mockito,
 * so no database and no file are needed (USLP07, AC3 to AC5, NFR11).
 *
 * <p>Written first (TDD), before the importer (#126).</p>
 */
@Disabled("USLP07 in progress: enabled in #126")
class MallPlaceImporterTest {

    private static final Path FILE = Path.of("map.geojson");
    private static final GeoPoint POINT = new GeoPoint(-8.656, 41.180);

    private static final MallPlace FNAC = new MallPlace("way/1368109332", "Fnac", MallPlace.SHOP,
            "electronics", List.of(0.0), POINT);
    private static final MallPlace WIZINK = new MallPlace("way/1368178888", "Wizink", MallPlace.AMENITY,
            "bank", List.of(0.0), POINT);
    private static final MallPlace PARKING = new MallPlace("relation/18858596", "parking underground -1",
            MallPlace.AMENITY, "parking", List.of(-1.0), POINT);

    private MallPlaceDao dao;
    private MallPlaceReader reader;
    private MallPlaceImporter importer;

    /**
     * Mocks the DAO and the reader: the file has three places and one error.
     *
     * @throws MapReadException never, the reader is a mock
     */
    @BeforeEach
    void setUp() throws MapReadException {
        dao = mock(MallPlaceDao.class);
        reader = mock(MallPlaceReader.class);
        when(reader.read(FILE)).thenReturn(new MallPlaceReadResult(List.of(FNAC, WIZINK, PARKING),
                List.of("way/1368109305: vacant shop, not imported.")));
        importer = new MallPlaceImporter(dao, reader);
    }

    @Test
    @DisplayName("AC3 - every place read is saved in the shopping location")
    void savesEveryPlace() throws MapReadException {
        MallPlaceImportResult result = importer.importFile(FILE, 1);

        verify(dao).savePlace(1, FNAC);
        verify(dao).savePlace(1, WIZINK);
        verify(dao).savePlace(1, PARKING);
        assertEquals(List.of(FNAC, WIZINK, PARKING), result.saved());
    }

    @Test
    @DisplayName("AC4 - the errors of the file are kept in the result")
    void keepsTheErrorsOfTheFile() throws MapReadException {
        MallPlaceImportResult result = importer.importFile(FILE, 1);

        assertEquals(List.of("way/1368109305: vacant shop, not imported."), result.errors());
    }

    @Test
    @DisplayName("AC4 - a place that cannot be saved is an error with its name; the others are still saved")
    void placeNotSavedIsAnError() throws MapReadException {
        when(dao.savePlace(eq(1), eq(WIZINK))).thenThrow(new DaoException("ORA-20002", null));

        MallPlaceImportResult result = importer.importFile(FILE, 1);

        assertEquals(List.of(FNAC, PARKING), result.saved());
        assertEquals(2, result.errors().size());
        assertTrue(result.errors().get(1).contains("way/1368178888"), result.errors().toString());
        assertTrue(result.errors().get(1).contains("Wizink"), result.errors().toString());
        assertTrue(result.errors().get(1).contains("could not be saved"), result.errors().toString());
    }

    @Test
    @DisplayName("AC5 - the summary counts only the saved places")
    void summaryCountsTheSavedPlaces() throws MapReadException {
        when(dao.savePlace(eq(1), eq(PARKING))).thenThrow(new DaoException("ORA-20002", null));

        PlaceSummary summary = importer.importFile(FILE, 1).summary();

        assertEquals(2, summary.total());
        assertEquals(0, summary.total(-1.0));
    }

    @Test
    @DisplayName("AC4 - a file that cannot be read saves nothing")
    void unreadableFileSavesNothing() throws MapReadException {
        when(reader.read(FILE)).thenThrow(new MapReadException("File not found: map.geojson"));

        assertThrows(MapReadException.class, () -> importer.importFile(FILE, 1));
        verify(dao, never()).savePlace(anyInt(), any());
    }
}
