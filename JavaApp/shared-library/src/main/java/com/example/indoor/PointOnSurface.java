package com.example.indoor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Calculates a point on surface of a polygon: a point that is always inside it (USEI06),
 * shared with USLP07.
 *
 * <p>The centre of a polygon (centroid) can fall outside it, for example in a U-shaped room.
 * This class uses the scan-line method:</p>
 * <ol>
 *   <li>draw a horizontal line near the middle of the polygon, at a height (latitude) where
 *       there is no corner, so the line never touches a corner;</li>
 *   <li>find where the line crosses the edges of the polygon and sort those crossings
 *       from left to right;</li>
 *   <li>the crossings come in pairs: between the 1st and the 2nd the line is inside,
 *       between the 2nd and the 3rd it is outside (a hole or the gap of the U), and so on;</li>
 *   <li>take the widest inside part and return its middle point.</li>
 * </ol>
 *
 * <p>Holes work the same way: their edges are crossings too. For a MultiPolygon, each
 * polygon is scanned and the widest inside part of all of them is used.</p>
 */
public final class PointOnSurface {

    private PointOnSurface() {
    }

    /**
     * Point on surface of a polygon without holes.
     *
     * @param ring the corners of the polygon, each as {longitude, latitude}, at least 3
     * @return a point inside the polygon [longitude, latitude]
     */
    public static GeoPoint of(double[][] ring) {
        // singletonList: List.of(ring) would see the double[][] as a list of double[] (varargs)
        return ofPolygons(List.of(Collections.singletonList(ring)));
    }

    /**
     * Point on surface of one or several polygons (a MultiPolygon).
     *
     * @param polygons each polygon as its rings: the first ring is the outside border,
     *                 the others are holes; each corner as {longitude, latitude}
     * @return a point inside the widest part of the polygons [longitude, latitude]
     */
    public static GeoPoint ofPolygons(List<List<double[][]>> polygons) {
        double bestWidth = -1;
        GeoPoint best = null;
        for (List<double[][]> rings : polygons) {
            double scanY = scanLine(rings.get(0));
            List<Double> crossings = crossings(rings, scanY);
            // pairs of crossings: [0,1] inside, [1,2] outside, [2,3] inside...
            for (int i = 0; i + 1 < crossings.size(); i += 2) {
                double width = crossings.get(i + 1) - crossings.get(i);
                if (width > bestWidth) {
                    bestWidth = width;
                    best = new GeoPoint((crossings.get(i) + crossings.get(i + 1)) / 2, scanY);
                }
            }
        }
        if (best == null) {
            // flat polygon (all corners on one line): its first corner is on its surface
            double[] first = polygons.get(0).get(0)[0];
            best = new GeoPoint(first[0], first[1]);
        }
        return best;
    }

    /**
     * Height (latitude) of the scan line: between the two corner heights that are
     * closest to the middle of the polygon, one below and one above it.
     * So the line is near the middle and never passes through a corner.
     *
     * @param outer the outside border of the polygon
     * @return the latitude of the scan line
     */
    private static double scanLine(double[][] outer) {
        double minY = Double.POSITIVE_INFINITY;
        double maxY = Double.NEGATIVE_INFINITY;
        for (double[] corner : outer) {
            minY = Math.min(minY, corner[1]);
            maxY = Math.max(maxY, corner[1]);
        }
        double middle = (minY + maxY) / 2;
        double below = minY;
        double above = maxY;
        for (double[] corner : outer) {
            double y = corner[1];
            if (y <= middle && y > below) {
                below = y;
            } else if (y > middle && y < above) {
                above = y;
            }
        }
        return (below + above) / 2;
    }

    /**
     * Longitudes where the scan line crosses the edges of every ring, from left to right.
     *
     * @param rings the rings of the polygon (border and holes)
     * @param scanY the latitude of the scan line
     * @return the longitudes of the crossings, sorted
     */
    private static List<Double> crossings(List<double[][]> rings, double scanY) {
        List<Double> xs = new ArrayList<>();
        for (double[][] ring : rings) {
            for (int i = 0; i < ring.length; i++) {
                double[] a = ring[i];
                double[] b = ring[(i + 1) % ring.length]; // the last corner joins the first one
                // the edge crosses the line if one end is above it and the other is not
                if ((a[1] > scanY) != (b[1] > scanY)) {
                    double x = a[0] + (scanY - a[1]) * (b[0] - a[0]) / (b[1] - a[1]);
                    xs.add(x);
                }
            }
        }
        Collections.sort(xs);
        return xs;
    }
}
