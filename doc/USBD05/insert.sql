-- USBD05 - Oracle seed data for testing the relational model.

-- ===== RETAILER AND LOCATIONS =====
INSERT INTO RETAILER_COMPANY (retailer_id, name, tax_number, email, phone)
VALUES (1, 'ShopRobot Test Retailer', '990000001', 'retailer@test.invalid', NULL);

INSERT ALL
  INTO SHOPPING_LOCATION (shopping_location_id, name, address, city, postal_code, active, retailer_id)
    VALUES (1, 'Porto Central Mall', 'Rua de Santa Catarina', 'Porto', '4000-000', 1, 1)
  INTO SHOPPING_LOCATION (shopping_location_id, name, address, city, postal_code, active, retailer_id)
    VALUES (2, 'Gaia Outlet', 'Avenida da Republica', 'Vila Nova de Gaia', '4400-000', 1, 1)
SELECT 1 FROM dual;

INSERT INTO RETAILER_ADMINISTRATOR
(administrator_id, name, email, phone, retailer_id)
VALUES (1, 'Test Administrator', 'admin@test.invalid', NULL, 1);

INSERT ALL
  INTO MAINTENANCE_OPERATOR (operator_id, name, email, phone, shopping_location_id)
    VALUES (1, 'Porto Maintenance', 'maintenance.porto@test.invalid', NULL, 1)
  INTO MAINTENANCE_OPERATOR (operator_id, name, email, phone, shopping_location_id)
    VALUES (2, 'Gaia Maintenance', 'maintenance.gaia@test.invalid', NULL, 2)
SELECT 1 FROM dual;

-- Porto Central Mall levels are -1, 0 and 1. Gaia Outlet has level 0.
INSERT ALL
  INTO SHOPPING_LEVEL (level_id, level_number, name, location_id) VALUES (1, -1, 'Basement', 1)
  INTO SHOPPING_LEVEL (level_id, level_number, name, location_id) VALUES (2, 0, 'Ground floor', 1)
  INTO SHOPPING_LEVEL (level_id, level_number, name, location_id) VALUES (3, 1, 'First floor', 1)
  INTO SHOPPING_LEVEL (level_id, level_number, name, location_id) VALUES (4, 0, 'Ground floor', 2)
SELECT 1 FROM dual;

INSERT ALL
  INTO ELEVATOR (elevator_id, name, shopping_location_id) VALUES (1, 'Porto Central Lift', 1)
  INTO ELEVATOR (elevator_id, name, shopping_location_id) VALUES (2, 'Gaia Lift', 2)
SELECT 1 FROM dual;

-- ===== AREA TYPES AND MERCHANTS =====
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

INSERT ALL
  INTO MERCHANT (merchant_id, name, tax_number, email, phone)
    VALUES (1, 'Test Merchant One', '990000101', 'merchant1@test.invalid', NULL)
  INTO MERCHANT (merchant_id, name, tax_number, email, phone)
    VALUES (2, 'Test Merchant Two', '990000102', 'merchant2@test.invalid', NULL)
  INTO MERCHANT (merchant_id, name, tax_number, email, phone)
    VALUES (3, 'Test Merchant Three', '990000103', 'merchant3@test.invalid', NULL)
SELECT 1 FROM dual;

-- Store names are taken from the selected order rows in orders.csv.
INSERT ALL
  INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (1, 'Casa Peixoto', NULL, 1, 1)
  INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (2, 'Worten', NULL, 1, 1)
  INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (3, 'H'||CHR(38)||'M', NULL, 1, 1)
  INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (4, 'Continente', NULL, 1, 2)
  INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (5, 'FNAC', NULL, 1, 2)
  INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (6, 'Loja Gourmet', NULL, 1, 2)
  INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (7, 'Sport Zone', NULL, 1, 2)
  INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (8, 'Auchan', NULL, 1, 3)
  INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (9, 'Pingo Doce', NULL, 1, 3)
  INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (10, 'Zara', NULL, 1, 3)
  INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (11, 'Celeiro', NULL, 1, 3)
  INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (12, 'Farmacia Central', NULL, 1, 1)
  INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (13, 'Sephora', NULL, 1, 2)
  INTO SHOP (shop_id, name, description, active, merchant_id) VALUES (14, 'Urban Style', NULL, 0, 1)
SELECT 1 FROM dual;

