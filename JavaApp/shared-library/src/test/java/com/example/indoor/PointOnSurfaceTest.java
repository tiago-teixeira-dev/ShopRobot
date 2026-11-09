package com.example.indoor;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests of the point on surface calculated by {@link PointOnSurface} (USEI06, AC2).
 */
class PointOnSurfaceTest {

    private static final double DELTA = 1e-9;

    /** Ray casting: true if the point is strictly inside the ring of corners {x, y}. */
    private static boolean inside(GeoPoint p, double[][] ring) {
        boolean in = false;
        for (int i = 0, j = ring.length - 1; i < ring.length; j = i++) {
            double xi = ring[i][0], yi = ring[i][1], xj = ring[j][0], yj = ring[j][1];
            if ((yi > p.latitude()) != (yj > p.latitude())
                    && p.longitude() < (xj - xi) * (p.latitude() - yi) / (yj - yi) + xi) {
                in = !in;
            }
        }
        return in;
    }

    @Test
    @DisplayName("a square gives its centre")
    void squareGivesItsCentre() {
        GeoPoint p = PointOnSurface.of(new double[][]{{0, 0}, {4, 0}, {4, 4}, {0, 4}});

        assertEquals(2.0, p.longitude(), DELTA);
        assertEquals(2.0, p.latitude(), DELTA);
    }

    @Test
    @DisplayName("a U-shaped room gives a point inside, not in the gap of the U")
    void uShapeGivesAPointInside() {
        double[][] u = {{0, 0}, {3, 0}, {3, 3}, {2, 3}, {2, 1}, {1, 1}, {1, 3}, {0, 3}};

        GeoPoint p = PointOnSurface.of(u);

        assertTrue(inside(p, u), "outside the U: " + p);
    }

    @Test
    @DisplayName("an L-shaped room gives a point inside")
    void lShapeGivesAPointInside() {
        double[][] l = {{0, 0}, {4, 0}, {4, 1}, {1, 1}, {1, 4}, {0, 4}};

        GeoPoint p = PointOnSurface.of(l);

        assertTrue(inside(p, l), "outside the L: " + p);
    }

    @Test
    @DisplayName("a triangle gives a point inside")
    void triangleGivesAPointInside() {
        double[][] triangle = {{0, 0}, {6, 0}, {1, 5}};

        assertTrue(inside(PointOnSurface.of(triangle), triangle));
    }

    @Test
    @DisplayName("the corners can be in any direction (clockwise or not)")
    void directionOfTheCornersDoesNotMatter() {
        double[][] u = {{0, 3}, {1, 3}, {1, 1}, {2, 1}, {2, 3}, {3, 3}, {3, 0}, {0, 0}};

        assertTrue(inside(PointOnSurface.of(u), u));
    }

    @Test
    @DisplayName("a polygon with a hole gives a point outside the hole")
    void polygonWithAHole() {
        double[][] border = {{0, 0}, {4, 0}, {4, 4}, {0, 4}};
        double[][] hole = {{1, 1}, {3, 1}, {3, 3}, {1, 3}};

        GeoPoint p = PointOnSurface.ofPolygons(List.of(List.of(border, hole)));

        assertTrue(inside(p, border), "outside the border: " + p);
        assertFalse(inside(p, hole), "inside the hole: " + p);
    }

    @Test
    @DisplayName("a MultiPolygon gives a point inside its widest part")
    void multiPolygonUsesTheWidestPart() {
        double[][] small = {{0, 0}, {1, 0}, {1, 1}, {0, 1}};
        double[][] large = {{10, 0}, {20, 0}, {20, 5}, {10, 5}};

        GeoPoint p = PointOnSurface.ofPolygons(
                List.of(Collections.singletonList(small), Collections.singletonList(large)));

        assertTrue(inside(p, large), "not in the large polygon: " + p);
    }

    @Test
    @DisplayName("real coordinates [longitude, latitude] keep their order")
    void realCoordinatesKeepTheirOrder() {
        double[][] square = {{-8.6560, 41.1800}, {-8.6550, 41.1800}, {-8.6550, 41.1810}, {-8.6560, 41.1810}};

        GeoPoint p = PointOnSurface.of(square);

        assertEquals(-8.6555, p.longitude(), 1e-7);
        assertEquals(41.1805, p.latitude(), 1e-7);
    }

    @Test
    @DisplayName("a flat polygon (corners on one line) gives its first corner")
    void flatPolygonGivesItsFirstCorner() {
        GeoPoint p = PointOnSurface.of(new double[][]{{0, 0}, {1, 0}, {2, 0}});

        assertEquals(0.0, p.longitude(), DELTA);
        assertEquals(0.0, p.latitude(), DELTA);
    }
}
