-- Saves a place as the default delivery spot of a customer (USLP13); a new spot replaces the old one.
-- The place must exist, have a point and not be an elevator, toilets or the food court
-- (same rule as fn_get_places_by_level).
-- Returns 1. -20002 value missing, -20003 customer not found, -20004 place cannot be a spot. No COMMIT.
CREATE OR REPLACE FUNCTION fn_set_delivery_spot(p_customer_id IN CUSTOMER.customer_id%TYPE,
                                                p_area_id     IN AREA.area_id%TYPE)
RETURN NUMBER
IS
    v_customers NUMBER;
    v_places    NUMBER;
BEGIN
    IF TRIM(p_customer_id) IS NULL OR p_area_id IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'The customer id and the place are required.');
    END IF;

    SELECT COUNT(*) INTO v_customers
    FROM CUSTOMER
    WHERE customer_id = p_customer_id;
    IF v_customers = 0 THEN
        RAISE_APPLICATION_ERROR(-20003, 'Customer not found: ' || p_customer_id);
    END IF;

    SELECT COUNT(*) INTO v_places
    FROM AREA a
             JOIN AREA_TYPE t ON t.area_type_id = a.area_type_id
             JOIN AREA_CATEGORY c ON c.category_id = t.category_id
    WHERE a.area_id = p_area_id
      AND a.latitude IS NOT NULL
      AND a.longitude IS NOT NULL
      AND c.name <> 'elevator'
      AND (c.name <> 'amenity' OR t.name NOT IN ('toilets', 'food_court'));
    IF v_places = 0 THEN
        RAISE_APPLICATION_ERROR(-20004, 'This place cannot be a delivery spot.');
    END IF;

    UPDATE CUSTOMER
    SET delivery_area_id = p_area_id
    WHERE customer_id = p_customer_id;

    RETURN 1;
END fn_set_delivery_spot;
/
