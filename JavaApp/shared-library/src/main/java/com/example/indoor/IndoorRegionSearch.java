package com.example.indoor;

import java.util.List;

/**
 * Finds the amenities and shops of a given type inside a 3D region of the shopping location (USEI09).
 */
public class IndoorRegionSearch {

    /**
     * Prepares the search over the given places.
     *
     * @param places the places read from the map
     */
    public IndoorRegionSearch(List<IndoorFeature> places) {
        throw new UnsupportedOperationException("Not implemented yet: USEI09 (#188)");
    }

    /**
     * Finds the places of a type whose location point is inside the region, limits included.
     *
     * @param type    the amenity or shop value, case-sensitive
     * @param cornerA one corner [longitude, latitude, altitude in metres]
     * @param cornerB the opposite corner [longitude, latitude, altitude in metres]
     * @return each place found once, sorted by id; empty if none
     * @throws IllegalArgumentException if the type is null or blank, or a corner is invalid
     */
    public List<IndoorFeature> find(String type, double[] cornerA, double[] cornerB) {
        throw new UnsupportedOperationException("Not implemented yet: USEI09 (#188)");
    }

    /** @return the 3D tree of the establishments */
    public IndoorKdTree getTree() {
        throw new UnsupportedOperationException("Not implemented yet: USEI09 (#188)");
    }

    /** @return the conversion of longitude and latitude to metres */
    public LocalProjection getProjection() {
        throw new UnsupportedOperationException("Not implemented yet: USEI09 (#188)");
    }
}