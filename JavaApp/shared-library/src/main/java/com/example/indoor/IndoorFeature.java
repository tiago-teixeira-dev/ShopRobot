package com.example.indoor;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * A room or area of the shopping location, read from the GeoJSON map file (USEI06).
 *
 * <p>It keeps everything the file says about the place: its id, indoor classification,
 * name, levels, amenity, shop, every other property, and its location (point on surface).
 * The levels are kept in ascending order, so the first one is the main level, where the
 * main entrance is.</p>
 */
public class IndoorFeature {

    /** Vertical distance between two consecutive levels, in metres. */
    public static final double METRES_PER_LEVEL = 5.0;

    private final String id;
    private final String indoor;
    private final String name;
    private final List<Double> levels;
    private final String amenity;
    private final String shop;
    private final GeoPoint location;
    private final Map<String, String> properties;

    /**
     * Creates a place.
     *
     * @param id         unique identifier of the feature (for example "way/1368168053")
     * @param indoor     indoor classification, "room" or "area"
     * @param name       name of the place, or null if it has none
     * @param levels     every level of the place, in ascending order, at least one
     * @param amenity    value of the "amenity" property, or null if it has none
     * @param shop       value of the "shop" property, or null if it has none
     * @param location   point on surface of the place [longitude, latitude]
     * @param properties every property of the file, as text
     */
    public IndoorFeature(String id, String indoor, String name, List<Double> levels,
                         String amenity, String shop, GeoPoint location,
                         Map<String, String> properties) {
        this.id = id;
        this.indoor = indoor;
        this.name = name;
        this.levels = List.copyOf(levels);
        this.amenity = amenity;
        this.shop = shop;
        this.location = location;
        this.properties = Collections.unmodifiableMap(properties);
    }

    /** @return the unique identifier of the feature */
    public String getId() {
        return id;
    }

    /** @return the indoor classification, "room" or "area" */
    public String getIndoor() {
        return indoor;
    }

    /** @return the name of the place, or null if it has none */
    public String getName() {
        return name;
    }

    /** @return every level of the place, in ascending order */
    public List<Double> getLevels() {
        return levels;
    }

    /** @return the lowest level, where the main entrance is */
    public double getMainLevel() {
        return levels.get(0);
    }

    /** @return the value of the "amenity" property, or null if it has none */
    public String getAmenity() {
        return amenity;
    }

    /** @return the value of the "shop" property, or null if it has none */
    public String getShop() {
        return shop;
    }

    /** @return true if the place is an establishment, i.e. it has a shop or an amenity */
    public boolean isEstablishment() {
        return amenity != null || shop != null;
    }

    /** @return the point on surface of the place [longitude, latitude] */
    public GeoPoint getLocation() {
        return location;
    }

    /** @return the altitude of the main level, in metres */
    public double getAltitude() {
        return altitudeAt(getMainLevel());
    }

    /**
     * Altitude of a level: 5 metres per level, negative below level 0.
     *
     * @param level the level
     * @return the altitude of that level, in metres
     */
    public static double altitudeAt(double level) {
        return METRES_PER_LEVEL * level;
    }

    /** @return every property of the file, as text */
    public Map<String, String> getProperties() {
        return properties;
    }

    @Override
    public String toString() {
        return id + " | " + indoor + " | " + (name == null ? "(no name)" : name)
                + " | levels " + levels + " | amenity " + amenity + " | shop " + shop
                + " | [" + location.longitude() + ", " + location.latitude() + ", " + getAltitude() + "]";
    }
}
