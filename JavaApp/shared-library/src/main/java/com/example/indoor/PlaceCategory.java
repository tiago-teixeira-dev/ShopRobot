package com.example.indoor;

/**
 * Where the type of a place is looked for in the nearest search (USEI10, AC3).
 */
public enum PlaceCategory {

    /**
     * Only the amenity value of the place.
     */
    AMENITY,

    /**
     * Only the shop value of the place.
     */
    SHOP,

    /**
     * The amenity or the shop value.
     */
    BOTH;

    /**
     * Checks if the place has the type in this category, exactly (upper and lower case count, AC5).
     *
     * <p>Complexity: O(1) (comparison of two short texts).</p>
     *
     * @param place the place
     * @param type  the type looked for, already trimmed
     * @return true if the place has that type in this category
     */
    public boolean matches(IndoorFeature place, String type) {
        return switch (this) {
            case AMENITY -> type.equals(place.getAmenity());
            case SHOP -> type.equals(place.getShop());
            case BOTH -> type.equals(place.getAmenity()) || type.equals(place.getShop());
        };
    }
}