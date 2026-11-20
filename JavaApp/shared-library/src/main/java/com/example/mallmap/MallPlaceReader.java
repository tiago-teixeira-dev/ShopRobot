package com.example.mallmap;

import com.example.indoor.IndoorMapReader;
import com.example.indoor.LevelParser;
import com.example.indoor.MapReadException;
import com.example.indoor.PointOnSurface;
import com.fasterxml.jackson.databind.JsonNode;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Reads every shop, craft, amenity and elevator of a GeoJSON map file (USLP07).
 *
 * <p>It uses the same parts as the map reader of USEI06 ({@code LevelParser} for the levels and
 * {@code PointOnSurface} for the location), so both stories give the same point for the same place.
 * Unlike USEI06, the "indoor" value does not matter: a place is read when its geometry is a
 * Polygon or MultiPolygon and it has a "shop", "craft" or "amenity" property or
 * "highway" = "elevator".</p>
 *
 * <p>Rules (statement and forum):</p>
 * <ul>
 *   <li>the type is shop if the place has "shop", even when it also has "amenity" (forum 05/11),
 *       then craft, then amenity, then elevator;</li>
 *   <li>every level is valid, also "0.5", "1.25" or "1.5" (AC1);</li>
 *   <li>a vacant shop, a shop or craft without a name, a place without a level or with an invalid
 *       level or polygon, and a repeated id are errors: the place is left out and the error names
 *       it and gives the reason (AC4, forum 13/11);</li>
 *   <li>an amenity or elevator without a name gets one made of its category, the value of the
 *       property with the name of the category (if any) and its main level, for example
 *       "parking underground -1", "toilets 0" or "elevator -2" (AC2).</li>
 * </ul>
 */
public class MallPlaceReader {

    /** Reads the JSON of the file and the parts of each feature, as in USEI06. */
    private final IndoorMapReader mapReader = new IndoorMapReader();

    /**
     * Reads the places of a GeoJSON map file.
     *
     * @param file the GeoJSON file
     * @return the places that can be imported and one error per place that cannot
     * @throws MapReadException if the file is missing, cannot be read or is not valid JSON
     */
    public MallPlaceReadResult read(Path file) throws MapReadException {
        JsonNode root = mapReader.readJson(file);
        List<MallPlace> places = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        JsonNode list = root == null ? null : root.get("features");
        if (list == null || !list.isArray()) {
            errors.add("The file has no \"features\" list, it is not a GeoJSON FeatureCollection.");
            return new MallPlaceReadResult(places, errors);
        }

        Set<String> ids = new HashSet<>();
        for (JsonNode feature : list) {
            readFeature(feature, ids, places, errors);
        }
        return new MallPlaceReadResult(places, errors);
    }

    /**
     * Reads one feature: adds it to the places, adds one error, or does nothing when it is
     * not a shop, craft, amenity or elevator with an area (corridors, walls, lines...).
     *
     * @param feature the feature of the file
     * @param ids     the ids already read, to find repeated ids
     * @param places  where the place is added
     * @param errors  where the error is added
     */
    private void readFeature(JsonNode feature, Set<String> ids, List<MallPlace> places, List<String> errors) {
        JsonNode properties = feature.path("properties");
        String geometryType = feature.path("geometry").path("type").asText("");
        String id = IndoorMapReader.idOf(feature);
        String[] typeAndCategory = typeAndCategory(properties);

        boolean isPlace = typeAndCategory != null && id != null
                && ("Polygon".equals(geometryType) || "MultiPolygon".equals(geometryType));
        if (!isPlace) {
            return;
        }
        String type = typeAndCategory[0];
        String category = typeAndCategory[1];
        String name = IndoorMapReader.text(properties, "name");
        String label = name == null ? id : id + " (" + name + ")";

        if (!ids.add(id)) {
            errors.add(label + ": repeated id, only the first feature with this id is kept.");
            return;
        }
        if (MallPlace.SHOP.equals(type) && "vacant".equals(category)) {
            errors.add(label + ": vacant shop, not imported.");
            return;
        }
        if (name == null && (MallPlace.SHOP.equals(type) || MallPlace.CRAFT.equals(type))) {
            errors.add(label + ": " + type + " with no name, not imported.");
            return;
        }

        List<Double> levels;
        try {
            levels = LevelParser.parse(IndoorMapReader.text(properties, "level"));
        } catch (IllegalArgumentException e) {
            errors.add(label + ": " + e.getMessage() + ", not imported.");
            return;
        }

        List<List<double[][]>> polygons = IndoorMapReader.polygons(feature.path("geometry"));
        if (polygons == null) {
            errors.add(label + ": the polygon is not valid (at least 3 corners), not imported.");
            return;
        }

        if (name == null) {
            name = madeUpName(properties, category, levels.get(0));
        }
        places.add(new MallPlace(id, name, type, category, levels, PointOnSurface.ofPolygons(polygons)));
    }

    /**
     * The type and the category of a feature. A shop wins over the others, even when the feature
     * also has an amenity (forum 05/11), then craft, then amenity, then elevator.
     *
     * @param properties the properties of the feature
     * @return {type, category}, or null if the feature is not a shop, craft, amenity or elevator
     */
    private static String[] typeAndCategory(JsonNode properties) {
        for (String type : new String[]{MallPlace.SHOP, MallPlace.CRAFT, MallPlace.AMENITY}) {
            String category = IndoorMapReader.text(properties, type);
            if (category != null) {
                return new String[]{type, category};
            }
        }
        if (MallPlace.ELEVATOR.equals(IndoorMapReader.text(properties, "highway"))) {
            return new String[]{MallPlace.ELEVATOR, MallPlace.ELEVATOR};
        }
        return null;
    }

    /**
     * The name of an amenity or elevator that has none in the file: its category, the value of the
     * property with the name of the category (if any) and its main level, as in the statement
     * ("parking underground -1": amenity parking, parking = underground, level -1).
     *
     * @param properties the properties of the feature
     * @param category   the category of the place
     * @param mainLevel  the lowest level of the place
     * @return the name, for example "parking underground -1", "toilets 0" or "elevator -2"
     */
    private static String madeUpName(JsonNode properties, String category, double mainLevel) {
        String detail = IndoorMapReader.text(properties, category);
        return category + (detail == null ? "" : " " + detail) + " " + levelText(mainLevel);
    }

    /**
     * A level as text without useless zeros: -1.0 is "-1", 0.5 is "0.5", 1.25 is "1.25".
     *
     * @param level the level
     * @return the level as text
     */
    public static String levelText(double level) {
        return BigDecimal.valueOf(level).stripTrailingZeros().toPlainString();
    }
}
