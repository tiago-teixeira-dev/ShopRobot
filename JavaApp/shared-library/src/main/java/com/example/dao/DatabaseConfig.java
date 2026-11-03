package com.example.dao;

import oracle.jdbc.pool.OracleDataSource;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Map;

/**
 * Connection to the shared Oracle XE database (NFR06).
 *
 * <p>The settings come from the environment variables DB_URL, DB_USER and
 * DB_PASSWORD (NFR03), so no setting or password is written in the code.
 * See doc/NFR06/setup-guide.md.</p>
 */
public final class DatabaseConfig {

    static final String URL_VARIABLE = "DB_URL";
    static final String USER_VARIABLE = "DB_USER";
    static final String PASSWORD_VARIABLE = "DB_PASSWORD";

    private static DataSource dataSource;

    private DatabaseConfig() {
    }

    /**
     * Returns the data source of the Oracle XE database, created the first
     * time from the environment variables.
     *
     * @return the data source
     * @throws DaoException if a variable is missing
     */
    public static synchronized DataSource getDataSource() {
        if (dataSource == null) {
            dataSource = create(System.getenv());
        }
        return dataSource;
    }

    /**
     * Creates the data source from the given variables.
     *
     * @param variables the variables, usually {@code System.getenv()}
     * @return the data source
     * @throws DaoException if a variable is missing or blank
     */
    static DataSource create(Map<String, String> variables) {
        String url = require(variables, URL_VARIABLE);
        String user = require(variables, USER_VARIABLE);
        String password = require(variables, PASSWORD_VARIABLE);
        try {
            OracleDataSource oracle = new OracleDataSource();
            oracle.setURL(url);
            oracle.setUser(user);
            oracle.setPassword(password);
            return oracle;
        } catch (SQLException e) {
            throw new DaoException("Invalid database settings in " + URL_VARIABLE + ".", e);
        }
    }

    /**
     * Checks that the database can be reached by running a simple query.
     *
     * @throws DaoException if a variable is missing, or the connection or the query fails
     */
    public static void checkConnection() {
        try (Connection connection = getDataSource().getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute("SELECT 1 FROM dual");
        } catch (SQLException e) {
            throw new DaoException("Could not connect to the database (" + e.getMessage() + "). "
                    + "Check that Oracle XE is running and the DB_ variables are correct.", e);
        }
    }

    private static String require(Map<String, String> variables, String name) {
        String value = variables.get(name);
        if (value == null || value.isBlank()) {
            throw new DaoException(name + " is not set. See doc/NFR06/setup-guide.md.", null);
        }
        return value;
    }
}
