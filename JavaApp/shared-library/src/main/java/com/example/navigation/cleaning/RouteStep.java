package com.example.navigation.cleaning;

import com.example.navigation.NavEdge;

/**
 * One step of the cleaning route (USEI16, AC5): the robot goes from one vertex to the next along a segment.
 *
 * @param fromVertex id of the vertex where the step starts
 * @param toVertex   id of the vertex where the step ends
 * @param edge       the segment walked
 * @param repeated   true if the segment is walked again because of the Eulerization
 */
public record RouteStep(int fromVertex, int toVertex, NavEdge edge, boolean repeated) {

    /** Returns the length of the step in metres. Complexity: O(1). */
    public double lengthM() {
        return edge.distanceM();
    }
}
