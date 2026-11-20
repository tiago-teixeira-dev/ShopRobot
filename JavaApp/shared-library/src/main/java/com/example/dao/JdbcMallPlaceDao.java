package com.example.dao;

import com.example.mallmap.MallPlace;

import javax.sql.DataSource;

/**
 * JDBC implementation of {@link MallPlaceDao}, through the PL/SQL function
 * {@code fn_import_place(location_id, source_id, name, type, category, level, latitude, longitude)},
 * which returns the id of the area (NFR08).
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

    @Override
    public int savePlace(int locationId, MallPlace place) {
        throw new UnsupportedOperationException("USLP07 in progress: implemented in #125");
    }
}
