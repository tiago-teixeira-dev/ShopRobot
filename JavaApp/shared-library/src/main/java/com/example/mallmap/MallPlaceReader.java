package com.example.mallmap;

import com.example.indoor.MapReadException;

import java.nio.file.Path;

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

    /**
     * Reads the places of a GeoJSON map file.
     *
     * @param file the GeoJSON file
     * @return the places that can be imported and one error per place that cannot
     * @throws MapReadException if the file is missing, cannot be read or is not valid JSON
     */
    public MallPlaceReadResult read(Path file) throws MapReadException {
        throw new UnsupportedOperationException("USLP07 in progress: implemented in #123");
    }
}
