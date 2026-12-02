package com.example.dao;

import com.example.domain.StockProblem;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

/**
 * JDBC implementation of {@link OrderDao}, through the PL/SQL functions {@code fn_get_stock_problems},
 * {@code fn_count_free_robots} and {@code fn_create_order} (USLP16, NFR08).
 *
 * <p>Each operation is one call in its own connection. {@code fn_create_order} inserts the order, its items
 * and empties the cart in that one call, so it is saved or rolled back as a whole (D9 of the readme).</p>
 */
public class JdbcOrderDao extends PlsqlDao implements OrderDao {

    /** Error code raised by {@code fn_create_order} when a product has not enough stock (ORA-20006). */
    static final int NOT_ENOUGH_STOCK = 20006;

    /**
     * Creates a DAO that gets its connections from the given data source.
     *
     * @param dataSource the source of database connections
     */
    public JdbcOrderDao(DataSource dataSource) {
        super(dataSource);
    }

    /**
     * Finds the cart lines without enough stock through {@code fn_get_stock_problems}.
     *
     * @param customerId id of the customer
     * @return the products without enough stock, ordered by name; empty if every product has stock
     * @throws DaoException if the function cannot be called
     */
    @Override
    public List<StockProblem> findStockProblems(String customerId) {
        return callForList("fn_get_stock_problems", rs -> new StockProblem(
                rs.getLong("product_id"),
                rs.getString("product_name"),
                rs.getInt("quantity"),
                rs.getInt("stock")), customerId);
    }

    /**
     * Counts the free robots of one class through {@code fn_count_free_robots}.
     *
     * @param refrigerated true for refrigerated robots, false for regular ones
     * @param start        start of the window
     * @param end          end of the window
     * @return the number of free robots
     * @throws DaoException if the function cannot be called
     */
    @Override
    public int countFreeRobots(boolean refrigerated, LocalDateTime start, LocalDateTime end) {
        return callForInt("fn_count_free_robots", refrigerated ? 1 : 0,
                Timestamp.valueOf(start), Timestamp.valueOf(end));
    }

    /**
     * Creates the order through {@code fn_create_order}.
     *
     * @param customerId   id of the customer
     * @param createdAt    time of the checkout
     * @param deliveryTime delivery time chosen by the customer
     * @return the id of the new order
     * @throws DaoException with the message of the database, for example "There is not enough stock of Livros.",
     *                      if a product has no stock now (ORA-20006), or with the original error otherwise
     */
    @Override
    public String createOrder(String customerId, LocalDateTime createdAt, LocalDateTime deliveryTime) {
        try {
            return callForString("fn_create_order", customerId,
                    Timestamp.valueOf(createdAt), Timestamp.valueOf(deliveryTime));
        } catch (DaoException e) {
            if (e.getCause() instanceof SQLException sql && sql.getErrorCode() == NOT_ENOUGH_STOCK) {
                throw new DaoException(applicationMessage(sql), sql);
            }
            throw e;
        }
    }

    // Text of RAISE_APPLICATION_ERROR: the first line of the Oracle message, without "ORA-20006: "
    static String applicationMessage(SQLException e) {
        String message = e.getMessage() == null ? "" : e.getMessage();
        String firstLine = message.lines().findFirst().orElse("").trim();
        int separator = firstLine.indexOf(": ");
        return firstLine.startsWith("ORA-") && separator >= 0 ? firstLine.substring(separator + 2) : firstLine;
    }
}
