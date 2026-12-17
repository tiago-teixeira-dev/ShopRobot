-- Saves one product of the test catalogue of a shop, used by JdbcProductCatalogueDao.saveCatalogue (USLP09).
-- Returns 1 if the product was created, 0 if the shop already had a product with that name (ignoring case):
-- its weight, volume and cooling are updated, its price and stock are kept (forum 30/10).
-- A product above 30 kg or 80 l is saved with available = 0, the robots cannot carry it (forum 05/11).
-- A product that is already in a cart or an order keeps its weight, volume and cooling (forum 25/11).
-- -20002 value missing; -20004 value out of range; -20006 shop not found;
-- -20007 the product is in a cart or an order and the call changes its weight, volume or cooling. No COMMIT.
CREATE OR REPLACE FUNCTION fn_save_product(p_shop_id      IN PRODUCT.shop_id%TYPE,
                                           p_name         IN PRODUCT.name%TYPE,
                                           p_weight       IN PRODUCT.weight%TYPE,
                                           p_volume       IN PRODUCT.volume%TYPE,
                                           p_refrigerated IN PRODUCT.refrigerated%TYPE,
                                           p_price        IN PRODUCT.price%TYPE,
                                           p_stock        IN PRODUCT.stock%TYPE)
RETURN NUMBER
IS
    c_max_weight CONSTANT NUMBER := 30;
    c_max_volume CONSTANT NUMBER := 80;
    v_shops      NUMBER;
    v_product_id PRODUCT.product_id%TYPE;
    v_available  PRODUCT.available%TYPE;
    v_old_weight PRODUCT.weight%TYPE;
    v_old_volume PRODUCT.volume%TYPE;
    v_old_cold   PRODUCT.refrigerated%TYPE;
    v_used       NUMBER;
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

    -- Lock first, so two saves at the same time cannot create the same product or get the same id
    LOCK TABLE PRODUCT IN EXCLUSIVE MODE;

    SELECT COUNT(*) INTO v_shops
    FROM SHOP
    WHERE shop_id = p_shop_id;
    IF v_shops = 0 THEN
        RAISE_APPLICATION_ERROR(-20006, 'The shop ' || p_shop_id || ' does not exist.');
    END IF;

    -- the robots carry at most 30 kg and 80 l: a bigger product is not shown to customers (forum 05/11)
    v_available := CASE WHEN p_weight > c_max_weight OR p_volume > c_max_volume THEN 0 ELSE 1 END;

    -- a product that is already in a cart or in an order keeps its weight, volume and cooling (forum 25/11)
    SELECT MIN(product_id) INTO v_product_id
    FROM PRODUCT
    WHERE shop_id = p_shop_id
      AND UPPER(name) = UPPER(TRIM(p_name));
    IF v_product_id IS NOT NULL THEN
        SELECT (SELECT COUNT(*) FROM ORDER_ITEM WHERE product_id = v_product_id)
             + (SELECT COUNT(*) FROM CART_ITEM WHERE product_id = v_product_id)
        INTO v_used FROM DUAL;
        IF v_used > 0 THEN
            SELECT weight, volume, refrigerated INTO v_old_weight, v_old_volume, v_old_cold
            FROM PRODUCT WHERE product_id = v_product_id;
            IF v_old_weight <> p_weight OR v_old_volume <> p_volume OR v_old_cold <> p_refrigerated THEN
                RAISE_APPLICATION_ERROR(-20007, 'Product ' || TRIM(p_name)
                    || ' is already in a cart or an order: its weight, volume and cooling cannot change.');
            END IF;
        END IF;
    END IF;

    -- a product with the same name in the shop is updated, its price and stock are kept
    UPDATE PRODUCT
    SET weight       = p_weight,
        volume       = p_volume,
        refrigerated = p_refrigerated,
        available    = v_available
    WHERE shop_id = p_shop_id
      AND UPPER(name) = UPPER(TRIM(p_name));
    IF SQL%ROWCOUNT > 0 THEN
        RETURN 0;
    END IF;

    SELECT NVL(MAX(product_id), 0) + 1 INTO v_product_id
    FROM PRODUCT;

    INSERT INTO PRODUCT (product_id, name, description, price, weight, volume,
                         refrigerated, available, stock, shop_id)
    VALUES (v_product_id, TRIM(p_name), NULL, p_price, p_weight, p_volume,
            p_refrigerated, v_available, p_stock, p_shop_id);

    RETURN 1;
END fn_save_product;
/