-- Areas/levels are illustrative test fixtures, not fields from the CSV files.
-- Shop areas give Porto Central Mall 0, 3 and 1 shops on levels -1, 0 and 1.
INSERT ALL
  INTO AREA (area_id, name, level_id, elevator_id, area_type_id, shop_id) VALUES (1, 'Porto lift -1', 1, 1, 4, NULL)
  INTO AREA (area_id, name, level_id, elevator_id, area_type_id, shop_id) VALUES (2, 'Porto lift 0', 2, 1, 4, NULL)
  INTO AREA (area_id, name, level_id, elevator_id, area_type_id, shop_id) VALUES (3, 'Porto lift 1', 3, 1, 4, NULL)
  INTO AREA (area_id, name, level_id, elevator_id, area_type_id, shop_id) VALUES (4, 'Gaia parking', 4, 2, 3, NULL)
  INTO AREA (area_id, name, level_id, elevator_id, area_type_id, shop_id) VALUES (5, 'Casa Peixoto', 2, NULL, 1, 1)
  INTO AREA (area_id, name, level_id, elevator_id, area_type_id, shop_id) VALUES (6, 'Worten', 2, NULL, 1, 2)
  INTO AREA (area_id, name, level_id, elevator_id, area_type_id, shop_id) VALUES (7, 'H'||CHR(38)||'M', 2, NULL, 1, 3)
  INTO AREA (area_id, name, level_id, elevator_id, area_type_id, shop_id) VALUES (8, 'Continente', 3, NULL, 1, 4)
SELECT 1 FROM dual;

-- Four illustrative coordinates per area; the CSVs do not contain area geometry.
INSERT ALL
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (1, 1, 1, 41.1800000, -8.6000000)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (2, 1, 2, 41.1801000, -8.6000000)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (3, 1, 3, 41.1801000, -8.6001000)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (4, 1, 4, 41.1800000, -8.6001000)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (5, 2, 1, 41.1810000, -8.6010000)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (6, 2, 2, 41.1811000, -8.6010000)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (7, 2, 3, 41.1811000, -8.6011000)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (8, 2, 4, 41.1810000, -8.6011000)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (9, 3, 1, 41.1820000, -8.6020000)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (10, 3, 2, 41.1821000, -8.6020000)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (11, 3, 3, 41.1821000, -8.6021000)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (12, 3, 4, 41.1820000, -8.6021000)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (13, 4, 1, 41.1830000, -8.6030000)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (14, 4, 2, 41.1831000, -8.6030000)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (15, 4, 3, 41.1831000, -8.6031000)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (16, 4, 4, 41.1830000, -8.6031000)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (17, 5, 1, 41.1840000, -8.6040000)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (18, 5, 2, 41.1841000, -8.6040000)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (19, 5, 3, 41.1841000, -8.6041000)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (20, 5, 4, 41.1840000, -8.6041000)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (21, 6, 1, 41.1850000, -8.6050000)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (22, 6, 2, 41.1851000, -8.6050000)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (23, 6, 3, 41.1851000, -8.6051000)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (24, 6, 4, 41.1850000, -8.6051000)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (25, 7, 1, 41.1860000, -8.6060000)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (26, 7, 2, 41.1861000, -8.6060000)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (27, 7, 3, 41.1861000, -8.6061000)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (28, 7, 4, 41.1860000, -8.6061000)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (29, 8, 1, 41.1870000, -8.6070000)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (30, 8, 2, 41.1871000, -8.6070000)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (31, 8, 3, 41.1871000, -8.6071000)
  INTO VERTEX (vertex_id, area_id, sequence_number, latitude, longitude) VALUES (32, 8, 4, 41.1870000, -8.6071000)
SELECT 1 FROM dual;

