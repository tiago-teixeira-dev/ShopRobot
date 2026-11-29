package com.example.domain;

import com.example.dao.DaoException;
import com.example.dao.DeliverySpotDao;

import java.util.List;
import java.util.Optional;

/**
 * Shows and changes the default delivery spot of a customer (USLP13).
 *
 * <p>Business-rule errors are thrown as {@link IllegalArgumentException};
 * database errors come from the DAO as {@link DaoException}.</p>
 */
public class DeliverySpotService {

    /** Message used when the customer id is missing. */
    static final String CUSTOMER_REQUIRED = "The customer id is required.";

    /** Message used when no place was chosen. */
    static final String PLACE_REQUIRED = "Choose a place of the mall.";

    private final DeliverySpotDao dao;

    /**
     * Creates the service.
     *
     * @param dao where the levels, places and spots are read and saved
     */
    public DeliverySpotService(DeliverySpotDao dao) {
        this.dao = dao;
    }

    /**
     * Levels of the mall, the first choice of the customer (AC3).
     *
     * @return the level numbers, ordered
     * @throws DaoException if the levels cannot be read
     */
    public List<Double> levels() {
        return dao.findLevels();
    }

    /**
     * Places of a level that can be a delivery spot (AC4).
     *
     * @param level level chosen by the customer
     * @return the places, ordered by name
     * @throws DaoException if the places cannot be read
     */
    public List<MallPlaceOption> placesOf(double level) {
        return dao.findPlacesByLevel(level);
    }

    /**
     * Current delivery spot of the customer (AC2).
     *
     * @param customerId id of the customer
     * @return the spot, or empty if the customer has none
     * @throws IllegalArgumentException if the customer id is missing
     * @throws DaoException             if the spot cannot be read
     */
    public Optional<DeliverySpot> current(String customerId) {
        requireCustomer(customerId);
        return dao.findByCustomer(customerId);
    }

    /**
     * Saves the chosen place as the delivery spot of the customer (AC1, AC5).
     *
     * @param customerId id of the customer
     * @param place      place chosen by the customer
     * @return the new spot
     * @throws IllegalArgumentException if the customer id or the place is missing
     * @throws DaoException             if the spot cannot be saved
     */
    public DeliverySpot choose(String customerId, MallPlaceOption place) {
        requireCustomer(customerId);

        if(place == null) {
            throw new IllegalArgumentException(PLACE_REQUIRED);
        }

        dao.save(customerId, place.areaId());
        return place.toDeliverySpot();
    }

    /**
     * Refuses a missing customer id.
     *
     * @param customerId id to check
     * @throws IllegalArgumentException if it is null or blank
     */
    private static void requireCustomer(String customerId) {
        if(customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException(CUSTOMER_REQUIRED);
        }
    }
}