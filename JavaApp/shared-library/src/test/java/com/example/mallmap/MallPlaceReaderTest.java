package com.example.mallmap;

import com.example.indoor.GeoPoint;
import com.example.indoor.IndoorFeature;
import com.example.indoor.IndoorMapReader;
import com.example.indoor.MapReadException;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Acceptance tests of the reader of shops, crafts, amenities and elevators {@link MallPlaceReader}
 * (USLP07, AC1 to AC4).
 *
 * <p>Written first (TDD), before the reader (#123). Most tests use small files written in a
 * temporary folder; the last ones read the real NorteShopping map.</p>
 */
@Disabled("USLP07 in progress: enabled in #123")
class MallPlaceReaderTest {

    private static final double DELTA = 1e-9;

    /** A 2 x 2 square, used as the area of the small test places. */
    private static final String SQUARE =
            "{\"type\":\"Polygon\",\"coordinates\":[[[0,0],[2,0],[2,2],[0,2],[0,0]]]}";

    @TempDir
    Path tempDir;

    private final MallPlaceReader reader = new MallPlaceReader();

    /** The NorteShopping map file, found from the module folder or from JavaApp. */
    private static Path realMapFile() {
        Path fromModule = Path.of("..", "data", "export-norteshopping.geojson");
        return Files.isRegularFile(fromModule) ? fromModule : Path.of("data", "export-norteshopping.geojson");
    }

    /** One feature with the given id, properties (JSON text) and geometry (JSON text). */
    private static String feature(String id, String properties, String geometry) {
        return "{\"type\":\"Feature\",\"id\":\"" + id + "\",\"properties\":{" + properties
                + "},\"geometry\":" + geometry + "}";
    }

    /** Writes a FeatureCollection with the given features and returns its path. */
    private Path mapFile(String... features) throws IOException {
        Path file = tempDir.resolve("map.geojson");
        Files.writeString(file, "{\"type\":\"FeatureCollection\",\"features\":["
                + String.join(",", features) + "]}");
        return file;
    }

    /** Reads the file and returns its places by id. */
    private Map<String, MallPlace> byId(MallPlaceReadResult result) {
        return result.places().stream().collect(Collectors.toMap(MallPlace::sourceId, Function.identity()));
    }

    /** The only error that names the given id. */
    private static String errorOf(MallPlaceReadResult result, String id) {
        List<String> errors = result.errors().stream().filter(e -> e.contains(id)).toList();
        assertEquals(1, errors.size(), "errors of " + id + ": " + result.errors());
        return errors.get(0);
    }

    // ---------------------------------------------------------------- AC1

    @Test
    @DisplayName("AC1 - places on levels -1, 0.5, 1.25 and 1.5 are all imported")
    void everyLevelIsValid() throws Exception {
        MallPlaceReadResult result = reader.read(mapFile(
                feature("way/1", "\"shop\":\"clothes\",\"name\":\"A\",\"level\":\"-1\"", SQUARE),
                feature("way/2", "\"shop\":\"clothes\",\"name\":\"B\",\"level\":\"0.5\"", SQUARE),
                feature("way/3", "\"amenity\":\"restaurant\",\"name\":\"C\",\"level\":\"1.25\"", SQUARE),
                feature("way/4", "\"amenity\":\"cafe\",\"name\":\"D\",\"level\":\"1.5\"", SQUARE)));

        assertTrue(result.errors().isEmpty(), result.errors().toString());
        Map<String, MallPlace> places = byId(result);
        assertEquals(List.of(-1.0), places.get("way/1").levels());
        assertEquals(List.of(0.5), places.get("way/2").levels());
        assertEquals(List.of(1.25), places.get("way/3").levels());
        assertEquals(List.of(1.5), places.get("way/4").levels());
    }

    @Test
    @DisplayName("AC1 - an elevator keeps all its levels, in order, and its main level is the lowest")
    void elevatorKeepsEveryLevel() throws Exception {
        MallPlace elevator = reader.read(mapFile(feature("way/1368406560",
                "\"highway\":\"elevator\",\"indoor\":\"area\",\"level\":\"-2;-1;0;0.5;1;1.5;2\"", SQUARE)))
                .places().get(0);

        assertEquals(List.of(-2.0, -1.0, 0.0, 0.5, 1.0, 1.5, 2.0), elevator.levels());
        assertEquals(-2.0, elevator.mainLevel(), DELTA);
    }

    // ---------------------------------------------------------------- AC2

    @Test
    @DisplayName("AC2 - a shop is read with its name, type shop, category and level (\"FNAC\", shop, electronics, 0)")
    void readsAShop() throws Exception {
        MallPlace fnac = reader.read(mapFile(feature("way/1368109332",
                "\"shop\":\"electronics\",\"name\":\"FNAC\",\"indoor\":\"room\",\"level\":\"0\"", SQUARE)))
                .places().get(0);

        assertEquals("way/1368109332", fnac.sourceId());
        assertEquals("FNAC", fnac.name());
        assertEquals(MallPlace.SHOP, fnac.type());
        assertEquals("electronics", fnac.category());
        assertEquals(List.of(0.0), fnac.levels());
    }

    @Test
    @DisplayName("AC2 - an amenity is read with type amenity (\"Wizink\", amenity, bank, 0)")
    void readsAnAmenity() throws Exception {
        MallPlace wizink = reader.read(mapFile(feature("way/1368178888",
                "\"amenity\":\"bank\",\"name\":\"Wizink\",\"indoor\":\"room\",\"level\":\"0\"", SQUARE)))
                .places().get(0);

        assertEquals("Wizink", wizink.name());
        assertEquals(MallPlace.AMENITY, wizink.type());
        assertEquals("bank", wizink.category());
        assertEquals(0.0, wizink.mainLevel(), DELTA);
    }

    @Test
    @DisplayName("AC2 - an amenity without a name gets one from its category and level (\"parking underground -1\")")
    void amenityWithoutNameGetsOne() throws Exception {
        MallPlaceReadResult result = reader.read(mapFile(
                feature("relation/18858596",
                        "\"amenity\":\"parking\",\"parking\":\"underground\",\"indoor\":\"room\",\"level\":\"-1\"", SQUARE),
                feature("way/1368472365", "\"amenity\":\"toilets\",\"indoor\":\"room\",\"level\":\"0.5\"", SQUARE)));

        assertTrue(result.errors().isEmpty(), result.errors().toString());
        Map<String, MallPlace> places = byId(result);
        MallPlace parking = places.get("relation/18858596");
        assertEquals("parking underground -1", parking.name());
        assertEquals(MallPlace.AMENITY, parking.type());
        assertEquals("parking", parking.category());
        assertEquals("toilets 0.5", places.get("way/1368472365").name());
    }

    @Test
    @DisplayName("AC2 - a place with shop and amenity is a shop (forum 05/11, Starbucks)")
    void shopAndAmenityIsAShop() throws Exception {
        MallPlace starbucks = reader.read(mapFile(feature("way/1368423127",
                "\"shop\":\"coffee\",\"amenity\":\"cafe\",\"name\":\"Starbucks\",\"level\":\"1\"", SQUARE)))
                .places().get(0);

        assertEquals(MallPlace.SHOP, starbucks.type());
        assertEquals("coffee", starbucks.category());
    }

    @Test
    @DisplayName("AC2 - a craft is imported with type craft, not shop (forum 13/11)")
    void readsACraft() throws Exception {
        MallPlace clinic = reader.read(mapFile(feature("way/1368109329",
                "\"craft\":\"electronics_repair\",\"name\":\"PC. Clinic\",\"level\":\"0\"", SQUARE)))
                .places().get(0);

        assertEquals("PC. Clinic", clinic.name());
        assertEquals(MallPlace.CRAFT, clinic.type());
        assertEquals("electronics_repair", clinic.category());
    }

    @Test
    @DisplayName("AC2 - an elevator is read with type and category elevator and a name with its main level")
    void readsAnElevator() throws Exception {
        MallPlace elevator = reader.read(mapFile(feature("way/1368207251",
                "\"highway\":\"elevator\",\"indoor\":\"area\",\"level\":\"-2;-1;0;1\"", SQUARE)))
                .places().get(0);

        assertEquals(MallPlace.ELEVATOR, elevator.type());
        assertEquals("elevator", elevator.category());
        assertEquals("elevator -2", elevator.name());
    }

    @Test
    @DisplayName("AC2 - the indoor value does not matter: \"indoor = yes\" is read too (food court)")
    void indoorYesIsRead() throws Exception {
        MallPlaceReadResult result = reader.read(mapFile(feature("relation/18850582",
                "\"amenity\":\"food_court\",\"name\":\"Praça da Alimentação\",\"indoor\":\"yes\",\"level\":\"1\"",
                SQUARE)));

        assertEquals(1, result.places().size(), result.errors().toString());
        assertEquals("Praça da Alimentação", result.places().get(0).name());
    }

    @Test
    @DisplayName("AC2 - corridors, walls and lines are not places: left out without an error")
    void otherFeaturesAreLeftOut() throws Exception {
        MallPlaceReadResult result = reader.read(mapFile(
                feature("way/10", "\"indoor\":\"corridor\",\"level\":\"0\"", SQUARE),
                feature("way/11", "\"indoor\":\"wall\",\"level\":\"0\"",
                        "{\"type\":\"LineString\",\"coordinates\":[[0,0],[1,1]]}"),
                feature("way/12", "\"shop\":\"clothes\",\"name\":\"Zara\",\"level\":\"0\"",
                        "{\"type\":\"LineString\",\"coordinates\":[[0,0],[1,1]]}"),
                feature("way/13", "\"shop\":\"clothes\",\"name\":\"Mango\",\"level\":\"0\"", SQUARE)));

        assertEquals(List.of("way/13"), result.places().stream().map(MallPlace::sourceId).toList());
        assertTrue(result.errors().isEmpty(), result.errors().toString());
    }

    // ---------------------------------------------------------------- AC3

    @Test
    @DisplayName("AC3 - the location of each place lies inside its area")
    void locationIsInsideTheArea() throws Exception {
        MallPlace place = reader.read(mapFile(feature("way/1",
                "\"shop\":\"clothes\",\"name\":\"A\",\"level\":\"0\"", SQUARE))).places().get(0);

        GeoPoint point = place.location();
        assertTrue(point.longitude() > 0 && point.longitude() < 2, point.toString());
        assertTrue(point.latitude() > 0 && point.latitude() < 2, point.toString());
    }

    // ---------------------------------------------------------------- AC4

    @Test
    @DisplayName("AC4 - a vacant shop is an error that names it (forum, errors of the import)")
    void vacantShopIsAnError() throws Exception {
        MallPlaceReadResult result = reader.read(mapFile(feature("way/1368109305",
                "\"shop\":\"vacant\",\"indoor\":\"room\",\"level\":\"0\"", SQUARE)));

        assertTrue(result.places().isEmpty());
        assertTrue(errorOf(result, "way/1368109305").contains("vacant"), result.errors().toString());
    }

    @Test
    @DisplayName("AC4 - a shop or craft without a name is an error (forum, errors of the import)")
    void shopWithoutNameIsAnError() throws Exception {
        MallPlaceReadResult result = reader.read(mapFile(
                feature("way/1", "\"shop\":\"clothes\",\"level\":\"0\"", SQUARE),
                feature("way/2", "\"craft\":\"dressmaker\",\"name\":\"  \",\"level\":\"0\"", SQUARE)));

        assertTrue(result.places().isEmpty());
        assertTrue(errorOf(result, "way/1").contains("no name"), result.errors().toString());
        assertTrue(errorOf(result, "way/2").contains("no name"), result.errors().toString());
    }

    @Test
    @DisplayName("AC4 - a place without a level is an error with its name (forum 13/11, charging stations)")
    void placeWithoutLevelIsAnError() throws Exception {
        MallPlaceReadResult result = reader.read(mapFile(feature("way/1417769746",
                "\"amenity\":\"charging_station\",\"name\":\"MTS-00097/98\",\"indoor\":\"yes\"", SQUARE)));

        assertTrue(result.places().isEmpty());
        String error = errorOf(result, "way/1417769746");
        assertTrue(error.contains("MTS-00097/98"), error);
        assertTrue(error.contains("missing level"), error);
    }

    @Test
    @DisplayName("AC4 - an invalid level, an invalid polygon and a repeated id are errors; the other places are read")
    void invalidDataIsAnError() throws Exception {
        MallPlaceReadResult result = reader.read(mapFile(
                feature("way/1", "\"shop\":\"clothes\",\"name\":\"A\",\"level\":\"ground\"", SQUARE),
                feature("way/2", "\"shop\":\"clothes\",\"name\":\"B\",\"level\":\"0\"",
                        "{\"type\":\"Polygon\",\"coordinates\":[[[0,0],[1,1],[0,0]]]}"),
                feature("way/3", "\"shop\":\"clothes\",\"name\":\"C\",\"level\":\"0\"", SQUARE),
                feature("way/3", "\"shop\":\"books\",\"name\":\"D\",\"level\":\"1\"", SQUARE)));

        assertEquals(List.of("way/3"), result.places().stream().map(MallPlace::sourceId).toList());
        assertEquals("C", result.places().get(0).name());
        assertTrue(errorOf(result, "way/1").contains("invalid level"), result.errors().toString());
        assertTrue(errorOf(result, "way/2").contains("polygon"), result.errors().toString());
        assertTrue(errorOf(result, "way/3").contains("repeated id"), result.errors().toString());
    }

    @Test
    @DisplayName("AC4 - a missing file or a file that is not JSON gives a clear error")
    void missingOrInvalidFile() throws IOException {
        Path notJson = tempDir.resolve("bad.geojson");
        Files.writeString(notJson, "this is not json");

        assertThrows(MapReadException.class, () -> reader.read(tempDir.resolve("missing.geojson")));
        assertThrows(MapReadException.class, () -> reader.read(notJson));
    }

    // ---------------------------------------------------------------- real map

    @Test
    @DisplayName("AC1/AC2/AC4 - the real map: 283 places (192 shops, 3 crafts, 82 amenities, 6 elevators), 7 errors")
    void readsTheRealMap() throws Exception {
        MallPlaceReadResult result = reader.read(realMapFile());

        assertEquals(283, result.places().size());
        Map<String, Long> byType = result.places().stream()
                .collect(Collectors.groupingBy(MallPlace::type, Collectors.counting()));
        assertEquals(Map.of("shop", 192L, "craft", 3L, "amenity", 82L, "elevator", 6L), byType);

        // 5 vacant shops and the 2 charging stations without a level
        assertEquals(7, result.errors().size(), result.errors().toString());
        for (String id : List.of("way/1368109305", "way/1368109306", "way/1368109327",
                "way/1368207255", "way/1368207256", "way/1417769746", "way/1419353486")) {
            errorOf(result, id);
        }
    }

    @Test
    @DisplayName("AC2 - the real map: FNAC, Wizink and the parking of level -1 are read with their data")
    void realMapPlacesHaveTheirData() throws Exception {
        Map<String, MallPlace> places = byId(reader.read(realMapFile()));

        MallPlace fnac = places.get("way/1368109332");
        assertEquals(List.of("Fnac", "shop", "electronics"), List.of(fnac.name(), fnac.type(), fnac.category()));
        assertEquals(0.0, fnac.mainLevel(), DELTA);

        MallPlace wizink = places.get("way/1368178888");
        assertEquals(List.of("Wizink", "amenity", "bank"), List.of(wizink.name(), wizink.type(), wizink.category()));

        MallPlace parking = places.get("relation/18858596");
        assertEquals("parking underground -1", parking.name());
        assertEquals(-1.0, parking.mainLevel(), DELTA);
    }

    @Test
    @DisplayName("AC3 - the location is the same point that the map reader of USEI06 gives (Worten)")
    void sameLocationAsUsei06() throws Exception {
        Optional<IndoorFeature> usei06 = new IndoorMapReader().read(realMapFile()).features().stream()
                .filter(f -> f.getId().equals("way/1368168053")).findFirst();
        MallPlace worten = byId(reader.read(realMapFile())).get("way/1368168053");

        assertTrue(usei06.isPresent());
        assertEquals(usei06.get().getLocation(), worten.location());
    }
}
