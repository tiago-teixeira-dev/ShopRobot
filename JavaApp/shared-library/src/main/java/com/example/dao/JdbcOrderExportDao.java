package com.example.dao;

import com.example.export.ExportOrder;
import com.example.export.ExportRange;
import com.example.export.ExportRobot;
import com.example.export.ExportStation;
import com.example.export.ExportStop;
import com.example.export.ExportSubOrder;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;

/**
 * JDBC implementation of {@link OrderExportDao}, through the PL/SQL functions
 * {@code fn_get_export_orders}, {@code fn_get_export_sub_orders}, {@code fn_get_export_stops},
 * {@code fn_get_export_robots} and {@code fn_get_export_stations}; each one receives the range
 * as two dates (NFR08, USLP18).
 */
public class JdbcOrderExportDao extends PlsqlDao implements OrderExportDao {

    /**
     * Creates a DAO that gets its connections from the given data source.
     *
     * @param dataSource the source of database connections
     */
    public JdbcOrderExportDao(DataSource dataSource) {
        super(dataSource);
    }

    @Override
    public List<ExportOrder> findOrders(ExportRange range) {
        return callForList("fn_get_export_orders",
                rs -> new ExportOrder(
                        rs.getString("order_id"),
                        rs.getTimestamp("delivery_time").toLocalDateTime(),
                        rs.getString("customer_name"),
                        rs.getInt("robots")),
                Date.valueOf(range.from()), Date.valueOf(range.to()));
    }

    @Override
    public List<ExportSubOrder> findSubOrders(ExportRange range) {
        return callForList("fn_get_export_sub_orders",
                rs -> new ExportSubOrder(
                        rs.getString("order_id"),
                        rs.getInt("sub_order_id"),
                        rs.getTimestamp("start_time").toLocalDateTime(),
                        rs.getTimestamp("delivery_time").toLocalDateTime(),
                        rs.getString("robot_id"),
                        rs.getString("customer_name"),
                        rs.getString("customer_email")),
                Date.valueOf(range.from()), Date.valueOf(range.to()));
    }

    @Override
    public List<ExportStop> findStops(ExportRange range) {
        return callForList("fn_get_export_stops",
                rs -> new ExportStop(
                        rs.getString("order_id"),
                        rs.getInt("sub_order_id"),
                        rs.getInt("stop_order"),
                        rs.getString("location_type"),
                        rs.getString("location_name"),
                        rs.getDouble("level_number"),
                        rs.getDouble("longitude"),
                        rs.getDouble("latitude"),
                        rs.getTimestamp("expected_time").toLocalDateTime()),
                Date.valueOf(range.from()), Date.valueOf(range.to()));
    }

    @Override
    public List<ExportRobot> findRobots(ExportRange range) {
        return callForList("fn_get_export_robots",
                rs -> new ExportRobot(
                        rs.getString("robot_id"),
                        rs.getDouble("battery_level"),
                        rs.getString("robot_state"),
                        rs.getString("station_id"),
                        toDouble(rs.getBigDecimal("level_number")),
                        toDouble(rs.getBigDecimal("longitude")),
                        toDouble(rs.getBigDecimal("latitude")),
                        rs.getDouble("max_weight"),
                        rs.getDouble("max_volume"),
                        rs.getInt("refrigerated") == 1),
                Date.valueOf(range.from()), Date.valueOf(range.to()));
    }

    @Override
    public List<ExportStation> findStations(ExportRange range) {
        return callForList("fn_get_export_stations",
                rs -> new ExportStation(
                        rs.getString("station_id"),
                        rs.getString("name"),
                        rs.getDouble("level_number"),
                        rs.getDouble("longitude"),
                        rs.getDouble("latitude"),
                        rs.getInt("max_capacity")),
                Date.valueOf(range.from()), Date.valueOf(range.to()));
    }

    /**
     * Number that may be null in the database (robot without station, A3).
     *
     * @param value value read with getBigDecimal
     * @return the value as Double, or null
     */
    private static Double toDouble(BigDecimal value) {
        return value == null ? null : value.doubleValue();
    }
}