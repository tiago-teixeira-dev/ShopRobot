package com.example.dao;

import com.example.mallmap.MallPlace;

import javax.sql.DataSource;

/**
 * JDBC implementation of {@link MallPlaceDao}, through the PL/SQL function
 * {@code fn_import_place(location_id, source_id, name, type, category, level, latitude, longitude)},
 * which returns the id of the area (NFR08).
 *
 * <p>Each place is saved in its own call: the function is only one statement for JDBC, so a place
 * is saved whole or not at all, and an error in one place does not undo the others (AC4).</p>
 */
public class JdbcMallPlaceDao extends PlsqlDao implements MallPlaceDao {

    /**
     * Creates the DAO.
     *
     * @param dataSource the database to save to
     */
    public JdbcMallPlaceDao(DataSource dataSource) {
        super(dataSource);
    }

    /**
     * Saves a place through {@code fn_import_place}, on its main level. The location of the place
     * is [longitude, latitude], as in the file; the function receives the latitude first.
     *
     * @param locationId shopping location the place belongs to
     * @param place      the place to save
     * @return the id of the saved area
     * @throws DaoException if the place cannot be saved
     */
    @Override
    public int savePlace(int locationId, MallPlace place) {
        return callForInt("fn_import_place", locationId, place.sourceId(), place.name(), place.type(),
                place.category(), place.mainLevel(), place.location().latitude(), place.location().longitude());
    }
}
