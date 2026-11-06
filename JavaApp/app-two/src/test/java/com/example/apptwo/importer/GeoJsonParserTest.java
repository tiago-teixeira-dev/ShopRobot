package com.example.apptwo.importer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link GeoJsonParser} (USLP06 - AC1 and AC4).
 */
class GeoJsonParserTest {

    private final GeoJsonParser parser = new GeoJsonParser();

    /** A square polygon in GeoJSON format: [longitude, latitude], closed. */
    private static final String SQUARE =
            "{\"type\":\"Polygon\",\"coordinates\":[[[-8.1,41.1],[-8.2,41.1],[-8.2,41.2],[-8.1,41.2],[-8.1,41.1]]]}";

    /** Builds a FeatureCollection with the given features. */
    private JsonNode collection(String... features) throws Exception {
        return new ObjectMapper().readTree(
                "{\"type\":\"FeatureCollection\",\"features\":[" + String.join(",", features) + "]}");
    }

    /** Builds one feature with the given properties and geometry. */
    private String feature(String properties, String geometry) {
        return "{\"type\":\"Feature\",\"properties\":{" + properties + "},\"geometry\":" + geometry + "}";
    }

    @Test
    void readsShopsAndLevels() throws Exception {
        ImportResult result = parser.parse(collection(
                feature("\"@id\":\"way/1\",\"shop\":\"clothes\",\"name\":\"Zara\",\"level\":\"0\"", SQUARE),
                feature("\"@id\":\"way/2\",\"shop\":\"books\",\"name\":\"Bertrand\",\"level\":\"1\"", SQUARE)));

        assertEquals(Set.of(0, 1), result.levels());
        assertEquals(2, result.shops().size());
        assertTrue(result.errors().isEmpty());

        ImportedShop zara = result.shops().get(0);
        assertEquals("Zara", zara.name());
        assertEquals("clothes", zara.type());
        assertEquals(0, zara.levelNumber());
    }

    @Test
    void swapsCoordinatesAndRemovesClosingPoint() throws Exception {
        ImportResult result = parser.parse(collection(
                feature("\"shop\":\"clothes\",\"name\":\"Zara\",\"level\":\"0\"", SQUARE)));

        List<Coordinate> polygon = result.shops().get(0).polygon();
        assertEquals(4, polygon.size());
        assertEquals(new Coordinate(41.1, -8.1), polygon.get(0));
    }

    @Test
    void ignoresElementsThatAreNotShops() throws Exception {
        ImportResult result = parser.parse(collection(
                feature("\"indoor\":\"corridor\",\"level\":\"0\"", SQUARE),
                feature("\"amenity\":\"toilets\",\"level\":\"0\"", SQUARE)));

        assertTrue(result.shops().isEmpty());
        assertTrue(result.errors().isEmpty());
    }

    @Test
    void reportsVacantShop() throws Exception {
        ImportResult result = parser.parse(collection(
                feature("\"@id\":\"way/9\",\"shop\":\"vacant\",\"level\":\"0\"", SQUARE)));

        assertTrue(result.shops().isEmpty());
        assertTrue(result.errors().get(0).contains("vacant"));
    }

    @Test
    void reportsShopWithoutName() throws Exception {
        ImportResult result = parser.parse(collection(
                feature("\"shop\":\"clothes\",\"level\":\"0\"", SQUARE)));

        assertTrue(result.errors().get(0).contains("without a name"));
    }

    @Test
    void reportsInvalidLevels() throws Exception {
        ImportResult result = parser.parse(collection(
                feature("\"shop\":\"clothes\",\"name\":\"A\"", SQUARE),
                feature("\"shop\":\"clothes\",\"name\":\"B\",\"level\":\"0;1\"", SQUARE),
                feature("\"shop\":\"clothes\",\"name\":\"C\",\"level\":\"0.5\"", SQUARE)));

        assertTrue(result.shops().isEmpty());
        assertEquals(3, result.errors().size());
        assertTrue(result.errors().get(0).contains("level"));
    }

    @Test
    void reportsInvalidPolygon() throws Exception {
        String line = "{\"type\":\"LineString\",\"coordinates\":[[-8.1,41.1],[-8.2,41.1]]}";
        String twoCorners = "{\"type\":\"Polygon\",\"coordinates\":[[[-8.1,41.1],[-8.2,41.1],[-8.1,41.1]]]}";

        ImportResult result = parser.parse(collection(
                feature("\"shop\":\"clothes\",\"name\":\"A\",\"level\":\"0\"", line),
                feature("\"shop\":\"clothes\",\"name\":\"B\",\"level\":\"0\"", twoCorners)));

        assertTrue(result.shops().isEmpty());
        assertEquals(2, result.errors().size());
        assertTrue(result.errors().get(0).contains("polygon"));
    }

    @Test
    void reportsFileThatIsNotAFeatureCollection() throws Exception {
        ImportResult result = parser.parse(new ObjectMapper().readTree("{\"type\":\"Something\"}"));

        assertTrue(result.shops().isEmpty());
        assertTrue(result.errors().get(0).contains("features"));
    }

    @Test
    void keepsValidShopsWhenOthersHaveErrors() throws Exception {
        ImportResult result = parser.parse(collection(
                feature("\"shop\":\"clothes\",\"name\":\"Zara\",\"level\":\"0\"", SQUARE),
                feature("\"shop\":\"clothes\",\"level\":\"0\"", SQUARE)));

        assertEquals(1, result.shops().size());
        assertEquals(1, result.errors().size());
    }
    /** A level with only corridors, toilets or vacant shops is still a level of the shopping. */
    @Test
    void readsLevelsWithoutShops() throws Exception {
        ImportResult result = parser.parse(collection(
                feature("\"shop\":\"clothes\",\"name\":\"Zara\",\"level\":\"0\"", SQUARE),
                feature("\"indoor\":\"corridor\",\"level\":\"-1\"", SQUARE),
                feature("\"@id\":\"way/9\",\"shop\":\"vacant\",\"level\":\"2\"", SQUARE)));

        assertEquals(Set.of(-1, 0, 2), result.levels());
        assertEquals(1, result.shops().size());
    }
    /** An element on several levels ("0;1") adds each level, even if it is not imported as a shop. */
    @Test
    void readsEveryLevelOfAMultiLevelElement() throws Exception {
        ImportResult result = parser.parse(collection(
                feature("\"highway\":\"elevator\",\"level\":\"0;1\"", SQUARE)));

        assertEquals(Set.of(0, 1), result.levels());
        assertTrue(result.shops().isEmpty());
    }
}