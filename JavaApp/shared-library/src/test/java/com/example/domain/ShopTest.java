import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the behaviour of the {@link Shop} class.
 */
class ShopTest {

    private final Level level = new Level(1, "Food court");
    private final Area area = new Area(1, "Shop Area", level);

    /**
     * Tests that a shop correctly stores its values.
     */
    @Test
    void keepsValues() {
        Shop shop = new Shop(1, "Zara", "Clothes", true, area);

        assertEquals(1, shop.getShopId());
        assertEquals("Zara", shop.getName());
        assertEquals("Clothes", shop.getDescription());
        assertTrue(shop.isActive());
        assertSame(area, shop.getArea());
    }

    /**
     * Tests that a shop can have a null description.
     */
    @Test
    void descriptionCanBeNull() {
        Shop shop = new Shop(1, "Zara", null, true, area);

        assertNull(shop.getDescription());
    }

    /**
     * Tests that a null or blank shop name is rejected.
     */git remote set-url origin https://Tiago1260607@github.com/Departamento-de-Engenharia-Informatica/SEM3PI-26-27-2DH04.git
    @Test
    void blankOrNullNameIsRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Shop(1, "  ", null, true, area)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Shop(1, null, null, true, area)
        );
    }

    /**
     * Tests that a null area is rejected.
     */
    @Test
    void nullAreaIsRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Shop(1, "Zara", null, true, null)
        );
    }
}