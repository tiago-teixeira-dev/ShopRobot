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
 * Runs SQL scripts from the resources on the database.
 *
 * <p>Used to load the USLP04 sample data and the USLP06 schema.</p>
 */
public final class SampleDataLoader {

    private static final String SCRIPT = "/uslp04-sample-data.sql";

    private SampleDataLoader() {
    }

    /**
     * Creates the tables and inserts the USLP04 sample data. Any existing data
     * in those tables is replaced.
     *
     * @param dataSource the database to load the data into
     * @throws DaoException if the script cannot be found, read or executed
     */
    public static void load(DataSource dataSource) {
        load(dataSource, SCRIPT);
    }

    /**
     * Runs the given SQL script from the resources on the database.
     *
     * @param dataSource the database to run the script on
     * @param script     path of the script in the resources, for example "/uslp06-schema.sql"
     * @throws DaoException if the script cannot be found, read or executed
     */
    public static void load(DataSource dataSource, String script) {
        try (InputStream stream = SampleDataLoader.class.getResourceAsStream(script)) {
            if (stream == null) {
                throw new DaoException("SQL script not found: " + script, null);
            }
            try (Connection connection = dataSource.getConnection();
                 InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                RunScript.execute(connection, reader);
            }
        } catch (SQLException | IOException e) {
            throw new DaoException("Failed to run SQL script " + script, e);
        }
    }
}