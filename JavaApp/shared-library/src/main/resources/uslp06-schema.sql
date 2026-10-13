DROP TABLE IF EXISTS VERTEX;
DROP TABLE IF EXISTS AREA;
DROP TABLE IF EXISTS AREA_TYPE;
DROP TABLE IF EXISTS AREA_CATEGORY;
DROP TABLE IF EXISTS SHOP;
DROP TABLE IF EXISTS MERCHANT;
DROP TABLE IF EXISTS SHOPPING_LEVEL;

CREATE TABLE SHOPPING_LEVEL
(
    level_id     INT PRIMARY KEY,
    level_number INT NOT NULL,
    name         VARCHAR(100),
    location_id  INT NOT NULL
);

CREATE TABLE MERCHANT
(
    merchant_id INT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    tax_number  VARCHAR(20)  NOT NULL UNIQUE,
    email       VARCHAR(150) NOT NULL UNIQUE,
    phone       VARCHAR(20)
);

CREATE TABLE SHOP
(
    shop_id     INT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    active      INT          NOT NULL CHECK (active IN (0, 1)),
    merchant_id INT          NOT NULL
);

CREATE TABLE AREA_CATEGORY
(
    category_id INT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE AREA_TYPE
(
    area_type_id INT PRIMARY KEY,
    name         VARCHAR(100) NOT NULL,
    category_id  INT          NOT NULL
);

CREATE TABLE AREA
(
    area_id      INT PRIMARY KEY,
    name         VARCHAR(200),
    level_id     INT NOT NULL,
    elevator_id  INT,
    area_type_id INT NOT NULL,
    shop_id      INT
);

CREATE TABLE VERTEX
(
    vertex_id       INT PRIMARY KEY,
    area_id         INT            NOT NULL,
    sequence_number INT            NOT NULL,
    latitude        DECIMAL(10, 7) NOT NULL,
    longitude       DECIMAL(10, 7) NOT NULL
);

INSERT INTO MERCHANT
VALUES (0, 'Unassigned', '000000000', 'unassigned@shoprobot.local', NULL);