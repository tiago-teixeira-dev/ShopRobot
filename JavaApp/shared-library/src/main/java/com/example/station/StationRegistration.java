package com.example.station;

import java.util.List;

/**
 * Result of registering a robot station (USLP14).
 *
 * @param station  the station as it was saved
 * @param created  true if it is a new station, false if a station with that ID was updated
 * @param warnings messages that do not stop the registration, for example another station
 *                 already near the same place (forum, 27/11)
 */
public record StationRegistration(RobotStation station, boolean created, List<String> warnings) {
}
