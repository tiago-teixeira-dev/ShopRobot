-- NFR06 (#208) - Inserts the base data of ShopRobot on Oracle XE.
-- Source: doc/USBD05/insert.sql, plus the merchant 0 needed by the GeoJSON import.
-- Run as SHOPROBOT, after 02-schema.sql: @database/03-base-data.sql

WHENEVER SQLERROR EXIT FAILURE ROLLBACK

-- Placeholder merchant of the shops imported from the GeoJSON (JdbcShoppingImportDao).
INSERT INTO MERCHANT (merchant_id, name, tax_number, email, phone)
VALUES (0, 'Unassigned', '000000000', 'unassigned@shoprobot.local', NULL);

-- Test values: the source files have no retailer, administrator or operator.
INSERT INTO RETAILER_COMPANY (retailer_id, name, tax_number, email, phone)
VALUES (1, 'ShopRobot Test Retailer', '990000001', 'retailer@test.invalid', NULL);

-- NorteShopping: the shopping location of export-norteshopping.geojson (address from its addr:* tags).
INSERT INTO SHOPPING_LOCATION (shopping_location_id, name, address, city, postal_code, active, retailer_id)
VALUES (1, 'NorteShopping', 'Rua Sara Afonso 105-117', 'Senhora da Hora', '4460-841', 1, 1);

INSERT INTO RETAILER_ADMINISTRATOR (administrator_id, name, email, phone, retailer_id)
VALUES (1, 'Test Administrator', 'admin@test.invalid', NULL, 1);

INSERT INTO MAINTENANCE_OPERATOR (operator_id, name, email, phone, shopping_location_id)
VALUES (1, 'NorteShopping Maintenance', 'maintenance.norteshopping@test.invalid', NULL, 1);

-- The three levels with stores in the GeoJSON (the back-office import shows -2, 0 and 1).
INSERT ALL
  INTO SHOPPING_LEVEL (level_id, level_number, name, location_id) VALUES (1, -2, 'Level -2', 1)
  INTO SHOPPING_LEVEL (level_id, level_number, name, location_id) VALUES (2, 0, 'Ground floor', 1)
  INTO SHOPPING_LEVEL (level_id, level_number, name, location_id) VALUES (3, 1, 'First floor', 1)
SELECT 1 FROM dual;

-- Elevator way/1368207251 of the GeoJSON (serves levels -2 to 1).
INSERT INTO ELEVATOR (elevator_id, name, shopping_location_id) VALUES (1, 'NorteShopping Lift', 1);

-- ===== AREA TYPES, MERCHANTS AND SHOPS =====
INSERT ALL
  INTO AREA_CATEGORY (category_id, name) VALUES (1, 'shop')
  INTO AREA_CATEGORY (category_id, name) VALUES (2, 'amenity')
SELECT 1 FROM dual;

INSERT ALL
  INTO AREA_TYPE (area_type_id, name, category_id) VALUES (1, 'shop', 1)
  INTO AREA_TYPE (area_type_id, name, category_id) VALUES (2, 'corridor', 2)
  INTO AREA_TYPE (area_type_id, name, category_id) VALUES (3, 'parking', 2)
  INTO AREA_TYPE (area_type_id, name, category_id) VALUES (4, 'elevator-lobby', 2)
SELECT 1 FROM dual;

-- Test values: the source files have no merchants (every shop needs one in create.sql).
INSERT ALL
  INTO MERCHANT (merchant_id, name, tax_number, email, phone)
    VALUES (1, 'Test Merchant One', '990000101', 'merchant1@test.invalid', NULL)
  INTO MERCHANT (merchant_id, name, tax_number, email, phone)
    VALUES (2, 'Test Merchant Two', '990000102', 'merchant2@test.invalid', NULL)
  INTO MERCHANT (merchant_id, name, tax_number, email, phone)
    VALUES (3, 'Test Merchant Three', '990000103', 'merchant3@test.invalid', NULL)
SELECT 1 FROM dual;

-- Shops of the valid orders; all exist in the GeoJSON (FNAC is 'Fnac' in the GeoJSON).
INSERT ALL
  INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (1, 'Worten', NULL, 1, 1)
  INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (2, 'Continente', NULL, 1, 2)
  INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (3, 'FNAC', NULL, 1, 3)
SELECT 1 FROM dual;

-- Areas from the GeoJSON: the elevator on the three levels and the shops with their real level
INSERT ALL
  INTO AREA (area_id, name, level_id, elevator_id, area_type_id, shop_id, source_id, geometry_type) VALUES (1, 'NorteShopping lift -2', 1, 1, 4, NULL, NULL, 'Polygon')
  INTO AREA (area_id, name, level_id, elevator_id, area_type_id, shop_id, source_id, geometry_type) VALUES (2, 'NorteShopping lift 0', 2, 1, 4, NULL, NULL, 'Polygon')
  INTO AREA (area_id, name, level_id, elevator_id, area_type_id, shop_id, source_id, geometry_type) VALUES (3, 'NorteShopping lift 1', 3, 1, 4, NULL, NULL, 'Polygon')
  INTO AREA (area_id, name, level_id, elevator_id, area_type_id, shop_id, source_id, geometry_type) VALUES (4, 'Worten', 2, NULL, 1, 1, 'way/1368168053', 'Polygon')
  INTO AREA (area_id, name, level_id, elevator_id, area_type_id, shop_id, source_id, geometry_type) VALUES (5, 'Continente', 2, NULL, 1, 2, 'way/1368388221', 'Polygon')
  INTO AREA (area_id, name, level_id, elevator_id, area_type_id, shop_id, source_id, geometry_type) VALUES (6, 'FNAC', 2, NULL, 1, 3, 'way/1368109332', 'Polygon')
SELECT 1 FROM dual;

-- First four points of each real GeoJSON outline (elevator way/1368207251 for the lift areas).
INSERT ALL
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (1, 1, 1, 41.1810833, -8.6557724)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (2, 1, 2, 41.1810707, -8.6557695)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (3, 1, 3, 41.1810590, -8.6557668)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (4, 1, 4, 41.1810630, -8.6557360)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (5, 2, 1, 41.1810833, -8.6557724)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (6, 2, 2, 41.1810707, -8.6557695)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (7, 2, 3, 41.1810590, -8.6557668)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (8, 2, 4, 41.1810630, -8.6557360)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (9, 3, 1, 41.1810833, -8.6557724)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (10, 3, 2, 41.1810707, -8.6557695)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (11, 3, 3, 41.1810590, -8.6557668)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (12, 3, 4, 41.1810630, -8.6557360)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (13, 4, 1, 41.1799314, -8.6543577)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (14, 4, 2, 41.1798402, -8.6543369)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (15, 4, 3, 41.1798530, -8.6542376)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (16, 4, 4, 41.1802406, -8.6543266)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (17, 5, 1, 41.1831706, -8.6583804)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (18, 5, 2, 41.1830647, -8.6585320)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (19, 5, 3, 41.1827909, -8.6589241)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (20, 5, 4, 41.1818317, -8.6577414)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (21, 6, 1, 41.1814427, -8.6552033)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (22, 6, 2, 41.1813669, -8.6551858)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (23, 6, 3, 41.1813741, -8.6551296)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (24, 6, 4, 41.1812984, -8.6551126)
SELECT 1 FROM dual;

-- Name, shop, weight, volume and cooling from orders.csv (price and availability are not in the CSV):
INSERT ALL
  INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, shop_id)
    VALUES (1, 'Televisor 55', NULL, 0, 18.0, 145.0, 0, 1, 1)
  INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, shop_id)
    VALUES (2, 'Pack de agua', NULL, 0, 9.0, 10.0, 0, 1, 2)
  INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, shop_id)
    VALUES (3, 'Cafeteira', NULL, 0, 3.5, 16.0, 0, 1, 1)
  INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, shop_id)
    VALUES (4, 'Cafeteira', NULL, 0, 3.5, 16.0, 0, 1, 3)
  INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, shop_id)
    VALUES (5, 'Mala de viagem', NULL, 0, 5.0, 75.0, 0, 0, 2)
