package com.example.indoor;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Acceptance tests of the map reader {@link IndoorMapReader} (USEI06, AC1 to AC3).
 *
 * <p>Written first (TDD), before the map reader (#165) and the point on surface (#166).</p>
 */
class IndoorMapReaderTest {

    private static final double DELTA = 1e-9;

    @TempDir
    Path tempDir;

    private final IndoorMapReader reader = new IndoorMapReader();

    /** The NorteShopping map file, found from the module folder or from JavaApp. */
    private static Path realMapFile() {
        for (Path candidate : new Path[]{Path.of("..", "data", "export-norteshopping.geojson"),
                Path.of("data", "export-norteshopping.geojson")}) {
            if (Files.isRegularFile(candidate)) {
                return candidate;
            }
        }
        throw new IllegalStateException("export-norteshopping.geojson not found");
    }

    /** One square polygon around NorteShopping, closed (last corner = first corner). */
    private static final String SQUARE = "[[[-8.6560,41.1800],[-8.6550,41.1800],"
            + "[-8.6550,41.1810],[-8.6560,41.1810],[-8.6560,41.1800]]]";

    /**
     * Writes one GeoJSON feature.
     *
     * @param id           top-level id, or null for none
     * @param geometryType "Polygon", "MultiPolygon" or "LineString"
     * @param coordinates  coordinates of the geometry, as JSON
     * @param properties   the properties, as JSON members without the braces
     */
    private static String feature(String id, String geometryType, String coordinates, String properties) {
        return "{\"type\":\"Feature\","
                + (id == null ? "" : "\"id\":\"" + id + "\",")
                + "\"properties\":{" + properties + "},"
                + "\"geometry\":{\"type\":\"" + geometryType + "\",\"coordinates\":" + coordinates + "}}";
    }

    /** Writes a FeatureCollection with the given features to a temporary file. */
    private Path mapFile(String... features) throws IOException {
        Path file = tempDir.resolve("map.geojson");
        Files.writeString(file, "{\"type\":\"FeatureCollection\",\"features\":["
                + String.join(",", features) + "]}");
        return file;
    }

    /** Reads a map with a single room on the given level and returns that room. */
    private IndoorFeature roomOnLevel(String level) throws Exception {
        MapReadResult result = reader.read(mapFile(
                feature("way/1", "Polygon", SQUARE, "\"indoor\":\"room\",\"level\":\"" + level + "\"")));
        assertEquals(1, result.features().size(), "errors: " + result.errors());
        return result.features().get(0);
    }

    private static IndoorFeature byId(MapReadResult result, String id) {
        return result.features().stream()
                .filter(f -> f.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new AssertionError("feature not loaded: " + id));
    }

    private static List<String> ids(MapReadResult result) {
        List<String> ids = new ArrayList<>();
        for (IndoorFeature f : result.features()) {
            ids.add(f.getId());
        }
        return ids;
    }

    /** Ray casting: true if the point is inside the closed ring of corners [lon, lat]. */
    private static boolean inside(GeoPoint p, double[][] ring) {
        boolean in = false;
        for (int i = 0, j = ring.length - 1; i < ring.length; j = i++) {
            double xi = ring[i][0], yi = ring[i][1], xj = ring[j][0], yj = ring[j][1];
            if ((yi > p.latitude()) != (yj > p.latitude())
                    && p.longitude() < (xj - xi) * (p.latitude() - yi) / (yj - yi) + xi) {
                in = !in;
            }
        }
        return in;
    }

    // ---------------------------------------------------------------- AC1

    @Test
    @DisplayName("AC1 - the NorteShopping map has 296 eligible rooms and areas")
    void loadsTheEligiblePlacesOfTheRealMap() throws Exception {
        MapReadResult result = reader.read(realMapFile());

        assertEquals(296, result.features().size());
        for (IndoorFeature f : result.features()) {
            assertTrue(f.getIndoor().equals("room") || f.getIndoor().equals("area"), f.getId());
        }
    }

    @Test
    @DisplayName("AC1 - corridors, lines and places without an id are left out")
    void leavesOutTheFeaturesThatAreNotEligible() throws Exception {
        String multiSquare = "[" + SQUARE + "]";
        MapReadResult result = reader.read(mapFile(
                feature("way/1", "Polygon", SQUARE, "\"indoor\":\"room\",\"level\":\"0\""),
                feature("way/2", "MultiPolygon", multiSquare, "\"indoor\":\"area\",\"level\":\"0\""),
                feature("way/3", "Polygon", SQUARE, "\"indoor\":\"corridor\",\"level\":\"0\""),
                feature("way/4", "Polygon", SQUARE, "\"indoor\":\"yes\",\"level\":\"0\""),
                feature("way/5", "LineString", "[[-8.656,41.18],[-8.655,41.18]]",
                        "\"indoor\":\"room\",\"level\":\"0\""),
                feature("", "Polygon", SQUARE, "\"indoor\":\"room\",\"level\":\"0\""),
                feature(null, "Polygon", SQUARE, "\"indoor\":\"room\",\"level\":\"0\""),
                feature("way/8", "Polygon", SQUARE, "\"level\":\"0\"")));

        assertEquals(List.of("way/1", "way/2"), ids(result));
    }

    @Test
    @DisplayName("AC1 - a repeated id is loaded once and reported as an error")
    void loadsARepeatedIdOnlyOnce() throws Exception {
        MapReadResult result = reader.read(mapFile(
                feature("way/1", "Polygon", SQUARE, "\"indoor\":\"room\",\"level\":\"0\",\"name\":\"First\""),
                feature("way/1", "Polygon", SQUARE, "\"indoor\":\"room\",\"level\":\"1\",\"name\":\"Second\"")));

        assertEquals(1, result.features().size());
        assertEquals("First", result.features().get(0).getName());
        assertFalse(result.errors().isEmpty());
    }

    @Test
    @DisplayName("AC1 - a missing file is reported with a clear error")
    void reportsAMissingFile() {
        assertThrows(MapReadException.class, () -> reader.read(tempDir.resolve("missing.geojson")));
    }

    // ---------------------------------------------------------------- AC2

    @Test
    @DisplayName("AC2 - a shop keeps its id, classification, name, level and every property")
    void keepsTheDataOfAShop() throws Exception {
        IndoorFeature worten = byId(reader.read(realMapFile()), "way/1368168053");

        assertEquals("room", worten.getIndoor());
        assertEquals("Worten", worten.getName());
        assertEquals(List.of(0.0), worten.getLevels());
        assertEquals(0.0, worten.getMainLevel(), DELTA);
        assertEquals("electronics", worten.getShop());
        assertNull(worten.getAmenity());
        assertTrue(worten.isEstablishment());
        assertEquals("Worten", worten.getProperties().get("brand"));
        assertEquals("Loja 112", worten.getProperties().get("addr:unit"));
        assertEquals("Mo-Su 10:00-23:00", worten.getProperties().get("opening_hours"));
        assertNotNull(worten.getLocation());
    }

    @Test
    @DisplayName("AC2 - an amenity without a name keeps a null name and a null shop")
    void keepsTheDataOfAnAmenity() throws Exception {
        IndoorFeature toilets = byId(reader.read(realMapFile()), "relation/18846583");

        assertEquals("toilets", toilets.getAmenity());
        assertNull(toilets.getShop());
        assertNull(toilets.getName());
        assertTrue(toilets.isEstablishment());
    }

    @Test
    @DisplayName("AC2 - an elevator is loaded but it is not an establishment")
    void anElevatorIsNotAnEstablishment() throws Exception {
        IndoorFeature elevator = byId(reader.read(realMapFile()), "way/1368406560");

        assertFalse(elevator.isEstablishment());
        assertEquals("elevator", elevator.getProperties().get("highway"));
    }

    @Test
    @DisplayName("AC2 - the location keeps the order [longitude, latitude]")
    void keepsTheCoordinateOrder() throws Exception {
        GeoPoint location = roomOnLevel("0").getLocation();

        assertTrue(location.longitude() > -8.6560 && location.longitude() < -8.6550, "longitude " + location);
        assertTrue(location.latitude() > 41.1800 && location.latitude() < 41.1810, "latitude " + location);
    }

    @Test
    @DisplayName("AC2 - the location is inside the area, even for a U-shaped room")
    void theLocationIsInsideAUShapedRoom() throws Exception {
        // A "U": its centroid falls in the empty middle, outside the room.
        double[][] u = {{0, 0}, {3, 0}, {3, 3}, {2, 3}, {2, 1}, {1, 1}, {1, 3}, {0, 3}, {0, 0}};
        StringBuilder ring = new StringBuilder("[[");
        for (int i = 0; i < u.length; i++) {
            ring.append(i == 0 ? "" : ",").append("[").append(u[i][0]).append(",").append(u[i][1]).append("]");
        }
        ring.append("]]");
        MapReadResult result = reader.read(mapFile(
                feature("way/1", "Polygon", ring.toString(), "\"indoor\":\"room\",\"level\":\"0\"")));

        GeoPoint location = result.features().get(0).getLocation();
        assertTrue(inside(location, u), "outside the room: " + location);
    }

    @Test
    @DisplayName("AC2 - every place of the real map has its location inside its own polygon")
    void everyRealLocationIsInsideItsPolygon() throws Exception {
        // the polygons are read here directly from the file, to check the reader's result
        Map<String, double[][]> borders = new HashMap<>();
        for (JsonNode feature : new ObjectMapper().readTree(realMapFile().toFile()).get("features")) {
            if (!"Polygon".equals(feature.path("geometry").path("type").asText())) {
                continue; // the eligible places of this map are all Polygons
            }
            JsonNode ring = feature.path("geometry").path("coordinates").path(0);
            double[][] corners = new double[ring.size()][];
            for (int i = 0; i < ring.size(); i++) {
                corners[i] = new double[]{ring.get(i).get(0).asDouble(), ring.get(i).get(1).asDouble()};
            }
            borders.put(feature.path("id").asText(), corners);
        }

        List<IndoorFeature> features = reader.read(realMapFile()).features();

        assertEquals(296, features.size());
        for (IndoorFeature f : features) {
            assertTrue(inside(f.getLocation(), borders.get(f.getId())),
                    f.getId() + " has its location outside its polygon: " + f.getLocation());
        }
    }

    // ---------------------------------------------------------------- AC3

    @Test
    @DisplayName("AC3 - a single level")
    void readsASingleLevel() throws Exception {
        IndoorFeature room = roomOnLevel("1");

        assertEquals(List.of(1.0), room.getLevels());
        assertEquals(1.0, room.getMainLevel(), DELTA);
        assertEquals(5.0, room.getAltitude(), DELTA);
    }

    @Test
    @DisplayName("AC3 - a list of levels \"0;1\", the lowest is the main level")
    void readsAListOfLevels() throws Exception {
        IndoorFeature room = roomOnLevel("0;1");

        assertEquals(List.of(0.0, 1.0), room.getLevels());
        assertEquals(0.0, room.getMainLevel(), DELTA);
        assertEquals(0.0, room.getAltitude(), DELTA);
    }

    @Test
    @DisplayName("AC3 - a list out of order and with spaces is sorted")
    void sortsAListOfLevels() throws Exception {
        IndoorFeature room = roomOnLevel(" 1 ; 0 ");

        assertEquals(List.of(0.0, 1.0), room.getLevels());
        assertEquals(0.0, room.getMainLevel(), DELTA);
    }

    @Test
    @DisplayName("AC3 - a range \"0-2\" is expanded")
    void expandsARange() throws Exception {
        IndoorFeature room = roomOnLevel("0-2");

        assertEquals(List.of(0.0, 1.0, 2.0), room.getLevels());
        assertEquals(10.0, IndoorFeature.altitudeAt(room.getLevels().get(2)), DELTA);
    }

    @Test
    @DisplayName("AC3 - a range with negative levels \"-1-1\" is expanded")
    void expandsANegativeRange() throws Exception {
        IndoorFeature room = roomOnLevel("-1-1");

        assertEquals(List.of(-1.0, 0.0, 1.0), room.getLevels());
        assertEquals(-5.0, room.getAltitude(), DELTA);
    }

    @Test
    @DisplayName("AC3 - a level below 0 has a negative altitude")
    void negativeLevelHasNegativeAltitude() throws Exception {
        assertEquals(-10.0, roomOnLevel("-2").getAltitude(), DELTA);
    }

    @Test
    @DisplayName("AC3 - a half level \"0.5\" is valid, at 2.5 metres")
    void readsAHalfLevel() throws Exception {
        IndoorFeature room = roomOnLevel("0.5");

        assertEquals(List.of(0.5), room.getLevels());
        assertEquals(2.5, room.getAltitude(), DELTA);
    }

    @Test
    @DisplayName("AC3 - an elevator of the real map serves 7 levels, the main one is -2")
    void readsTheLevelsOfARealElevator() throws Exception {
        IndoorFeature elevator = byId(reader.read(realMapFile()), "way/1368406560");

        assertEquals(List.of(-2.0, -1.0, 0.0, 0.5, 1.0, 1.5, 2.0), elevator.getLevels());
        assertEquals(-2.0, elevator.getMainLevel(), DELTA);
        assertEquals(-10.0, elevator.getAltitude(), DELTA);
    }

    @Test
    @DisplayName("AC3 - a place with a missing or invalid level is left out with an error")
    void leavesOutAnInvalidLevel() throws Exception {
        MapReadResult result = reader.read(mapFile(
                feature("way/1", "Polygon", SQUARE, "\"indoor\":\"room\",\"level\":\"abc\""),
                feature("way/2", "Polygon", SQUARE, "\"indoor\":\"room\"")));

        assertTrue(result.features().isEmpty());
        assertEquals(2, result.errors().size());
    }
}
