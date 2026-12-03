package com.example.navigation;

/**
 * A space of the mall (row of {@code spaces.csv}): a store, a corridor, an elevator...
 *
 * @param id                  unique id, for example {@code S0143}
 * @param osmId               id of the space in OpenStreetMap
 * @param name                name of the space, may be empty
 * @param type                type of the space (store, corridor, elevator...)
 * @param level               level of the space
 * @param areaM2              area in square metres
 * @param capacityRobotsPerMin how many robots can cross it in a minute
 */
public record NavSpace(String id, String osmId, String name, String type, double level, double areaM2,
                       int capacityRobotsPerMin) {
}