-- Products and physical attributes are taken from orders.csv.
-- The same item from different stores is a separate shop product.
INSERT ALL
  INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, shop_id)
    VALUES (1, 'Medicamento refrigerado', NULL, 0, 0.2, 0.3, 1, 1, 1)
  INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, shop_id)
    VALUES (2, 'Livros', NULL, 0, 3.2, 5.0, 0, 1, 2)
  INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, shop_id)
    VALUES (3, 'Cafeteira', NULL, 0, 3.5, 16.0, 0, 1, 3)
  INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, shop_id)
    VALUES (4, 'Conjunto de panelas', NULL, 0, 12.0, 28.0, 0, 1, 4)
  INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, shop_id)
    VALUES (5, 'Mala de viagem', NULL, 0, 5.0, 75.0, 0, 1, 5)
  INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, shop_id)
    VALUES (6, 'Aspirador', NULL, 0, 7.5, 38.0, 0, 1, 6)
  INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, shop_id)
    VALUES (7, 'Casaco', NULL, 0, 1.0, 12.0, 0, 1, 7)
  INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, shop_id)
    VALUES (8, 'Cafeteira', NULL, 0, 3.5, 16.0, 0, 1, 1)
  INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, shop_id)
    VALUES (9, 'Cosmeticos', NULL, 0, 0.6, 2.0, 0, 1, 8)
  INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, shop_id)
    VALUES (10, 'Televisor 55', NULL, 0, 36.0, 280.0, 0, 1, 9)
  INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, shop_id)
    VALUES (11, 'Micro-ondas', NULL, 0, 26.0, 110.0, 0, 1, 10)
  INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, shop_id)
    VALUES (12, 'Mala de viagem', NULL, 0, 10.0, 150.0, 0, 1, 11)
  INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, shop_id)
    VALUES (13, 'Pack de agua', NULL, 0, 18.0, 20.0, 0, 1, 5)
  INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, shop_id)
    VALUES (14, 'Cosmeticos', NULL, 0, 1.2, 4.0, 0, 1, 12)
  INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, shop_id)
    VALUES (15, 'Computador portatil', NULL, 0, 4.4, 10.0, 0, 1, 10)
  INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, shop_id)
    VALUES (16, 'Gelado', NULL, 0, 1.6, 3.2, 1, 0, 12)
  INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, shop_id)
    VALUES (17, 'Iogurtes', NULL, 0, 1.5, 2.4, 1, 1, 10)
  INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, shop_id)
    VALUES (18, 'Iogurtes', NULL, 0, 1.5, 2.4, 1, 1, 13)
  INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, shop_id)
    VALUES (19, 'Candeeiro', NULL, 0, 9.0, 64.0, 0, 1, 7)
  INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, shop_id)
    VALUES (20, 'Cadeira dobravel', NULL, 0, 12.0, 96.0, 0, 1, 8)
  INTO PRODUCT (product_id, name, description, price, weight, volume, refrigerated, available, shop_id)
    VALUES (21, 'Medicamento refrigerado', NULL, 0, 0.4, 0.6, 1, 1, 10)
SELECT 1 FROM dual;

-- Customer identifiers and display names are taken from orders.csv.
INSERT ALL
  INTO CUSTOMER (customer_id, name, email, phone, address) VALUES ('C0050', 'C0050', 'c0050@test.invalid', NULL, NULL)
  INTO CUSTOMER (customer_id, name, email, phone, address) VALUES ('C0139', 'C0139', 'c0139@test.invalid', NULL, NULL)
  INTO CUSTOMER (customer_id, name, email, phone, address) VALUES ('C0018', 'C0018', 'c0018@test.invalid', NULL, NULL)
  INTO CUSTOMER (customer_id, name, email, phone, address) VALUES ('C0063', 'C0063', 'c0063@test.invalid', NULL, NULL)
  INTO CUSTOMER (customer_id, name, email, phone, address) VALUES ('C0177', 'C0177', 'c0177@test.invalid', NULL, NULL)
SELECT 1 FROM dual;

INSERT ALL
  INTO SHOPPING_CART (cart_id, created_at, updated_at, customer_id)
    VALUES (1, TIMESTAMP '2026-10-01 09:00:00', TIMESTAMP '2026-10-01 09:00:00', 'C0050')
  INTO SHOPPING_CART (cart_id, created_at, updated_at, customer_id)
    VALUES (2, TIMESTAMP '2026-10-01 09:05:00', TIMESTAMP '2026-10-01 09:05:00', 'C0139')
  INTO SHOPPING_CART (cart_id, created_at, updated_at, customer_id)
    VALUES (3, TIMESTAMP '2026-10-01 09:10:00', TIMESTAMP '2026-10-01 09:10:00', 'C0018')
  INTO SHOPPING_CART (cart_id, created_at, updated_at, customer_id)
    VALUES (4, TIMESTAMP '2026-10-01 09:15:00', TIMESTAMP '2026-10-01 09:15:00', 'C0063')
SELECT 1 FROM dual;

INSERT ALL
  INTO CART_ITEM (cart_item_id, quantity, cart_id, product_id) VALUES (1, 1, 1, 1)
  INTO CART_ITEM (cart_item_id, quantity, cart_id, product_id) VALUES (2, 1, 1, 2)
  INTO CART_ITEM (cart_item_id, quantity, cart_id, product_id) VALUES (3, 1, 2, 4)
  INTO CART_ITEM (cart_item_id, quantity, cart_id, product_id) VALUES (4, 1, 3, 8)
  INTO CART_ITEM (cart_item_id, quantity, cart_id, product_id) VALUES (5, 1, 4, 10)
SELECT 1 FROM dual;

