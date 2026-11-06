package com.example.apptwo.importer;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.ArrayList;
import java.util.List;
import java.util.SortedSet;
import java.util.TreeSet;

/**
 * Turns the content of a GeoJSON file into the levels and shops to import.
 *
 * <p>The levels are read from every element with a "level" property (shops,
 * corridors, toilets...), so a level without shops is imported too. Only the
 * elements with a "shop" property are shops. A shop that cannot be imported
 * is skipped and one message is added to the errors.</p>
 *
 * <p>This class does not use the database: saving is done by the import (USLP06).</p>
 */
public class GeoJsonParser {

    private static final String VACANT = "vacant";

    /**
     * Reads the shops and levels of a GeoJSON FeatureCollection.
     *
     * @param root root node of the GeoJSON file
     * @return the levels and shops found, and the errors detected
     */
    public ImportResult parse(JsonNode root) {
        SortedSet<Integer> levels = new TreeSet<>();
        List<ImportedShop> shops = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        JsonNode features = root == null ? null : root.get("features");
        if (features == null || !features.isArray()) {
            errors.add("The file has no \"features\" list, it is not a GeoJSON FeatureCollection.");
            return new ImportResult(levels, shops, errors);
        }

        for (JsonNode feature : features) {
            JsonNode properties = feature.path("properties");
            addLevels(properties.path("level").asText(""), levels);
            if (!properties.has("shop")) {
                continue;
            }
            String sourceId = properties.path("@id").asText("(no id)");
            String name = properties.path("name").asText("").trim();
            String label = name.isEmpty() ? sourceId : sourceId + " (" + name + ")";
            String type = properties.path("shop").asText("").trim();

            if (VACANT.equals(type)) {
                errors.add(label + ": vacant shop, not imported.");
                continue;
            }
            if (name.isEmpty()) {
                errors.add(label + ": shop without a name.");
                continue;
            }
            if (type.isEmpty()) {
                errors.add(label + ": shop without a type.");
                continue;
            }

            Integer level = parseLevel(properties.path("level").asText(""));
            if (level == null) {
                errors.add(label + ": invalid or missing level \"" + properties.path("level").asText("") + "\".");
                continue;
            }

            List<Coordinate> polygon = parsePolygon(feature.path("geometry"));
            if (polygon == null) {
                errors.add(label + ": the area is not a valid polygon (at least 3 corners).");
                continue;
            }

            shops.add(new ImportedShop(sourceId, name, type, level, polygon));
        }
        return new ImportResult(levels, shops, errors);
    }

    /**
     * Adds the levels of a "level" property to the set. An element on several
     * levels ("0;1") adds each of them; a value that is not a whole number is ignored.
     *
     * @param text   value of the property, for example "0", "-2" or "0;1"
     * @param levels set where the levels are added
     */
    private void addLevels(String text, SortedSet<Integer> levels) {
        for (String part : text.split(";")) {
            Integer level = parseLevel(part);
            if (level != null) {
                levels.add(level);
            }
        }
    }

    /**
     * Converts the "level" property into a whole level number.
     *
     * @param text value of the property, for example "0" or "-2"
     * @return the level, or null if it is missing, has several levels ("0;1")
     *         or is not a whole number ("0.5")
     */
    private Integer parseLevel(String text) {
        try {
            return Integer.valueOf(text.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Reads the outer ring of a Polygon geometry.
     *
     * <p>GeoJSON writes each point as [longitude, latitude]. The last point
     * repeats the first one to close the ring, so it is removed.</p>
     *
     * @param geometry the "geometry" node of the element
     * @return the corners in order, or null if it is not a polygon with at least 3 corners
     */
    private List<Coordinate> parsePolygon(JsonNode geometry) {
        if (!"Polygon".equals(geometry.path("type").asText())) {
            return null;
        }
        JsonNode ring = geometry.path("coordinates").path(0);
        if (!ring.isArray()) {
            return null;
        }
        List<Coordinate> corners = new ArrayList<>();
        for (JsonNode point : ring) {
            if (point.size() < 2 || !point.get(0).isNumber() || !point.get(1).isNumber()) {
                return null;
            }
            corners.add(new Coordinate(point.get(1).asDouble(), point.get(0).asDouble()));
        }
        if (corners.size() > 1 && corners.get(0).equals(corners.get(corners.size() - 1))) {
            corners.remove(corners.size() - 1);
        }
        return corners.size() >= 3 ? corners : null;
    }
}