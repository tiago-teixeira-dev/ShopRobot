-- Saves one product of the test catalogue of a shop, used by JdbcProductCatalogueDao.saveCatalogue (USLP09).
-- Returns 1 if the product was created with the given price and stock.
-- Returns 0 if the shop already had a product with that name (ignoring case): its weight, volume and
-- cooling are updated and its price and stock are kept (forum, 30/10).
-- A product above 30 kg or 80 l is saved with available = 0, so customers do not see it: the robots carry
-- at most 30 kg and 80 l (forum, 05/11). An update sets it again with the new values. Does not commit.
CREATE OR REPLACE FUNCTION fn_save_product(p_shop_id      IN NUMBER,
                                           p_name         IN VARCHAR2,
                                           p_weight       IN NUMBER,
                                           p_volume       IN NUMBER,
                                           p_refrigerated IN NUMBER,
                                           p_price        IN NUMBER,
                                           p_stock        IN NUMBER)
RETURN NUMBER
IS
    c_max_weight CONSTANT NUMBER := 30;
    c_max_volume CONSTANT NUMBER := 80;
    v_count      NUMBER;
    v_product_id PRODUCT.product_id%TYPE;
    v_available  PRODUCT.available%TYPE;
BEGIN
    IF p_shop_id IS NULL OR TRIM(p_name) IS NULL OR p_weight IS NULL OR p_volume IS NULL
       OR p_refrigerated IS NULL OR p_price IS NULL OR p_stock IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'Every product field is required.');
    END IF;

    IF p_weight <= 0 OR p_volume <= 0 OR p_price < 0 OR p_stock < 0
       OR p_refrigerated NOT IN (0, 1) THEN
        RAISE_APPLICATION_ERROR(-20004, 'Product ' || p_name
            || ': weight and volume must be greater than 0, price and stock not negative, cooling 0 or 1.');
    END IF;

    SELECT COUNT(*) INTO v_count FROM SHOP WHERE shop_id = p_shop_id;
    IF v_count = 0 THEN
        RAISE_APPLICATION_ERROR(-20006, 'The shop ' || p_shop_id || ' does not exist.');
    END IF;

    -- the robots carry at most 30 kg and 80 l: a bigger product is not shown to customers (forum, 05/11)
    IF p_weight > c_max_weight OR p_volume > c_max_volume THEN
        v_available := 0;
    ELSE
        v_available := 1;
    END IF;

    SELECT COUNT(*) INTO v_count
    FROM PRODUCT
    WHERE shop_id = p_shop_id
      AND UPPER(name) = UPPER(TRIM(p_name));

    IF v_count > 0 THEN
        UPDATE PRODUCT
        SET weight = p_weight,
            volume = p_volume,
            refrigerated = p_refrigerated,
            available = v_available
        WHERE shop_id = p_shop_id
          AND UPPER(name) = UPPER(TRIM(p_name));
        RETURN 0;
    END IF;

    SELECT NVL(MAX(product_id), 0) + 1 INTO v_product_id FROM PRODUCT;

    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume,
                         refrigerated, available, stock, shop_id)
    VALUES (v_product_id, TRIM(p_name), NULL, p_price, p_weight, p_volume,
            p_refrigerated, v_available, p_stock, p_shop_id);
    RETURN 1;
END fn_save_product;
/
