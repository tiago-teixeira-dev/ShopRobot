-- Returns the default delivery spot of a customer (USLP13): the place, its level and its point.
-- One row, or no row if the customer has no spot or does not exist.
-- -20002 customer id missing. No COMMIT.
CREATE OR REPLACE FUNCTION fn_get_delivery_spot(p_customer_id IN CUSTOMER.customer_id%TYPE)
RETURN SYS_REFCURSOR
IS
    v_spot SYS_REFCURSOR;
BEGIN
    IF TRIM(p_customer_id) IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'The customer id is required.');
    END IF;

    OPEN v_spot FOR
        SELECT a.area_id,
               a.name,
               l.level_number,
               a.longitude,
               a.latitude
        FROM CUSTOMER cu
                 JOIN AREA a ON a.area_id = cu.delivery_area_id
                 JOIN SHOPPING_LEVEL l ON l.level_id = a.level_id
        WHERE cu.customer_id = p_customer_id;

    RETURN v_spot;
END fn_get_delivery_spot;
/