SELECT 1 FROM dual;

-- Customer ids from orders.csv (the CSV has no names or contacts: test values).
INSERT ALL
  INTO CUSTOMER (customer_id, name, email, phone, address) VALUES ('C0102', 'C0102', 'c0102@test.invalid', NULL, NULL)
  INTO CUSTOMER (customer_id, name, email, phone, address) VALUES ('C0175', 'C0175', 'c0175@test.invalid', NULL, NULL)
  INTO CUSTOMER (customer_id, name, email, phone, address) VALUES ('C0154', 'C0154', 'c0154@test.invalid', NULL, NULL)
  INTO CUSTOMER (customer_id, name, email, phone, address) VALUES ('C0096', 'C0096', 'c0096@test.invalid', NULL, NULL)
SELECT 1 FROM dual;

-- Test values: carts are not in the source files. Each cart holds products of the customer's order;
INSERT ALL
  INTO SHOPPING_CART (cart_id, created_at, updated_at, customer_id)
    VALUES (1, TIMESTAMP '2026-10-01 09:00:00', TIMESTAMP '2026-10-01 09:00:00', 'C0102')
  INTO SHOPPING_CART (cart_id, created_at, updated_at, customer_id)
    VALUES (2, TIMESTAMP '2026-10-01 09:05:00', TIMESTAMP '2026-10-01 09:05:00', 'C0175')
  INTO SHOPPING_CART (cart_id, created_at, updated_at, customer_id)
    VALUES (3, TIMESTAMP '2026-10-01 09:10:00', TIMESTAMP '2026-10-01 09:10:00', 'C0154')
