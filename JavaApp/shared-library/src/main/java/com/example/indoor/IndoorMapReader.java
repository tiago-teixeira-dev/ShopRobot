package com.example.indoor;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Reads the rooms and areas of a GeoJSON map file (USEI06), shared with USLP07.
 *
 * <p>A feature is eligible when its "indoor" property is "room" or "area", its geometry is
 * a Polygon or a MultiPolygon and it has a non-empty unique id. The other features
 * (corridors, walls, lines...) are left out without an error. An eligible feature that
 * cannot be read (repeated id, invalid level, invalid polygon) is left out and one message
 * is added to the errors.</p>
 *
 * <p>The levels are normalised by {@link LevelParser}. The location is the point on surface
 * of the polygon ({@link PointOnSurface}), in the file order [longitude, latitude].</p>
 *
 * <p>{@link #readJson}, {@link #idOf}, {@link #text} and {@link #polygons} are public so that the
 * reader of USLP07 ({@code MallPlaceReader}) reads the file in the same way and gives the same
 * point for the same place.</p>
 */
public class IndoorMapReader {

    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * Reads the eligible places of a GeoJSON map file.
     *
     * @param file the GeoJSON file
     * @return the eligible places, in the order of the file, and one error per eligible
     *         place that could not be read
     * @throws MapReadException if the file is missing, cannot be read or is not valid JSON
     */
    public MapReadResult read(Path file) throws MapReadException {
        return parse(readJson(file));
    }

    /**
     * Reads and parses the JSON content of the file.
     *
     * @param file the file to read
     * @return the root node
     * @throws MapReadException if the file is missing, cannot be read or is not valid JSON
     */
    public JsonNode readJson(Path file) throws MapReadException {
        if (file == null || !Files.isRegularFile(file)) {
            throw new MapReadException("File not found: " + file);
        }
        try {
            return mapper.readTree(file.toFile());
        } catch (JsonProcessingException e) {
            throw new MapReadException("Invalid JSON in " + file
                    + " (line " + e.getLocation().getLineNr() + ")", e);
        } catch (IOException e) {
            throw new MapReadException("Could not read the file: " + file, e);
        }
    }

    /**
     * Keeps the eligible features of a GeoJSON FeatureCollection.
     *
     * @param root root node of the file
     * @return the eligible places and the errors found
     */
    private MapReadResult parse(JsonNode root) {
        List<IndoorFeature> features = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        JsonNode list = root == null ? null : root.get("features");
        if (list == null || !list.isArray()) {
            errors.add("The file has no \"features\" list, it is not a GeoJSON FeatureCollection.");
            return new MapReadResult(features, errors);
        }

        Set<String> ids = new HashSet<>();
        for (JsonNode feature : list) {
            JsonNode properties = feature.path("properties");
            String indoor = text(properties, "indoor");
            String geometryType = feature.path("geometry").path("type").asText("");
            String id = idOf(feature);

            boolean eligible = ("room".equals(indoor) || "area".equals(indoor))
                    && ("Polygon".equals(geometryType) || "MultiPolygon".equals(geometryType))
                    && id != null;
            if (!eligible) {
                continue;
            }
            if (!ids.add(id)) {
                errors.add(id + ": repeated id, only the first feature with this id is kept.");
                continue;
            }

            List<Double> levels;
            try {
                levels = LevelParser.parse(text(properties, "level"));
            } catch (IllegalArgumentException e) {
                errors.add(id + ": " + e.getMessage() + ", not loaded.");
                continue;
            }

            List<List<double[][]>> polygons = polygons(feature.path("geometry"));
            if (polygons == null) {
                errors.add(id + ": the polygon is not valid (at least 3 corners), not loaded.");
                continue;
            }

            features.add(new IndoorFeature(id, indoor, text(properties, "name"), levels,
                    text(properties, "amenity"), text(properties, "shop"),
                    PointOnSurface.ofPolygons(polygons), allProperties(properties)));
        }
        return new MapReadResult(features, errors);
    }

    /**
     * The id of a feature: the "id" of the feature, or its "@id" property if it has none.
     *
     * @param feature the feature
     * @return the id, trimmed, or null if it is missing or empty
     */
    public static String idOf(JsonNode feature) {
        String id = feature.path("id").asText("").trim();
        if (id.isEmpty()) {
            id = feature.path("properties").path("@id").asText("").trim();
        }
        return id.isEmpty() ? null : id;
    }

    /**
     * Reads a text property.
     *
     * @param properties the properties of the feature
     * @param name       the name of the property
     * @return the value, trimmed, or null if it is missing or empty
     */
    public static String text(JsonNode properties, String name) {
        JsonNode value = properties.get(name);
        if (value == null || value.isNull()) {
            return null;
        }
        String text = value.asText("").trim();
        return text.isEmpty() ? null : text;
    }

    /**
     * Copies every property of the feature as text. Values that are not text
     * (lists or objects such as "@relations") are kept as their JSON text.
     *
     * @param properties the properties of the feature
     * @return the properties, in the order of the file
     */
    private static Map<String, String> allProperties(JsonNode properties) {
        Map<String, String> all = new LinkedHashMap<>();
        Iterator<Map.Entry<String, JsonNode>> fields = properties.fields();
        while (fields.hasNext()) {
            Map.Entry<String, JsonNode> field = fields.next();
            JsonNode value = field.getValue();
            all.put(field.getKey(), value.isValueNode() ? value.asText() : value.toString());
        }
        return all;
    }

    /**
     * Reads every polygon of the geometry: one for a Polygon, one or more for a MultiPolygon.
     *
     * @param geometry the "geometry" node of the feature
     * @return each polygon as its rings (first the border, then the holes),
     *         or null if there is no polygon or one ring is not valid
     */
    public static List<List<double[][]>> polygons(JsonNode geometry) {
        JsonNode coordinates = geometry.path("coordinates");
        List<JsonNode> polygonNodes = new ArrayList<>();
        if ("MultiPolygon".equals(geometry.path("type").asText())) {
            coordinates.forEach(polygonNodes::add);
        } else {
            polygonNodes.add(coordinates);
        }

        List<List<double[][]>> polygons = new ArrayList<>();
        for (JsonNode polygonNode : polygonNodes) {
            if (!polygonNode.isArray() || polygonNode.isEmpty()) {
                return null;
            }
            List<double[][]> rings = new ArrayList<>();
            for (JsonNode ringNode : polygonNode) {
                double[][] ring = ring(ringNode);
                if (ring == null) {
                    return null;
                }
                rings.add(ring);
            }
            polygons.add(rings);
        }
        return polygons.isEmpty() ? null : polygons;
    }

    /**
     * Reads one ring (the border or a hole) of a polygon.
     * GeoJSON writes each corner as [longitude, latitude]; that order is kept.
     *
     * @param ring the list of corners of the ring
     * @return the corners, each as {longitude, latitude}, or null if the ring has less
     *         than 3 different corners or a corner is not a pair of numbers
     */
    private static double[][] ring(JsonNode ring) {
        if (!ring.isArray()) {
            return null;
        }
        List<double[]> corners = new ArrayList<>();
        for (JsonNode point : ring) {
            if (point.size() < 2 || !point.get(0).isNumber() || !point.get(1).isNumber()) {
                return null;
            }
            corners.add(new double[]{point.get(0).asDouble(), point.get(1).asDouble()});
        }
        // the last corner repeats the first one to close the ring
        if (corners.size() > 1) {
            double[] first = corners.get(0);
            double[] last = corners.get(corners.size() - 1);
            if (first[0] == last[0] && first[1] == last[1]) {
                corners.remove(corners.size() - 1);
            }
        }
        return corners.size() >= 3 ? corners.toArray(new double[0][]) : null;
    }
}
