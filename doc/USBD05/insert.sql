-- USBD05 - Small test data (Oracle)

-- ===== RETAILER COMPANY =====
INSERT INTO RETAILER_COMPANY
(retailer_id, name, tax_number, email, phone)
VALUES
    (1, 'SONAE', '501234567', 'retailer@example.pt', NULL);

-- ===== SHOPPING LOCATION AND LEVELS =====
INSERT INTO SHOPPING_LOCATION
(shopping_location_id, name, address, city, postal_code, active, retailer_id)
VALUES
    (1, 'Centro Comercial Norteshopping',
     'Rua Sara Afonso', 'Senhora da Hora', '4464-001', 1, 1);

INSERT INTO SHOPPING_LEVEL
(level_id, level_number, name, location_id)
VALUES
    (1, 0, 'Ground floor', 1);

INSERT INTO SHOPPING_LEVEL
(level_id, level_number, name, location_id)
VALUES
    (2, 1, 'First floor', 1);

-- ===== ELEVATOR =====
INSERT INTO ELEVATOR
(elevator_id, name, shopping_location_id)
VALUES
    (1, 'Elevator', 1);

-- ===== AREA CATEGORIES AND TYPES =====
INSERT INTO AREA_CATEGORY (category_id, name)
VALUES (1, 'amenity');

INSERT INTO AREA_CATEGORY (category_id, name)
VALUES (2, 'shop');

INSERT INTO AREA_TYPE (area_type_id, name, category_id)
VALUES (1, 'restaurant', 1);

INSERT INTO AREA_TYPE (area_type_id, name, category_id)
VALUES (2, 'cosmetics', 2);

-- ===== MERCHANTS AND SHOPS =====
INSERT INTO MERCHANT
(merchant_id, name, tax_number, email, phone)
VALUES
    (1, 'McDonald''s', '502000001', 'merchant@example.pt', NULL);

INSERT INTO SHOP
(shop_id, name, description, active, merchant_id)
VALUES
    (1, 'McDonald''s', NULL, 1, 1);

INSERT INTO SHOP
(shop_id, name, description, active, merchant_id)
VALUES
    (2, 'Sephora', NULL, 1, NULL);

-- ===== AREAS =====
INSERT INTO AREA
(area_id, name, level_id, area_type_id, elevator_id, shop_id)
VALUES
    (1, 'McDonald''s', 1, 1, NULL, 1);

INSERT INTO AREA
(area_id, name, level_id, area_type_id, elevator_id, shop_id)
VALUES
    (2, 'Sephora', 2, 2, NULL, 2);

-- ===== ROBOT STATION =====
INSERT INTO ROBOT_STATION
(station_id, name, capacity, level_id)
VALUES
    (1, 'Entrada Norte', 10, 1);

-- ===== ROBOTS =====
INSERT INTO ROBOT
(robot_id, max_volume, max_weight, refrigerated,
 battery_level, robot_state, shopping_location_id, station_id)
VALUES
    (1, 220, 60, 0, 95, 'READY', 1, 1);

INSERT INTO ROBOT
(robot_id, max_volume, max_weight, refrigerated,
 battery_level, robot_state, shopping_location_id, station_id)
VALUES
    (2, 80, 25, 0, 72, 'READY', 1, 1);