-- Station coordinates and capacities are loaded into the matching schema columns.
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

-- ===== ORDERS: selected real rows from orders.csv =====
-- Order IDs, customer IDs and delivery times are taken directly from orders.csv.
-- The CSV has no order status or creation time; these values exercise the model.
INSERT ALL
  INTO CUSTOMER_ORDER (order_id, created_at, delivery_time, delivered_at, order_status, area_id, customer_id)
    VALUES ('O00002', TIMESTAMP '2026-10-09 14:30:00', TIMESTAMP '2026-10-09 15:30:00', NULL, 'PENDING', 2, 'C0139')
  INTO CUSTOMER_ORDER (order_id, created_at, delivery_time, delivered_at, order_status, area_id, customer_id)
    VALUES ('O00001', TIMESTAMP '2026-10-06 17:30:00', TIMESTAMP '2026-10-06 18:30:00', NULL, 'ASSIGNED', 2, 'C0050')
  INTO CUSTOMER_ORDER (order_id, created_at, delivery_time, delivered_at, order_status, area_id, customer_id)
    VALUES ('O00003', TIMESTAMP '2026-10-05 17:45:00', TIMESTAMP '2026-10-05 18:45:00', NULL, 'IN_DELIVERY', 2, 'C0018')
  INTO CUSTOMER_ORDER (order_id, created_at, delivery_time, delivered_at, order_status, area_id, customer_id)
    VALUES ('O00004', TIMESTAMP '2026-10-05 16:15:00', TIMESTAMP '2026-10-05 17:15:00', TIMESTAMP '2026-10-05 17:30:00', 'DELIVERED', 2, 'C0063')
  INTO CUSTOMER_ORDER (order_id, created_at, delivery_time, delivered_at, order_status, area_id, customer_id)
    VALUES ('O00005', TIMESTAMP '2026-10-07 16:15:00', TIMESTAMP '2026-10-07 17:15:00', NULL, 'CANCELLED', 2, 'C0177')
SELECT 1 FROM dual;

-- Order O00001 is split using its actual needs_cooling values.
-- The other sub-orders also group items by the CSV cooling flag and remain
-- within their assigned CSV robot capacities.
INSERT ALL
  INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id) VALUES (1, 0, 'O00002', 'R0003')
  INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id) VALUES (2, 1, 'O00001', 'R0008')
  INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id) VALUES (3, 0, 'O00001', 'R0001')
  INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id) VALUES (4, 0, 'O00003', 'R0003')
  INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id) VALUES (5, 1, 'O00004', 'R0009')
  INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id) VALUES (6, 0, 'O00004', 'R0003')
  INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id) VALUES (7, 0, 'O00004', 'R0023')
  INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id) VALUES (8, 1, 'O00005', 'R0020')
  INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id) VALUES (9, 0, 'O00005', 'R0003')
  INTO SUB_ORDER (sub_order_id, refrigerated, order_id, robot_id) VALUES (10, 0, 'O00005', 'R0023')
SELECT 1 FROM dual;