SELECT 1 FROM dual;

INSERT ALL
  INTO CART_ITEM (cart_item_id, quantity, cart_id, product_id) VALUES (1, 1, 1, 1)
  INTO CART_ITEM (cart_item_id, quantity, cart_id, product_id) VALUES (2, 1, 2, 2)
  INTO CART_ITEM (cart_item_id, quantity, cart_id, product_id) VALUES (3, 1, 3, 3)
SELECT 1 FROM dual;

-- level_id is not in the CSV: S001-S003 on the ground floor, S004-S006 on the first floor.
INSERT ALL
  INTO ROBOT_STATION (station_id, name, max_capacity, level_id, pos_x, pos_y) VALUES ('S001', 'Entrada Norte', 10, 2, 142.62, 614.63)
  INTO ROBOT_STATION (station_id, name, max_capacity, level_id, pos_x, pos_y) VALUES ('S002', 'Entrada Sul', 12, 2, 352.77, 651.99)
  INTO ROBOT_STATION (station_id, name, max_capacity, level_id, pos_x, pos_y) VALUES ('S003', 'Praca Central', 10, 2, 40.3, 497.02)
  INTO ROBOT_STATION (station_id, name, max_capacity, level_id, pos_x, pos_y) VALUES ('S004', 'Zona Restauracao', 12, 3, 865.07, 558.99)
  INTO ROBOT_STATION (station_id, name, max_capacity, level_id, pos_x, pos_y) VALUES ('S005', 'Cinema', 12, 3, 139.44, 143.83)
  INTO ROBOT_STATION (station_id, name, max_capacity, level_id, pos_x, pos_y) VALUES ('S006', 'Hipermercado', 12, 3, 826.57, 269.72)
SELECT 1 FROM dual;

