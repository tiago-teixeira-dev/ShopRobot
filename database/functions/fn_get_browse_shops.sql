-- Returns the active shops the customer can choose, with their lowest level, ordered by name (USLP11).
CREATE OR REPLACE FUNCTION fn_get_browse_shops
RETURN SYS_REFCURSOR
IS
    v_shops SYS_REFCURSOR;
BEGIN
    OPEN v_shops FOR
        SELECT s.shop_id,
               s.name              AS shop_name,
               MIN(l.level_number) AS level_number,
               MIN(a.source_id)    AS source_id
        FROM SHOP s
                 LEFT JOIN AREA a ON a.shop_id = s.shop_id
                 LEFT JOIN SHOPPING_LEVEL l ON l.level_id = a.level_id
        WHERE s.active = 1
        GROUP BY s.shop_id, s.name
        ORDER BY s.name, s.shop_id;

    RETURN v_shops;
END fn_get_browse_shops;
/
