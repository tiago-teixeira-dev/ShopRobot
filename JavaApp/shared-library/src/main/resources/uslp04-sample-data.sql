-- USLP04 sample data: simplified version of the relational model (USBD04),
-- used to list the shops until the GeoJSON import (USLP06) is available.
-- Same table and column names as the Oracle model, without foreign keys.

DROP TABLE IF EXISTS AREA;
DROP TABLE IF EXISTS SHOP;
DROP TABLE IF EXISTS SHOPPING_LEVEL;

-- Levels of the shopping location
CREATE TABLE SHOPPING_LEVEL
(
    level_id     INT PRIMARY KEY,
    level_number INT NOT NULL,
    name         VARCHAR(100),
    location_id  INT NOT NULL
);

-- Shops that joined the solution (active = 1 means available in the app)
CREATE TABLE SHOP
(
    shop_id     INT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    active      INT          NOT NULL CHECK (active IN (0, 1)),
    merchant_id INT          NOT NULL
);

-- Areas of a level; an area may belong to a shop or not (e.g. a corridor)
CREATE TABLE AREA
(
    area_id      INT PRIMARY KEY,
    name         VARCHAR(200),
    level_id     INT NOT NULL,
    elevator_id  INT,
    area_type_id INT NOT NULL,
    shop_id      INT
);

-- Levels
INSERT INTO SHOPPING_LEVEL
VALUES (1, 0, 'Food court', 1);
INSERT INTO SHOPPING_LEVEL
VALUES (2, 1, NULL, 1);          -- level without a name
INSERT INTO SHOPPING_LEVEL
VALUES (3, 2, 'Empty level', 1); -- level without shops

-- Shops
INSERT INTO SHOP
VALUES (1, 'Zara', 'Clothes', 1, 1);
INSERT INTO SHOP
VALUES (2, 'Nike', NULL, 1, 1);  -- shop without a description
INSERT INTO SHOP
VALUES (3, 'Fnac', 'Electronics', 1, 1);

-- Areas: Zara and Nike on level 0, Fnac on level 1
INSERT INTO AREA
VALUES (1, 'Area Zara', 1, NULL, 1, 1);
INSERT INTO AREA
VALUES (2, 'Area Nike', 1, NULL, 1, 2);
INSERT INTO AREA
VALUES (3, 'Area Fnac', 2, NULL, 1, 3);
INSERT INTO AREA
VALUES (4, 'Corridor', 2, NULL, 2, NULL); -- area without a shop