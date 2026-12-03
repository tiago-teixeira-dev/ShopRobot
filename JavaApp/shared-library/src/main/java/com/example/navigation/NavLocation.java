package com.example.navigation;

/**
 * A special point of the mall (row of {@code locations.csv}): an entrance, the main entrance of a store,
 * a robot station or a delivery spot.
 *
 * @param id       unique id, for example {@code MAIN_S0018}
 * @param type     what the point is
 * @param vertexId vertex where the point is
 * @param spaceId  space the point belongs to
 */
public record NavLocation(String id, LocationType type, int vertexId, String spaceId) {
}