-- unit_price is 0.00 as orders.csv has no price field. Each CSV line is one item.
INSERT ALL
  INTO ORDER_ITEM (order_item_id, quantity, unit_price, sub_order_id, order_id, product_id) VALUES (1, 1, 0, 1, 'O00002', 4)
  INTO ORDER_ITEM (order_item_id, quantity, unit_price, sub_order_id, order_id, product_id) VALUES (2, 1, 0, 1, 'O00002', 5)
  INTO ORDER_ITEM (order_item_id, quantity, unit_price, sub_order_id, order_id, product_id) VALUES (3, 1, 0, 1, 'O00002', 6)
  INTO ORDER_ITEM (order_item_id, quantity, unit_price, sub_order_id, order_id, product_id) VALUES (4, 1, 0, 1, 'O00002', 7)
  INTO ORDER_ITEM (order_item_id, quantity, unit_price, sub_order_id, order_id, product_id) VALUES (5, 1, 0, 2, 'O00001', 1)
  INTO ORDER_ITEM (order_item_id, quantity, unit_price, sub_order_id, order_id, product_id) VALUES (6, 1, 0, 3, 'O00001', 2)
  INTO ORDER_ITEM (order_item_id, quantity, unit_price, sub_order_id, order_id, product_id) VALUES (7, 1, 0, 3, 'O00001', 3)
  INTO ORDER_ITEM (order_item_id, quantity, unit_price, sub_order_id, order_id, product_id) VALUES (8, 1, 0, 4, 'O00003', 8)
  INTO ORDER_ITEM (order_item_id, quantity, unit_price, sub_order_id, order_id, product_id) VALUES (9, 1, 0, 4, 'O00003', 9)
  INTO ORDER_ITEM (order_item_id, quantity, unit_price, sub_order_id, order_id, product_id) VALUES (10, 1, 0, 6, 'O00004', 10)
  INTO ORDER_ITEM (order_item_id, quantity, unit_price, sub_order_id, order_id, product_id) VALUES (11, 1, 0, 7, 'O00004', 11)
  INTO ORDER_ITEM (order_item_id, quantity, unit_price, sub_order_id, order_id, product_id) VALUES (12, 1, 0, 7, 'O00004', 12)
  INTO ORDER_ITEM (order_item_id, quantity, unit_price, sub_order_id, order_id, product_id) VALUES (13, 1, 0, 6, 'O00004', 13)
  INTO ORDER_ITEM (order_item_id, quantity, unit_price, sub_order_id, order_id, product_id) VALUES (14, 1, 0, 6, 'O00004', 14)
  INTO ORDER_ITEM (order_item_id, quantity, unit_price, sub_order_id, order_id, product_id) VALUES (15, 1, 0, 7, 'O00004', 15)
  INTO ORDER_ITEM (order_item_id, quantity, unit_price, sub_order_id, order_id, product_id) VALUES (16, 1, 0, 5, 'O00004', 16)
  INTO ORDER_ITEM (order_item_id, quantity, unit_price, sub_order_id, order_id, product_id) VALUES (17, 1, 0, 5, 'O00004', 17)
  INTO ORDER_ITEM (order_item_id, quantity, unit_price, sub_order_id, order_id, product_id) VALUES (18, 1, 0, 8, 'O00005', 18)
  INTO ORDER_ITEM (order_item_id, quantity, unit_price, sub_order_id, order_id, product_id) VALUES (19, 1, 0, 9, 'O00005', 10)
  INTO ORDER_ITEM (order_item_id, quantity, unit_price, sub_order_id, order_id, product_id) VALUES (20, 1, 0, 10, 'O00005', 11)
  INTO ORDER_ITEM (order_item_id, quantity, unit_price, sub_order_id, order_id, product_id) VALUES (21, 1, 0, 10, 'O00005', 19)
  INTO ORDER_ITEM (order_item_id, quantity, unit_price, sub_order_id, order_id, product_id) VALUES (22, 1, 0, 10, 'O00005', 20)
  INTO ORDER_ITEM (order_item_id, quantity, unit_price, sub_order_id, order_id, product_id) VALUES (23, 1, 0, 8, 'O00005', 21)
SELECT 1 FROM dual;

-- One representative route stop per sub-order; route data is test-only.
INSERT ALL
  INTO STOP (stop_id, sequence_number, estimated_arrival, sub_order_id, area_id) VALUES (1, 1, TIMESTAMP '2026-10-09 15:20:00', 1, 8)
  INTO STOP (stop_id, sequence_number, estimated_arrival, sub_order_id, area_id) VALUES (2, 1, TIMESTAMP '2026-10-06 18:10:00', 2, 5)
  INTO STOP (stop_id, sequence_number, estimated_arrival, sub_order_id, area_id) VALUES (3, 1, TIMESTAMP '2026-10-06 18:15:00', 3, 6)
  INTO STOP (stop_id, sequence_number, estimated_arrival, sub_order_id, area_id) VALUES (4, 1, TIMESTAMP '2026-10-05 18:35:00', 4, 7)
  INTO STOP (stop_id, sequence_number, estimated_arrival, sub_order_id, area_id) VALUES (5, 1, TIMESTAMP '2026-10-05 17:00:00', 5, 5)
  INTO STOP (stop_id, sequence_number, estimated_arrival, sub_order_id, area_id) VALUES (6, 1, TIMESTAMP '2026-10-05 17:05:00', 6, 8)
  INTO STOP (stop_id, sequence_number, estimated_arrival, sub_order_id, area_id) VALUES (7, 1, TIMESTAMP '2026-10-05 17:10:00', 7, 6)
  INTO STOP (stop_id, sequence_number, estimated_arrival, sub_order_id, area_id) VALUES (8, 1, TIMESTAMP '2026-10-07 17:00:00', 8, 5)
  INTO STOP (stop_id, sequence_number, estimated_arrival, sub_order_id, area_id) VALUES (9, 1, TIMESTAMP '2026-10-07 17:05:00', 9, 8)
  INTO STOP (stop_id, sequence_number, estimated_arrival, sub_order_id, area_id) VALUES (10, 1, TIMESTAMP '2026-10-07 17:10:00', 10, 7)
SELECT 1 FROM dual;
