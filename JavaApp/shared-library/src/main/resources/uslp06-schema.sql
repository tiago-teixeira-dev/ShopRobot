-- USLP06 schema: tables filled by the GeoJSON import of levels and stores.
-- Simplified version of the relational model (USBD04): same table and
-- column names, without foreign keys. Run when the back-office starts.

-- Dropped in reverse order of dependency (child tables first)
DROP TABLE IF EXISTS VERTEX;
DROP TABLE IF EXISTS AREA;
DROP TABLE IF EXISTS AREA_TYPE;
DROP TABLE IF EXISTS AREA_CATEGORY;
DROP TABLE IF EXISTS SHOP;
DROP TABLE IF EXISTS MERCHANT;
DROP TABLE IF EXISTS SHOPPING_LEVEL;

-- Levels of the shopping location (from the "level" property of the file)
CREATE TABLE SHOPPING_LEVEL
(
    level_id     INT PRIMARY KEY,
    level_number INT NOT NULL,
    name         VARCHAR(100),
    location_id  INT NOT NULL
);

-- Owners of the shops. The file has no merchants, so imported shops
-- are linked to the "Unassigned" merchant (id 0) inserted below
CREATE TABLE MERCHANT
(
    merchant_id INT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    tax_number  VARCHAR(20)  NOT NULL UNIQUE,
    email       VARCHAR(150) NOT NULL UNIQUE,
    phone       VARCHAR(20)
);

-- Shops (from the "name" property); imported shops are active (1)
CREATE TABLE SHOP
(
    shop_id     INT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    active      INT          NOT NULL CHECK (active IN (0, 1)),
    merchant_id INT          NOT NULL
);

-- Group of area types (the key of the property, e.g. "shop")
CREATE TABLE AREA_CATEGORY
(
    category_id INT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL UNIQUE
);

-- Kind of area inside a category (the value of "shop", e.g. "clothes")
CREATE TABLE AREA_TYPE
(
    area_type_id INT PRIMARY KEY,
    name         VARCHAR(100) NOT NULL,
    category_id  INT          NOT NULL
);

-- One polygon of the file; a shop can have several areas
CREATE TABLE AREA
(
    area_id      INT PRIMARY KEY,
    name         VARCHAR(200),
    level_id     INT NOT NULL,
    elevator_id  INT,
    area_type_id INT NOT NULL,
    shop_id      INT
);

-- Corners of an area, in order (sequence_number starts at 1).
-- The closing point of the GeoJSON polygon is not stored
CREATE TABLE VERTEX
(
    vertex_id       INT PRIMARY KEY,
    area_id         INT            NOT NULL,
    sequence_number INT            NOT NULL,
    latitude        DECIMAL(10, 7) NOT NULL,
    longitude       DECIMAL(10, 7) NOT NULL
);

-- Placeholder merchant for imported shops, until the real one is assigned.
-- Avoids making SHOP.merchant_id optional in the relational model
INSERT INTO MERCHANT
VALUES (0, 'Unassigned', '000000000', 'unassigned@shoprobot.local', NULL);