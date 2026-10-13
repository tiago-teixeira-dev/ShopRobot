package com.example.dao;

import org.h2.tools.RunScript;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Loads the sample levels, areas and shops into the database.
 *
 * <p>Temporary solution for USLP04, until the shopping data is imported from a
 * GeoJSON file (USLP06).</p>
 */
public final class SampleDataLoader {

    private static final String SCRIPT = "/uslp04-sample-data.sql";

    private SampleDataLoader() {
    }

    /**
     * Creates the tables and inserts the sample data. Any existing data in those
     * tables is replaced.
     *
     * @param dataSource the database to load the data into
     * @throws DaoException if the script cannot be found, read or executed
     */
    public static void load(DataSource dataSource) {
        try (InputStream stream = SampleDataLoader.class.getResourceAsStream(SCRIPT)) {
            if (stream == null) {
                throw new DaoException("Sample data script not found: " + SCRIPT, null);
            }
            try (Connection connection = dataSource.getConnection();
                 InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                RunScript.execute(connection, reader);
            }
        } catch (SQLException | IOException e) {
            throw new DaoException("Failed to load sample data", e);
        }
    }
}