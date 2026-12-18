-- Active shops of a level, used by the Customer to choose a shop (USLP04).
-- One row per shop: a shop with several areas on the level is listed once, with its first area
-- (the lowest area_id, bug #248). Ordered by shop name. -20002 level missing.
CREATE OR REPLACE FUNCTION fn_get_shops_by_level(p_level_number IN SHOPPING_LEVEL.level_number%TYPE)
RETURN SYS_REFCURSOR
IS
    v_shops SYS_REFCURSOR;
BEGIN
    IF p_level_number IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'The level number is required.');
    END IF;

    OPEN v_shops FOR
        SELECT s.shop_id,
               s.name        AS shop_name,
               s.description,
               s.active,
               a.area_id,
               a.name        AS area_name,
               l.level_number,
               l.name        AS level_name
        FROM SHOPPING_LEVEL l
        JOIN AREA a ON a.level_id = l.level_id
        JOIN SHOP s ON s.shop_id = a.shop_id
        WHERE l.level_number = p_level_number
          AND s.active = 1
          AND a.area_id = (SELECT MIN(a2.area_id)
                           FROM AREA a2
                           WHERE a2.shop_id = a.shop_id
                             AND a2.level_id = a.level_id)
        ORDER BY s.name;

    RETURN v_shops;
END fn_get_shops_by_level;
/
