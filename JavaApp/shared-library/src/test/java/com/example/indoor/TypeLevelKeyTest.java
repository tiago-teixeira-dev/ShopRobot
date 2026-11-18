package com.example.indoor;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests of the key of the type tree {@link TypeLevelKey} (USEI07, AC4).
 *
 * <p>Written first (TDD, #171), before the key.</p>
 */
class TypeLevelKeyTest {

    @Test
    @DisplayName("AC4 - the type is trimmed and put in lower case")
    void typeIsTrimmedAndLowerCase() {
        TypeLevelKey key = TypeLevelKey.of("  Clothes ", 1.0);

        assertEquals("clothes", key.type());
        assertEquals(1.0, key.level());
        assertEquals(TypeLevelKey.of("CLOTHES", 1.0), key);
    }

    @Test
    @DisplayName("the keys are ordered by type and then by level")
    void orderIsTypeThenLevel() {
        TypeLevelKey cafeLevel2 = TypeLevelKey.of("cafe", 2.0);
        TypeLevelKey clothesLevelMinus1 = TypeLevelKey.of("clothes", -1.0);
        TypeLevelKey clothesLevel0 = TypeLevelKey.of("clothes", 0.0);
        TypeLevelKey clothesLevelHalf = TypeLevelKey.of("clothes", 0.5);

        assertTrue(cafeLevel2.compareTo(clothesLevelMinus1) < 0);
        assertTrue(clothesLevelMinus1.compareTo(clothesLevel0) < 0);
        assertTrue(clothesLevel0.compareTo(clothesLevelHalf) < 0);
        assertTrue(clothesLevelHalf.compareTo(clothesLevel0) > 0);
        assertEquals(0, clothesLevel0.compareTo(TypeLevelKey.of("Clothes", 0.0)));
    }
}