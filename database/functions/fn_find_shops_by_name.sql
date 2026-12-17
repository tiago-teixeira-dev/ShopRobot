-- Active shops with the given name, ignoring case and spaces, used by JdbcProductCatalogueDao.findShopsByName (USLP09).
-- One row per shop (two shops can have the same name, forum 30/10 and 02/11) with the level and the map
-- identifier of its first area, ordered by level and identifier.
-- -20002 name missing.
CREATE OR REPLACE FUNCTION fn_find_shops_by_name(p_shop_name IN SHOP.name%TYPE)
RETURN SYS_REFCURSOR
IS
    v_shops SYS_REFCURSOR;
BEGIN
    IF TRIM(p_shop_name) IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'The shop name is required.');
    END IF;

    OPEN v_shops FOR
        SELECT s.shop_id,
               s.name              AS shop_name,
               MIN(l.level_number) AS level_number,
               MIN(a.source_id)    AS source_id
        FROM SHOP s
                 LEFT JOIN AREA a ON a.shop_id = s.shop_id
                 LEFT JOIN SHOPPING_LEVEL l ON l.level_id = a.level_id
        WHERE UPPER(TRIM(s.name)) = UPPER(TRIM(p_shop_name))
          AND s.active = 1
        GROUP BY s.shop_id, s.name
        ORDER BY MIN(l.level_number), MIN(a.source_id), s.shop_id;

    RETURN v_shops;
END fn_find_shops_by_name;
/
