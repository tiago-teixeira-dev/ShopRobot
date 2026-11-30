package com.example.dao;

import com.example.export.ExportOrder;
import com.example.export.ExportRange;
import com.example.export.ExportRobot;
import com.example.export.ExportStation;
import com.example.export.ExportStop;
import com.example.export.ExportSubOrder;

import java.util.List;

/**
 * Data access for the export of the processed orders (USLP18).
 *
 * <p>Every method reads only the orders processed by USLP17 (status ASSIGNED) whose delivery
 * day is in the range, both days included. The service depends on this interface, so it can be
 * tested without a database.</p>
 */
public interface OrderExportDao {

    /**
     * Finds the processed orders of the range, ordered by delivery time (AC1, AC2).
     *
     * @param range range of delivery dates
     * @return the orders, or an empty list (never null)
     * @throws DaoException if they cannot be read
     */
    List<ExportOrder> findOrders(ExportRange range);

    /**
     * Finds the sub-orders of those orders, ordered by order and sub-order (AC4).
     *
     * @param range range of delivery dates
     * @return the sub-orders, or an empty list (never null)
     * @throws DaoException if they cannot be read
     */
    List<ExportSubOrder> findSubOrders(ExportRange range);

    /**
     * Finds the stops of those sub-orders, ordered by order, sub-order and stop; the delivery is
     * the last stop of each sub-order (AC5).
     *
     * @param range range of delivery dates
     * @return the stops, or an empty list (never null)
     * @throws DaoException if they cannot be read
     */
    List<ExportStop> findStops(ExportRange range);

    /**
     * Finds the current data of the robots of those sub-orders, each one once (AC3, AC6).
     *
     * @param range range of delivery dates
     * @return the robots, or an empty list (never null)
     * @throws DaoException if they cannot be read
     */
    List<ExportRobot> findRobots(ExportRange range);

    /**
     * Finds the stations of those robots, each one once (AC3, AC7).
     *
     * @param range range of delivery dates
     * @return the stations, or an empty list (never null)
     * @throws DaoException if they cannot be read
     */
    List<ExportStation> findStations(ExportRange range);
}