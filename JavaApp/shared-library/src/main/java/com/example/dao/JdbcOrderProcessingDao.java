package com.example.dao;

import com.example.delivery.AvailableRobot;
import com.example.delivery.Elevator;
import com.example.delivery.MallPoint;
import com.example.delivery.OrderLine;
import com.example.delivery.OrderToProcess;
import com.example.delivery.PlannedStop;
import com.example.delivery.RobotAssignment;
import com.example.delivery.RouteStop;
import com.example.delivery.SubOrderLoad;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

/**
 * JDBC implementation of {@link OrderProcessingDao}, through the PL/SQL functions of USLP17 (NFR08).
 *
 * <ul>
 *   <li>{@code fn_get_orders_to_process()}, {@code fn_get_order_lines(p_order_id)},
 *       {@code fn_get_free_robots(p_start, p_end)} and {@code fn_get_elevators()} return cursors;</li>
 *   <li>{@code fn_is_robot_free(p_robot_id, p_start, p_end)} returns 1 (free) or 0 (reserved);</li>
 *   <li>{@code fn_create_sub_order(p_order_id, p_robot_id, p_refrigerated, p_start, p_return)} returns the new id
 *       and reserves the robot;</li>
 *   <li>{@code fn_add_sub_order_item(p_sub_order_id, p_order_item_id, p_quantity)} takes the stock out;</li>
 *   <li>{@code fn_add_stop(p_sub_order_id, p_sequence, p_type, p_place, p_level, p_arrival, p_battery)};</li>
 *   <li>{@code fn_set_order_assigned(p_order_id)} and {@code fn_cancel_order(p_order_id, p_reason)}.</li>
 * </ul>
 * Booleans are 0/1 in the database.
 */
public class JdbcOrderProcessingDao extends PlsqlDao implements OrderProcessingDao {

    /**
     * Creates the DAO.
     *
     * @param dataSource the source of database connections
     */
    public JdbcOrderProcessingDao(DataSource dataSource) {
        super(dataSource);
    }

    @Override
    public List<OrderToProcess> findOrdersToProcess() {
        return callForList("fn_get_orders_to_process", rs -> new OrderToProcess(
                rs.getString("order_id"),
                rs.getString("customer_name"),
                rs.getString("customer_email"),
                rs.getTimestamp("created_at").toLocalDateTime(),
                rs.getTimestamp("delivery_time").toLocalDateTime(),
                rs.getString("spot_name"),
                new MallPoint(rs.getDouble("spot_level"), rs.getDouble("spot_longitude"),
                        rs.getDouble("spot_latitude"))));
    }

    @Override
    public List<OrderLine> findLines(String orderId) {
        return callForList("fn_get_order_lines", rs -> new OrderLine(
                        rs.getInt("order_item_id"),
                        rs.getString("product_id"),
                        rs.getString("product_name"),
                        rs.getInt("quantity"),
                        rs.getDouble("weight"),
                        rs.getDouble("volume"),
                        rs.getInt("refrigerated") == 1,
                        rs.getInt("stock"),
                        rs.getString("shop_name"),
                        new MallPoint(rs.getDouble("shop_level"), rs.getDouble("shop_longitude"),
                                rs.getDouble("shop_latitude"))),
                orderId);
    }

    @Override
    public List<AvailableRobot> findFreeRobots(LocalDateTime start, LocalDateTime end) {
        return callForList("fn_get_free_robots", rs -> new AvailableRobot(
                        rs.getString("robot_id"),
                        rs.getDouble("battery"),
                        rs.getDouble("max_weight"),
                        rs.getDouble("max_volume"),
                        rs.getInt("refrigerated") == 1,
                        rs.getString("station_id"),
                        new MallPoint(rs.getDouble("station_level"), rs.getDouble("station_longitude"),
                                rs.getDouble("station_latitude"))),
                Timestamp.valueOf(start), Timestamp.valueOf(end));
    }

    @Override
    public boolean isRobotFree(String robotId, LocalDateTime start, LocalDateTime end) {
        return callForInt("fn_is_robot_free", robotId, Timestamp.valueOf(start), Timestamp.valueOf(end)) == 1;
    }

    @Override
    public List<Elevator> findElevators() {
        return callForList("fn_get_elevators", rs -> new Elevator(
                rs.getString("name"),
                rs.getDouble("longitude"),
                rs.getDouble("latitude")));
    }

    @Override
    public void saveProcessed(OrderToProcess order, List<RobotAssignment> assignments) {
        String description = "Error saving the order " + order.orderId();
        try {
            inTransaction(description, con -> {
                for (RobotAssignment a : assignments) {
                    saveAssignment(con, order.orderId(), a);
                }
                callForInt(con, "fn_set_order_assigned", order.orderId());
            });
        } catch (DaoException e) {
            throw new DaoException(description + ": " + reason(e), e.getCause());
        }
    }

    /**
     * The reason of a database error, to show it to the System Operator: the first line of the message
     * of the cause, without the Oracle code (for example "Place not found on level 0: FNAC").
     *
     * @param e the error of the transaction
     * @return the reason, or "unknown error" when there is no message
     */
    static String reason(DaoException e) {
        Throwable cause = e.getCause() != null ? e.getCause() : e;
        String message = cause.getMessage();
        if (message == null || message.isBlank()) {
            return "unknown error";
        }
        String firstLine = message.lines().findFirst().orElse(message).trim();
        if (firstLine.matches("ORA-\\d{5}: .*")) {
            firstLine = firstLine.substring(11);
        }
        return firstLine;
    }

    /**
     * Saves one sub-order: the sub-order with the robot and the times, its items,
     * and its stops without the station (START and END), each on its level.
     *
     * @param con     connection of the transaction
     * @param orderId id of the order
     * @param a       robot, load and trip of the sub-order
     * @throws SQLException if a call fails
     */
    private void saveAssignment(Connection con, String orderId, RobotAssignment a) throws SQLException {
        int subOrderId = callForInt(con, "fn_create_sub_order", orderId, a.robot().robotId(),
                a.load().refrigerated() ? 1 : 0, Timestamp.valueOf(a.plan().start()),
                Timestamp.valueOf(a.plan().returnTime()));

        for (SubOrderLoad.Item item : a.load().items()) {
            callForInt(con, "fn_add_sub_order_item", subOrderId, item.line().orderItemId(), item.quantity());
        }

        int sequence = 1;
        for (PlannedStop s : a.plan().stops()) {
            String type = stopType(s.stop().type());
            if (type == null) {
                continue;
            }
            callForInt(con, "fn_add_stop", subOrderId, sequence, type, s.stop().name(),
                    s.stop().point().level(), Timestamp.valueOf(s.time()), s.battery());
            sequence++;
        }
    }

    /**
     * Type of a stop in the database (D2): shop, elevator or delivery.
     * The station (START and END) is not saved as a stop.
     *
     * @param type type of the stop in the route
     * @return the type in the database, or null for START and END
     */
    static String stopType(RouteStop.Type type) {
        return switch (type) {
            case SHOP -> "shop";
            case ELEVATOR_IN, ELEVATOR_OUT -> "elevator";
            case DELIVERY -> "delivery";
            case START, END -> null;
        };
    }

    @Override
    public void saveCancelled(String orderId, String reason) {
        callForInt("fn_cancel_order", orderId, reason);
    }
}