INSERT ALL
  INTO ROBOT (robot_id, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id) VALUES ('R0001', 220, 60, 0, 95, 'READY', 'S004')
  INTO ROBOT (robot_id, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id) VALUES ('R0002', 80, 25, 0, 72, 'READY', 'S005')
  INTO ROBOT (robot_id, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id) VALUES ('R0003', 320, 80, 0, 78, 'READY', 'S001')
  INTO ROBOT (robot_id, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id) VALUES ('R0004', 140, 40, 1, 43, 'MAINTENANCE', 'S002')
  INTO ROBOT (robot_id, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id) VALUES ('R0005', 220, 60, 0, 56, 'READY', 'S006')
  INTO ROBOT (robot_id, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id) VALUES ('R0006', 320, 80, 0, 66, 'READY', 'S001')
  INTO ROBOT (robot_id, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id) VALUES ('R0007', 80, 25, 1, 47, 'CHARGING', 'S005')
  INTO ROBOT (robot_id, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id) VALUES ('R0008', 220, 60, 1, 87, 'READY', 'S003')
  INTO ROBOT (robot_id, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id) VALUES ('R0009', 220, 60, 1, 50, 'READY', 'S002')
  INTO ROBOT (robot_id, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id) VALUES ('R0010', 80, 25, 1, 44, 'BUSY', 'S001')
  INTO ROBOT (robot_id, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id) VALUES ('R0011', 220, 60, 1, 18, 'CHARGING', 'S002')
  INTO ROBOT (robot_id, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id) VALUES ('R0012', 220, 60, 0, 84, 'READY', 'S003')
  INTO ROBOT (robot_id, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id) VALUES ('R0013', 80, 25, 0, 78, 'READY', 'S003')
  INTO ROBOT (robot_id, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id) VALUES ('R0014', 80, 25, 0, 45, 'MAINTENANCE', 'S005')
  INTO ROBOT (robot_id, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id) VALUES ('R0015', 140, 40, 0, 32, 'CHARGING', 'S004')
  INTO ROBOT (robot_id, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id) VALUES ('R0016', 320, 80, 0, 16, 'BUSY', 'S003')
  INTO ROBOT (robot_id, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id) VALUES ('R0017', 220, 60, 0, 20, 'MAINTENANCE', 'S006')
  INTO ROBOT (robot_id, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id) VALUES ('R0018', 140, 40, 0, 100, 'READY', 'S001')
  INTO ROBOT (robot_id, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id) VALUES ('R0019', 80, 25, 0, 91, 'CHARGING', 'S005')
  INTO ROBOT (robot_id, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id) VALUES ('R0020', 220, 60, 1, 61, 'READY', 'S006')
  INTO ROBOT (robot_id, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id) VALUES ('R0021', 140, 40, 0, 22, 'CHARGING', 'S005')
  INTO ROBOT (robot_id, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id) VALUES ('R0022', 140, 40, 1, 42, 'CHARGING', 'S006')
  INTO ROBOT (robot_id, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id) VALUES ('R0023', 320, 80, 0, 67, 'READY', 'S003')
  INTO ROBOT (robot_id, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id) VALUES ('R0024', 220, 60, 1, 65, 'CHARGING', 'S004')
  INTO ROBOT (robot_id, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id) VALUES ('R0025', 220, 60, 0, 68, 'READY', 'S006')
  INTO ROBOT (robot_id, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id) VALUES ('R0026', 220, 60, 0, 60, 'READY', 'S002')
  INTO ROBOT (robot_id, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id) VALUES ('R0027', 320, 80, 0, 73, 'READY', 'S005')
  INTO ROBOT (robot_id, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id) VALUES ('R0028', 220, 60, 1, 93, 'READY', 'S006')
  INTO ROBOT (robot_id, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id) VALUES ('R0029', 80, 25, 0, 82, 'CHARGING', 'S001')
  INTO ROBOT (robot_id, max_volume, max_weight, refrigerated, battery_level, robot_state, station_id) VALUES ('R0030', 320, 80, 0, 27, 'CHARGING', 'S005')
SELECT 1 FROM dual;

-- Test movements; movement events are not present in the CSV files.
INSERT ALL
  INTO STATION_MOVEMENT (movement_id, movement_type, scheduled_time, actual_time, robot_id, station_id)
    VALUES (1, 'ENTRY', TIMESTAMP '2026-10-18 08:00:00', TIMESTAMP '2026-10-18 08:02:00', 'R0001', 'S004')
  INTO STATION_MOVEMENT (movement_id, movement_type, scheduled_time, actual_time, robot_id, station_id)
    VALUES (2, 'EXIT', TIMESTAMP '2026-10-18 09:00:00', TIMESTAMP '2026-10-18 09:01:00', 'R0002', 'S005')
  INTO STATION_MOVEMENT (movement_id, movement_type, scheduled_time, actual_time, robot_id, station_id)
    VALUES (3, 'ENTRY', TIMESTAMP '2026-10-20 08:00:00', NULL, 'R0003', 'S001')
  INTO STATION_MOVEMENT (movement_id, movement_type, scheduled_time, actual_time, robot_id, station_id)
    VALUES (4, 'EXIT', TIMESTAMP '2026-10-20 09:00:00', NULL, 'R0004', 'S002')
