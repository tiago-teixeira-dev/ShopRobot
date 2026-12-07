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
 * Several calls can also run in one transaction with {@link #inTransaction}.
 * <p>
 * The PL/SQL functions never commit: the transaction is controlled here, in the DAO. The calls that can
 * change data ({@link #callForInt(String, Object...)} and {@link #callForString}) run with auto-commit off
 * and are committed by the DAO only when the function succeeds, or rolled back when it fails.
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

    /**
     * Work done with one connection, inside a transaction.
     */
    @FunctionalInterface
    public interface TransactionWork {

        /**
         * Runs the calls of the transaction.
         *
         * @param connection connection of the transaction, with auto-commit off
         * @throws SQLException if a call fails, which rolls back the transaction
         */
        void run(Connection connection) throws SQLException;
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
     * Calls a function that returns a {@code NUMBER}, such as a count or a new id,
     * in its own connection and transaction: committed by the DAO if it succeeds, rolled back if it fails.
     *
     * @param function name of the PL/SQL function
     * @param params   input parameters of the function, in order
     * @return the value returned by the function
     * @throws DaoException if the call fails
     */
    protected int callForInt(String function, Object... params) {
        int[] result = new int[1];
        inTransaction("Error calling " + function, con -> result[0] = callForInt(con, function, params));
        return result[0];
    }

    /**
     * Calls a function that returns a {@code NUMBER} on a connection that is already open,
     * for example inside {@link #inTransaction}.
     *
     * @param con      open connection
     * @param function name of the PL/SQL function
     * @param params   input parameters of the function, in order
     * @return the value returned by the function
     * @throws SQLException if the call fails
     */
    protected int callForInt(Connection con, String function, Object... params) throws SQLException {
        try (CallableStatement cs = con.prepareCall(callSql(function, params.length))) {
            cs.registerOutParameter(1, Types.INTEGER);
            bind(cs, params);
            cs.execute();
            return cs.getInt(1);
        }
    }

    /**
     * Calls a function that returns a {@code VARCHAR2}, in its own connection and transaction:
     * committed by the DAO if it succeeds, rolled back if it fails.
     *
     * @param function name of the PL/SQL function
     * @param params   input parameters of the function, in order
     * @return the text returned by the function, or {@code null} if it returns null
     * @throws DaoException if the call fails
     */
    protected String callForString(String function, Object... params) {
        String[] result = new String[1];
        inTransaction("Error calling " + function, con -> {
            try (CallableStatement cs = con.prepareCall(callSql(function, params.length))) {
                cs.registerOutParameter(1, Types.VARCHAR);
                bind(cs, params);
                cs.execute();
                result[0] = cs.getString(1);
            }
        });
        return result[0];
    }

    /**
     * Runs several calls in one transaction: commits if all succeed,
     * rolls back if one fails. The PL/SQL functions must not commit.
     *
     * @param description what the transaction does, used in the error message
     * @param work        the calls to run with the transaction's connection
     * @throws DaoException if a call fails (after the rollback)
     */
    protected void inTransaction(String description, TransactionWork work) {
        try (Connection con = dataSource.getConnection()) {
            con.setAutoCommit(false);
            try {
                work.run(con);
                con.commit();
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DaoException(description, e);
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