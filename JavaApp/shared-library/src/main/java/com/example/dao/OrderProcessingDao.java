package com.example.dao;

import com.example.delivery.AvailableRobot;
import com.example.delivery.Elevator;
import com.example.delivery.OrderLine;
import com.example.delivery.OrderToProcess;
import com.example.delivery.RobotAssignment;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Data access for the processing of the orders (USLP17). The service depends on this interface,
 * so the rules are tested without a database.
 */
public interface OrderProcessingDao {

    /**
     * The orders in verification and processing (PENDING), ordered by delivery time (AC1).
     *
     * @return the orders, or an empty list (never null)
     * @throws DaoException if they cannot be read
     */
    List<OrderToProcess> findOrdersToProcess();

    /**
     * The lines of an order, with weight, volume, stock and the shop of each product (AC2).
     *
     * @param orderId id of the order
     * @return the lines (never null)
     * @throws DaoException if they cannot be read
     */
    List<OrderLine> findLines(String orderId);

    /**
     * The robots that can be used between two times: READY, with a station, at most 30 kg and 80 l,
     * and with no reservation in the window (D3, D4).
     *
     * @param start start of the window
     * @param end   end of the window
     * @return the robots (never null)
     * @throws DaoException if they cannot be read
     */
    List<AvailableRobot> findFreeRobots(LocalDateTime start, LocalDateTime end);

    /**
     * D3: tells if a robot has no reserved trip that overlaps the window of a planned trip.
     *
     * @param robotId id of the robot
     * @param start   time the robot leaves its station
     * @param end     time the robot is back at its station
     * @return true if the robot is free in the whole window
     * @throws DaoException if it cannot be read
     */
    boolean isRobotFree(String robotId, LocalDateTime start, LocalDateTime end);

    /**
     * The elevators of the mall (D8).
     *
     * @return the elevators (never null)
     * @throws DaoException if they cannot be read
     */
    List<Elevator> findElevators();

    /**
     * Saves a processed order in one transaction: sub-orders, items, stops, reservations,
     * stock taken out and status ASSIGNED (AC7, D3, D12).
     *
     * @param order       the order
     * @param assignments one robot and trip per sub-order
     * @throws DaoException if it cannot be saved; nothing is saved
     */
    void saveProcessed(OrderToProcess order, List<RobotAssignment> assignments);

    /**
     * Cancels an order with the reason (AC8, D13).
     *
     * @param orderId id of the order
     * @param reason  reason told to the customer
     * @throws DaoException if it cannot be saved
     */
    void saveCancelled(String orderId, String reason);
}