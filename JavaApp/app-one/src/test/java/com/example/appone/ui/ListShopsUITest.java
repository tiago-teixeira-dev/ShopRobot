package com.example.appone.ui;

import com.example.dao.LevelDao;
import com.example.dao.ShopDao;
import com.example.domain.Area;
import com.example.domain.Level;
import com.example.domain.Shop;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests {@link ListShopsUI} using fake DAOs and simulated user input.
 */
class ListShopsUITest {

    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream output;

    private final Level level0 = new Level(0, "Food court");
    private final Level level1 = new Level(1, null);
    private final Area area = new Area(1, null, level0);
    private final Shop zara = new Shop(1, "Zara", "Clothes", true, area);
    private final Shop nike = new Shop(2, "Nike", null, true, area);

    /**
     * Redirects the standard output so the printed text can be checked.
     */
    @BeforeEach
    void captureOutput() {
        output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
    }

    /**
     * Restores the standard output after each test.
     */
    @AfterEach
    void restoreOutput() {
        System.setOut(originalOut);
    }

    /**
     * Runs the screen with the given input and returns everything it printed.
     *
     * @param input    the text the user "types", one answer per line
     * @param levelDao the fake source of levels
     * @param shopDao  the fake source of shops
     * @return the text printed by the screen
     */
    private String run(String input, LevelDao levelDao, ShopDao shopDao) {
        new ListShopsUI(levelDao, shopDao).run(new Scanner(input));
        return output.toString();
    }

    /**
     * Tests that a message is shown when there are no levels.
     */
    @Test
    void showsMessageWhenThereAreNoLevels() {
        String printed = run("", List::of, levelNumber -> List.of());

        assertTrue(printed.contains("No levels available."));
    }

    /**
     * Tests that the levels are listed and the shops of the chosen level are shown.
     */
    @Test
    void listsLevelsAndShowsShopsOfChosenLevel() {
        String printed = run("1\n",
                () -> List.of(level0, level1),
                levelNumber -> levelNumber == 0 ? List.of(zara, nike) : List.of());

        assertTrue(printed.contains("Level 0 - Food court"));
        assertTrue(printed.contains("Level 1"));
        assertTrue(printed.contains("Zara"));
        assertTrue(printed.contains("Nike"));
    }

    /**
     * Tests that a message is shown when the chosen level has no shops.
     */
    @Test
    void showsMessageWhenLevelHasNoShops() {
        String printed = run("2\n",
                () -> List.of(level0, level1),
                levelNumber -> List.of());

        assertTrue(printed.contains("No shops on this level."));
    }

    /**
     * Tests that invalid options are rejected and the user is asked again.
     */
    @Test
    void asksAgainWhenOptionIsInvalid() {
        String printed = run("9\nabc\n1\n",
                () -> List.of(level0),
                levelNumber -> List.of(zara));

        assertTrue(printed.contains("Invalid option! Please try again."));
        assertTrue(printed.contains("Zara"));
    }

    /**
     * Tests that choosing 0 goes back without showing any shops.
     */
    @Test
    void goingBackShowsNoShops() {
        String printed = run("0\n",
                () -> List.of(level0),
                levelNumber -> List.of(zara));

        assertFalse(printed.contains("Shops on"));
        assertFalse(printed.contains("Zara"));
    }
}