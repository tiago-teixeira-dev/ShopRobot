-- Lists the places of a level that can be a delivery spot (USLP13) or the place of a robot station (USLP14).
-- Only places imported from the map file with a point (USLP07); elevators, toilets and the food court are left out.
-- Ordered by name, then area id (two places may have the same name).
-- -20002 level missing. No COMMIT.
CREATE OR REPLACE FUNCTION fn_get_places_by_level(p_level_number IN SHOPPING_LEVEL.level_number%TYPE)
RETURN SYS_REFCURSOR
IS
    v_places SYS_REFCURSOR;
BEGIN
    IF p_level_number IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'The level number is required.');
    END IF;

    OPEN v_places FOR
        SELECT a.area_id,
               a.name,
               c.name AS category,
               t.name AS type,
               l.level_number,
               a.longitude,
               a.latitude
        FROM AREA a
                 JOIN SHOPPING_LEVEL l ON l.level_id = a.level_id
                 JOIN AREA_TYPE t ON t.area_type_id = a.area_type_id
                 JOIN AREA_CATEGORY c ON c.category_id = t.category_id
        WHERE l.level_number = p_level_number
          AND a.latitude IS NOT NULL
          AND a.longitude IS NOT NULL
          AND c.name <> 'elevator'
          AND (c.name <> 'amenity' OR t.name NOT IN ('toilets', 'food_court'))
        ORDER BY a.name, a.area_id;

    RETURN v_places;
END fn_get_places_by_level;
/
