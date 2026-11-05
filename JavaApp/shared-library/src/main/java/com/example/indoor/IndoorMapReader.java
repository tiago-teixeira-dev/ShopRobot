package com.example.indoor;

import java.nio.file.Path;

/**
 * Reads the rooms and areas of a GeoJSON map file (USEI06), shared with USLP07.
 *
 * <p>A feature is eligible when its "indoor" property is "room" or "area", its geometry is
 * a Polygon or a MultiPolygon and it has a non-empty unique id. The levels are normalised
 * ("1", "0;1" or "0-2") and the location is the point on surface of the polygon.</p>
 */
public class IndoorMapReader {

    /**
     * Reads the eligible places of a GeoJSON map file.
     *
     * @param file the GeoJSON file
     * @return the eligible places and one error per eligible place that could not be read
     * @throws MapReadException if the file is missing, cannot be read or is not valid JSON
     */
    public MapReadResult read(Path file) throws MapReadException {
        throw new UnsupportedOperationException("Not implemented yet: USEI06 (#165)");
    }
}
