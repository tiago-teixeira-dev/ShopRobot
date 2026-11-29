package com.example.dao;

import com.example.domain.DeliverySpot;
import com.example.domain.MallPlaceOption;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of {@link DeliverySpotDao}, through the PL/SQL functions
 * {@code fn_get_levels}, {@code fn_get_places_by_level}, {@code fn_get_delivery_spot}
 * and {@code fn_set_delivery_spot} (NFR08, USLP13).
 */
public class JdbcDeliverySpotDao extends PlsqlDao implements DeliverySpotDao {

    /** Error code raised by {@code fn_set_delivery_spot} when the place cannot be a spot (ORA-20004). */
    static final int PLACE_NOT_ALLOWED = 20004;

    /** Message of the {@link DaoException} thrown when the place cannot be a spot. */
    static final String PLACE_NOT_ALLOWED_MESSAGE = "This place cannot be a delivery spot.";

    /**
     * Creates a DAO that gets its connections from the given data source.
     *
     * @param dataSource the source of database connections
     */
    public JdbcDeliverySpotDao(DataSource dataSource) {
        super(dataSource);
    }

    /**
     * Finds the level numbers through {@code fn_get_levels}, read as decimals (0.5 is kept).
     *
     * @return the level numbers, ordered
     * @throws DaoException if the function cannot be called
     */
    @Override
    public List<Double> findLevels() {
        return callForList("fn_get_levels", rs -> rs.getDouble("level_number"));
    }

    /**
     * Finds the places of a level through {@code fn_get_places_by_level}.
     *
     * @param level level number
     * @return the places, ordered by name
     * @throws DaoException if the function cannot be called
     */
    @Override
    public List<MallPlaceOption> findPlacesByLevel(double level) {
        return callForList("fn_get_places_by_level",
                rs -> new MallPlaceOption(
                        rs.getInt("area_id"),
                        rs.getString("name"),
                        rs.getString("category"),
                        rs.getString("type"),
                        rs.getDouble("level_number"),
                        rs.getDouble("longitude"),
                        rs.getDouble("latitude")),
                level);
    }

    /**
     * Finds the spot of a customer through {@code fn_get_delivery_spot}.
     *
     * @param customerId id of the customer
     * @return the spot, or empty if the function returns no rows
     * @throws DaoException if the function cannot be called
     */
    @Override
    public Optional<DeliverySpot> findByCustomer(String customerId) {
        List<DeliverySpot> found = callForList("fn_get_delivery_spot",
                rs -> new DeliverySpot(
                        rs.getInt("area_id"),
                        rs.getString("name"),
                        rs.getDouble("level_number"),
                        rs.getDouble("longitude"),
                        rs.getDouble("latitude")),
                customerId);
        return found.stream().findFirst();
    }

    /**
     * Saves the spot through {@code fn_set_delivery_spot}.
     *
     * @param customerId id of the customer
     * @param areaId     id of the place
     * @throws DaoException with the message {@value #PLACE_NOT_ALLOWED_MESSAGE} if the place
     *                      cannot be a spot (ORA-20004), or with the original error otherwise
     */
    @Override
    public void save(String customerId, int areaId) {
        try {
            callForInt("fn_set_delivery_spot", customerId, areaId);
        } catch (DaoException e) {
            if (e.getCause() instanceof SQLException sql && sql.getErrorCode() == PLACE_NOT_ALLOWED) {
                throw new DaoException(PLACE_NOT_ALLOWED_MESSAGE, sql);
            }
            throw e;
        }
    }
}