package com.example.dao;

import com.example.domain.DeliverySpot;
import com.example.domain.MallPlaceOption;

import java.util.List;
import java.util.Optional;

/**
 * Data access for the default delivery spot of the customers (USLP13).
 *
 * <p>The service depends on this interface, not on how the data is stored,
 * so it can be tested without a database. The levels and places can also be used
 * to choose the place of a robot station (USLP14).</p>
 */
public interface DeliverySpotDao {

    /**
     * Finds the level numbers of the mall, ordered (0, 0.5, 1...).
     *
     * @return the level numbers, or an empty list if there are none (never null)
     * @throws DaoException if the levels cannot be read
     */
    List<Double> findLevels();

    /**
     * Finds the places of a level that can be a delivery spot: with a point, not an elevator,
     * toilets or the food court; ordered by name.
     *
     * @param level level number
     * @return the places, or an empty list if there are none (never null)
     * @throws DaoException if the places cannot be read
     */
    List<MallPlaceOption> findPlacesByLevel(double level);

    /**
     * Finds the delivery spot of a customer.
     *
     * @param customerId id of the customer, for example "C0176"
     * @return the spot, or empty if the customer has none
     * @throws DaoException if the spot cannot be read
     */
    Optional<DeliverySpot> findByCustomer(String customerId);

    /**
     * Saves a place as the delivery spot of a customer; it replaces the old one.
     *
     * @param customerId id of the customer
     * @param areaId     id of the place
     * @throws DaoException if the spot cannot be saved, or the place cannot be a spot
     */
    void save(String customerId, int areaId);
}