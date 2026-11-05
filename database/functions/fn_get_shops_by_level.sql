CREATE OR REPLACE FUNCTION fn_get_shops_by_level(p_level_number IN NUMBER)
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
        ORDER BY s.name;
    RETURN v_shops;
END fn_get_shops_by_level;
/
