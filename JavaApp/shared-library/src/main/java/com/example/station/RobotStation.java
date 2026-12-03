package com.example.station;

import com.example.domain.MallPlaceOption;

/**
 * A robot station of the mall (USLP14): where robots park and charge.
 *
 * <p>A station registered in USLP14 is near a place of the mall, chosen by level and place as the
 * delivery spot of USLP13: the station gets the level and the location point of that place. The
 * stations of the base data (stations.csv, Sprint 1) have no place until they are registered again
 * with their ID (forum, 25/11 and 24/11), so {@code place} may be null.</p>
 *
 * @param id       business id, "S" and three digits (for example "S007")
 * @param name     name of the station, unique
 * @param capacity number of robot spots, an even number from 6 to 12
 * @param place    the place the station is near, or null if it has none yet
 */
public record RobotStation(String id, String name, int capacity, MallPlaceOption place) {

    /**
     * @return one line with the station, for example
     *         {@code S007 Entrada Este | 8 spots | level 0, near Fnac (-8.65483150, 41.18125370)}
     */
    public String describe() {
        return id + " " + name + " | " + capacity + " spots | "
                + (place == null ? "location not set" : place.toDeliverySpot().description());
    }
}
