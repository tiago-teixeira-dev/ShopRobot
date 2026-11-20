package com.example.apptwo.ui;

import com.example.dao.DaoException;
import com.example.dao.MallPlaceDao;
import com.example.mallmap.MallPlace;
import com.example.mallmap.MallPlaceImporter;
import com.example.mallmap.MallPlaceReader;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests of the back-office option that imports the shops, crafts, amenities and elevators
 * of the map ({@link MallPlacesImportUI}, USLP07, AC4 and AC5).
 *
 * <p>Written first (TDD), before the option (#126). app-two has no Mockito, so the DAO is a
 * small fake that keeps the places it "saves": no database is needed.</p>
 */
@Disabled("USLP07 in progress: enabled in #126")
class MallPlacesImportUITest {

    /** The NorteShopping map, seen from the app-two module folder. */
    private static final String REAL_MAP = "../data/export-norteshopping.geojson";

    /** Fake DAO: keeps every saved place; the place with the id {@code failingId} cannot be saved. */
    private static final class FakeDao implements MallPlaceDao {
        private final List<MallPlace> saved = new ArrayList<>();
        private final String failingId;

        private FakeDao(String failingId) {
            this.failingId = failingId;
        }

        @Override
        public int savePlace(int locationId, MallPlace place) {
            if (place.sourceId().equals(failingId)) {
                throw new DaoException("ORA-20002: missing value", null);
            }
            saved.add(place);
            return saved.size();
        }
    }

    /** Runs the option with the given typed lines and DAO and returns what was printed. */
    private static String run(String typed, MallPlaceDao dao) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        new MallPlacesImportUI(new Scanner(new ByteArrayInputStream(typed.getBytes(StandardCharsets.UTF_8))),
                new PrintStream(buffer, true, StandardCharsets.UTF_8),
                new MallPlaceImporter(dao, new MallPlaceReader()), 1).run();
        return buffer.toString(StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("AC3 - the real map: the 283 places are saved")
    void savesThePlacesOfTheRealMap() {
        FakeDao dao = new FakeDao(null);

        String output = run(REAL_MAP + "\n", dao);

        assertEquals(283, dao.saved.size());
        assertTrue(output.contains("Imported 283 place(s) on 10 level(s)."), output);
    }

    @Test
    @DisplayName("AC4 - each error is shown with the place and the reason")
    void showsTheErrors() {
        String output = run(REAL_MAP + "\n", new FakeDao(null));

        assertTrue(output.contains("7 problem(s) found:"), output);
        assertTrue(output.contains("  ! way/1368109305"), output);
        assertTrue(output.contains("vacant"), output);
        assertTrue(output.contains("  ! way/1417769746 (MTS-00097/98)"), output);
        assertTrue(output.contains("missing level"), output);
    }

    @Test
    @DisplayName("AC4 - a place that cannot be saved is shown as an error and the others are imported")
    void showsThePlacesNotSaved() {
        String output = run(REAL_MAP + "\n", new FakeDao("way/1368178888"));

        assertTrue(output.contains("8 problem(s) found:"), output);
        assertTrue(output.contains("  ! way/1368178888 (Wizink): could not be saved in the database."), output);
        assertTrue(output.contains("Imported 282 place(s) on 10 level(s)."), output);
    }

    @Test
    @DisplayName("AC5 - the summary shows each level with its totals per type and per category")
    void showsTheSummaryByLevel() {
        String output = run(REAL_MAP + "\n", new FakeDao(null));

        assertTrue(output.contains("Level -1: 2 place(s)"), output);
        assertTrue(output.contains("  Types:      amenity 2"), output);
        assertTrue(output.contains("  Categories: parcel_locker 1, parking 1"), output);
        assertTrue(output.contains("Level 0: 134 place(s)"), output);
        assertTrue(output.contains("  Types:      amenity 13, craft 3, shop 118"), output);
        assertTrue(output.contains("Level 0.5: 19 place(s)"), output);
        assertTrue(output.contains("Level 1.25: 1 place(s)"), output);
        assertTrue(output.contains("Level 2: 1 place(s)"), output);
    }

    @Test
    @DisplayName("AC5 - the levels are shown in ascending order")
    void levelsInAscendingOrder() {
        String output = run(REAL_MAP + "\n", new FakeDao(null));

        int previous = -1;
        for (String level : List.of("-4", "-3", "-2", "-1", "0", "0.5", "1", "1.25", "1.5", "2")) {
            int position = output.indexOf("Level " + level + ":");
            assertTrue(position > previous, "level " + level + " out of order:\n" + output);
            previous = position;
        }
    }

    @Test
    @DisplayName("AC4 - a file that does not exist gives an error and saves nothing")
    void missingFile() {
        FakeDao dao = new FakeDao(null);

        String output = run("nope.geojson\n", dao);

        assertTrue(output.contains("Error: "), output);
        assertTrue(output.contains("nope.geojson"), output);
        assertTrue(dao.saved.isEmpty());
    }

    @Test
    @DisplayName("Enter without a path uses the default map file")
    void enterUsesTheDefaultFile() {
        String output = run("\n", new FakeDao(null));

        assertTrue(output.contains("Map file [data/export-norteshopping.geojson]: "), output);
    }
}
