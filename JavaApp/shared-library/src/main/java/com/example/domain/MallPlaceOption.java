package com.example.domain;

/**
 * A place of the mall that can be chosen as a delivery spot (USLP13) or as the place of a station (USLP14).
 * One row of fn_get_places_by_level.
 *
 * @param areaId    id of the place (AREA.area_id)
 * @param name      name of the place
 * @param category  category of the place (shop, craft, amenity)
 * @param type      type of the place (electronics, fast_food...)
 * @param level     level number of the place
 * @param longitude longitude of the point of the place
 * @param latitude  latitude of the point of the place
 */
public record MallPlaceOption(int areaId, String name, String category, String type,
                              double level, double longitude, double latitude) {

    /**
     * Text shown in the list of places, e.g. "FNAC (shop, electronics)".
     *
     * @return name, category and type
     */
    public String label() {
        return name + " (" + category + ", " + type + ")";
    }

    /**
     * The delivery spot given by this place (AC1: the place gives the name, level and point).
     *
     * @return a new delivery spot with the data of this place
     */
    public DeliverySpot toDeliverySpot() {
        return new DeliverySpot(areaId, name, level, longitude, latitude);
    }
}