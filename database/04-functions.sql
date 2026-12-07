WHENEVER SQLERROR EXIT FAILURE ROLLBACK

@database/functions/fn_get_levels.sql
@database/functions/fn_get_shops_by_level.sql
@database/functions/fn_import_level.sql
@database/functions/fn_import_shop_area.sql
@database/functions/fn_add_vertex.sql
@database/functions/fn_import_place.sql
@database/functions/fn_import_robot.sql
@database/functions/fn_get_fleet_robots.sql
@database/functions/fn_find_customer_by_email.sql
@database/functions/fn_register_customer.sql
@database/functions/fn_find_shops_by_name.sql
@database/functions/fn_save_product.sql
@database/functions/fn_get_browse_shops.sql
@database/functions/fn_count_products.sql
@database/functions/fn_find_products.sql
@database/functions/fn_get_product.sql
@database/functions/fn_add_to_cart.sql
@database/functions/fn_get_cart_lines.sql
@database/functions/fn_get_cart_totals.sql
@database/functions/fn_get_cart_shop_levels.sql
@database/functions/fn_remove_cart_item.sql
@database/functions/fn_empty_cart.sql
@database/functions/fn_get_places_by_level.sql
@database/functions/fn_get_delivery_spot.sql
@database/functions/fn_set_delivery_spot.sql
@database/functions/fn_get_stock_problems.sql
@database/functions/fn_count_free_robots.sql
@database/functions/fn_create_order.sql
@database/functions/fn_get_orders_to_process.sql
@database/functions/fn_get_order_lines.sql
@database/functions/fn_get_elevators.sql
@database/functions/fn_create_sub_order.sql
@database/functions/fn_add_sub_order_item.sql
@database/functions/fn_add_stop.sql
@database/functions/fn_set_order_assigned.sql
@database/functions/fn_cancel_order.sql
@database/functions/fn_get_robot_stations.sql
@database/functions/fn_save_robot_station.sql
@database/functions/fn_get_free_robots.sql
@database/functions/fn_is_robot_free.sql
@database/functions/fn_get_export_orders.sql
@database/functions/fn_get_export_sub_orders.sql
@database/functions/fn_get_export_stops.sql
@database/functions/fn_get_export_robots.sql
@database/functions/fn_get_export_stations.sql

SHOW ERRORS

WHENEVER SQLERROR CONTINUE