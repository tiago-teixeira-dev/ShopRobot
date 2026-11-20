package com.example.mallmap;

import com.example.indoor.GeoPoint;

import java.util.List;

/**
 * A shop, craft, amenity or elevator of the shopping centre, read from the map file (USLP07).
 *
 * <p>The words follow the statement of USLP07: the <b>type</b> says what kind of place it is
 * ({@link #SHOP}, {@link #CRAFT}, {@link #AMENITY} or {@link #ELEVATOR}) and the <b>category</b>
 * is the value of that property in the file (for example "electronics" for a shop or "bank"
 * for an amenity). So "FNAC" is type shop, category electronics.</p>
 *
 * @param sourceId id of the feature in the file (for example "way/1368109332")
 * @param name     name of the place; a place without a name in the file gets one made of its
 *                 category and level (for example "parking underground -1")
 * @param type     {@link #SHOP}, {@link #CRAFT}, {@link #AMENITY} or {@link #ELEVATOR}
 * @param category value of the property of the type (for example "electronics", "bank", "elevator")
 * @param levels   every level of the place, in ascending order, at least one
 * @param location point on surface of the place, inside its area, the same as in USEI06
 */
public record MallPlace(String sourceId, String name, String type, String category,
                        List<Double> levels, GeoPoint location) {

    /** Type of a place with the "shop" property: it may sell products in the system. */
    public static final String SHOP = "shop";

    /** Type of a place with the "craft" property and no "shop" property: not a shop (forum 13/11). */
    public static final String CRAFT = "craft";

    /** Type of a place with only the "amenity" property. */
    public static final String AMENITY = "amenity";

    /** Type of a place with "highway" = "elevator". */
    public static final String ELEVATOR = "elevator";

    /**
     * Creates a place and keeps a copy of its levels.
     */
    public MallPlace {
        levels = List.copyOf(levels);
    }

    /** @return the lowest level, where the place is saved and counted in the summary */
    public double mainLevel() {
        return levels.get(0);
    }
}
