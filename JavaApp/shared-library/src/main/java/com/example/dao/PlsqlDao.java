package com.example.dao;

import javax.sql.DataSource;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Base class for the DAOs that call the PL/SQL functions of the database (NFR08).
 * <p>
 * Each call opens a connection, calls the function with a {@link CallableStatement},
 * reads the returned value and closes everything with try-with-resources.
 * Any {@link SQLException} is wrapped in a {@link DaoException}, so the callers
 * do not depend on JDBC.
 */
public abstract class PlsqlDao {

    /**
     * Turns the current row of a result set into an object.
     *
     * @param <T> type of the object created from each row
     */
    @FunctionalInterface
    public interface RowMapper<T> {

        /**
         * Maps the current row of the result set.
         *
         * @param rs result set positioned on the row to map
         * @return the object created from the row
         * @throws SQLException if a column cannot be read
         */
        T map(ResultSet rs) throws SQLException;
    }

    private final DataSource dataSource;

    /**
     * Creates the DAO with the data source used to open the connections.
     *
     * @param dataSource source of the database connections
     */
    protected PlsqlDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * Calls a function that returns a {@code SYS_REFCURSOR} and maps each row.
     *
     * @param function name of the PL/SQL function, for example {@code fn_get_levels}
     * @param mapper   converts each row into an object
     * @param params   input parameters of the function, in order
     * @param <T>      type of the objects in the returned list
     * @return the mapped rows, in the order returned by the function; empty if there are none
     * @throws DaoException if the call fails
     */
    protected <T> List<T> callForList(String function, RowMapper<T> mapper, Object... params) {
        try (Connection con = dataSource.getConnection();
             CallableStatement cs = con.prepareCall(callSql(function, params.length))) {
            cs.registerOutParameter(1, Types.REF_CURSOR);
            bind(cs, params);
            cs.execute();
            List<T> result = new ArrayList<>();
            try (ResultSet rs = cs.getObject(1, ResultSet.class)) {
                while (rs.next()) {
                    result.add(mapper.map(rs));
                }
            }
            return result;
        } catch (SQLException e) {
            throw new DaoException("Error calling " + function, e);
        }
    }

    /**
     * Calls a function that returns a {@code NUMBER}, such as a count or a new id.
     *
     * @param function name of the PL/SQL function
     * @param params   input parameters of the function, in order
     * @return the value returned by the function
     * @throws DaoException if the call fails
     */
    protected int callForInt(String function, Object... params) {
        try (Connection con = dataSource.getConnection();
             CallableStatement cs = con.prepareCall(callSql(function, params.length))) {
            cs.registerOutParameter(1, Types.INTEGER);
            bind(cs, params);
            cs.execute();
            return cs.getInt(1);
        } catch (SQLException e) {
            throw new DaoException("Error calling " + function, e);
        }
    }

    /**
     * Calls a function that returns a {@code VARCHAR2}.
     *
     * @param function name of the PL/SQL function
     * @param params   input parameters of the function, in order
     * @return the text returned by the function, or {@code null} if it returns null
     * @throws DaoException if the call fails
     */
    protected String callForString(String function, Object... params) {
        try (Connection con = dataSource.getConnection();
             CallableStatement cs = con.prepareCall(callSql(function, params.length))) {
            cs.registerOutParameter(1, Types.VARCHAR);
            bind(cs, params);
            cs.execute();
            return cs.getString(1);
        } catch (SQLException e) {
            throw new DaoException("Error calling " + function, e);
        }
    }

    /**
     * Builds the JDBC call syntax, for example {@code {? = call fn_get_shops(?)}}.
     *
     * @param function   name of the PL/SQL function
     * @param paramCount number of input parameters
     * @return the call string with one {@code ?} per parameter
     */
    private static String callSql(String function, int paramCount) {
        StringBuilder sb = new StringBuilder("{? = call ").append(function).append("(");
        for (int i = 0; i < paramCount; i++) {
            sb.append(i == 0 ? "?" : ", ?");
        }
        return sb.append(")}").toString();
    }

    /**
     * Binds the input parameters. They start at index 2, because index 1 is the return value.
     *
     * @param cs     statement to bind
     * @param params input parameters, in order
     * @throws SQLException if a parameter cannot be set
     */
    private static void bind(CallableStatement cs, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            cs.setObject(i + 2, params[i]);
        }
    }
}