SELECT 1 FROM dual;


-- Order id, customer id and delivery time from orders.csv. Status, creation time
INSERT ALL
  INTO CUSTOMER_ORDER (order_id, created_at, delivery_time, delivered_at, order_status, area_id, customer_id)
    VALUES ('O00069', TIMESTAMP '2026-10-12 09:15:00', TIMESTAMP '2026-10-12 10:15:00', NULL, 'PENDING', 2, 'C0102')
  INTO CUSTOMER_ORDER (order_id, created_at, delivery_time, delivered_at, order_status, area_id, customer_id)
    VALUES ('O00080', TIMESTAMP '2026-10-07 10:00:00', TIMESTAMP '2026-10-07 11:00:00', NULL, 'ASSIGNED', 2, 'C0175')
  INTO CUSTOMER_ORDER (order_id, created_at, delivery_time, delivered_at, order_status, area_id, customer_id)
    VALUES ('O00108', TIMESTAMP '2026-10-07 18:00:00', TIMESTAMP '2026-10-07 19:00:00', NULL, 'IN_DELIVERY', 2, 'C0154')
  INTO CUSTOMER_ORDER (order_id, created_at, delivery_time, delivered_at, order_status, area_id, customer_id)
    VALUES ('O00039', TIMESTAMP '2026-10-05 16:45:00', TIMESTAMP '2026-10-05 17:45:00', TIMESTAMP '2026-10-05 17:35:00', 'DELIVERED', 2, 'C0096')
  INTO CUSTOMER_ORDER (order_id, created_at, delivery_time, delivered_at, order_status, area_id, customer_id)
    VALUES ('O00124', TIMESTAMP '2026-10-17 16:30:00', TIMESTAMP '2026-10-17 17:30:00', NULL, 'CANCELLED', 2, 'C0102')
SELECT 1 FROM dual;

-- One sub-order per order (no valid order has refrigerated items). Each sub-order fits its robot;
-- the order in delivery uses a BUSY robot of robots.csv; the pending and the cancelled orders have no robot.
INSERT ALL
  INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id) VALUES (1, 0, 'O00069', NULL)
  INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id) VALUES (2, 0, 'O00080', 'R0001')
  INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id) VALUES (3, 0, 'O00108', 'R0016')
  INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id) VALUES (4, 0, 'O00039', 'R0003')
  INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id) VALUES (5, 0, 'O00124', NULL)
SELECT 1 FROM dual;

-- One row per CSV line (quantity 1; unit_price 0 because orders.csv has no price).
INSERT ALL
  INTO ORDER_ITEM (order_item_id, quantity, unit_price, sub_order_id, order_id, product_id) VALUES (1, 1, 0, 1, 'O00069', 1)
  INTO ORDER_ITEM (order_item_id, quantity, unit_price, sub_order_id, order_id, product_id) VALUES (2, 1, 0, 2, 'O00080', 2)
  INTO ORDER_ITEM (order_item_id, quantity, unit_price, sub_order_id, order_id, product_id) VALUES (3, 1, 0, 3, 'O00108', 3)
  INTO ORDER_ITEM (order_item_id, quantity, unit_price, sub_order_id, order_id, product_id) VALUES (4, 1, 0, 4, 'O00039', 4)
  INTO ORDER_ITEM (order_item_id, quantity, unit_price, sub_order_id, order_id, product_id) VALUES (5, 1, 0, 5, 'O00124', 5)
SELECT 1 FROM dual;

-- Route stops (test values): the area of the shop of each sub-order with a robot.
INSERT ALL
  INTO STOP (stop_id, sequence_number, estimated_arrival, sub_order_id, area_id) VALUES (1, 1, TIMESTAMP '2026-10-07 10:30:00', 2, 5)
  INTO STOP (stop_id, sequence_number, estimated_arrival, sub_order_id, area_id) VALUES (2, 1, TIMESTAMP '2026-10-07 18:30:00', 3, 4)
  INTO STOP (stop_id, sequence_number, estimated_arrival, sub_order_id, area_id) VALUES (3, 1, TIMESTAMP '2026-10-05 17:15:00', 4, 6)
SELECT 1 FROM dual;

COMMIT;
