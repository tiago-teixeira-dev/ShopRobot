package com.example.apptwo.ui;

import com.example.apptwo.importer.ShoppingImporter;
import com.example.domain.Order;
import com.example.domain.OrderItem;
import com.example.domain.Robot;
import com.example.domain.Station;
import com.example.domain.SystemData;
import com.example.dao.CatalogueSaveResult;
import com.example.dao.ProductCatalogueDao;
import com.example.domain.MallShop;
import com.example.dao.MallPlaceDao;
import com.example.dao.ShoppingImportDao;
import com.example.mallmap.MallPlaceImporter;
import com.example.mallmap.MallPlaceReader;
import com.example.domain.CatalogueProduct;
import com.example.importer.ProductCatalogueImporter;
import com.example.importer.ProductCatalogueReader;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link BackOfficeConsoleUI} (USLP05 - AC1) and its order options (USEI03, USEI04, USEI05).
 */
class BackOfficeConsoleUITest {

    /** Importer that saves nothing, so that these tests need no database (none in the nightly build). */
    private static final ShoppingImporter NO_DATABASE = new ShoppingImporter(new ShoppingImportDao() {
        @Override
        public void saveLevel(int locationId, int levelNumber) {
        }

        @Override
        public void saveShop(int locationId, String shopName, String shopType, int levelNumber,
                             List<double[]> polygon) {
        }
    });

    /**
     * Fake DAO of the product catalogue (app-two has no Mockito). The mall has the two Worten shops
     * of level 0 (ids 1 and 2) and one FNAC (id 3); every product is "saved" as new.
     * No database is needed.
     */
    private static final ProductCatalogueDao FAKE_CATALOGUE_DAO = new ProductCatalogueDao() {
        @Override
        public List<MallShop> findShopsByName(String shopName) {
            if ("Worten".equalsIgnoreCase(shopName)) {
                return List.of(new MallShop(1, "Worten", 0.0, "way/1368168053"),
                        new MallShop(2, "Worten", 0.0, "way/1368388223"));
            }
            if ("FNAC".equalsIgnoreCase(shopName)) {
                return List.of(new MallShop(3, "FNAC", 0.0, "way/1368109300"));
            }
            return List.of();
        }

        @Override
        public CatalogueSaveResult saveCatalogue(int shopId, List<CatalogueProduct> products,
                                                 double price, int stock) {
            return new CatalogueSaveResult(products.size(), 0);
        }
    };

    /** Folder of the small orders files of the USLP09 tests. */
    @TempDir
    Path tempDir;

    /** Clears the flag of option 6, so that one test does not change the others. */
    @AfterEach
    void clearProductsFlag() {
        System.clearProperty(BackOfficeConsoleUI.PRODUCTS_FLAG);
    }

    /** Runs the menu with the given typed lines and returns what was printed. */
    private String run(String typed) {
        return run(typed, new SystemData());
    }

    /** Runs the menu on the given data and returns what was printed. */
    private String run(String typed, SystemData data) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        BackOfficeConsoleUI ui = new BackOfficeConsoleUI(
                new ByteArrayInputStream(typed.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(buffer, true, StandardCharsets.UTF_8),
                NO_DATABASE, data);
        ui.start();
        return buffer.toString(StandardCharsets.UTF_8);
    }

    /** Runs the menu with option 6 available (5-parameter constructor and the fake DAO). */
    private String runWithCatalogue(String typed) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        BackOfficeConsoleUI ui = new BackOfficeConsoleUI(
                new ByteArrayInputStream(typed.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(buffer, true, StandardCharsets.UTF_8),
                NO_DATABASE, new SystemData(),
                new ProductCatalogueImporter(FAKE_CATALOGUE_DAO, new ProductCatalogueReader()));
        ui.start();
        return buffer.toString(StandardCharsets.UTF_8);
    }

    /**
     * Writes a small orders file with two products of Worten and one of Zara.
     * Livros appears twice with different values, so the import shows one warning.
     */
    private Path wortenOrdersFile() throws IOException {
        Path file = tempDir.resolve("orders.csv");
        Files.writeString(file,
                "order_id,customer_id,item_name,store_name,weight_kg,volume_l,needs_cooling,delivery_time\n"
                        + "O00001,C0001,Livros,Worten,3.2,5.0,false,2026-10-06 18:30\n"
                        + "O00004,C0003,Livros,Worten,6.4,10.0,false,2026-10-06 18:30\n"
                        + "O00002,C0001,Queijo,Worten,0.45,0.7,true,2026-10-06 18:30\n"
                        + "O00003,C0002,Casaco,Zara,1.0,12.0,false,2026-10-06 18:30\n");
        return file;
    }

    @Test
    void showsMenuAndExitsWithZero() {
        String output = run("0\n");
        assertTrue(output.contains("=== ShopRobot Back-Office ==="));
        assertTrue(output.contains("Goodbye!"));
    }

    @Test
    void invalidNumberShowsError() {
        assertTrue(run("99\n0\n").contains("Invalid option! Please try again."));
    }

    @Test
    void textShowsError() {
        assertTrue(run("abc\n0\n").contains("Invalid option! Please try again."));
    }

    @Test
    void importIsHiddenWhenFlagIsOff() {
        System.setProperty(BackOfficeConsoleUI.IMPORT_FLAG, "false");
        try {
            assertTrue(run("1\n0\n").contains("This feature is not available yet."));
        } finally {
            System.clearProperty(BackOfficeConsoleUI.IMPORT_FLAG);
        }
    }

    @Test
    void robotImportIsHiddenWhenFlagIsOff() {
        System.setProperty(BackOfficeConsoleUI.ROBOTS_FLAG, "false");
        try {
            String output = run("7\n0\n");
            assertTrue(output.contains("7 - Import the robot fleet (CSV)"));
            assertTrue(output.contains("This feature is not available yet."));
        } finally {
            System.clearProperty(BackOfficeConsoleUI.ROBOTS_FLAG);
        }
    }

    @Test
    @DisplayName("USEI06 - option 8 is hidden when its flag is off")
    void placesAreHiddenWhenFlagIsOff() {
        System.setProperty(BackOfficeConsoleUI.PLACES_FLAG, "false");
        try {
            String output = run("8\n0\n");
            assertTrue(output.contains("8 - Load the map places and search by id (BST)"));
            assertTrue(output.contains("This feature is not available yet."));
        } finally {
            System.clearProperty(BackOfficeConsoleUI.PLACES_FLAG);
        }
    }

    @Test
    @DisplayName("USEI06 - option 8 loads the map and finds a place by id, with no database")
    void option8LoadsTheMapAndFindsAPlace() {
        String output = run("8\n../data/export-norteshopping.geojson\nway/1368168053\n\n0\n");

        assertTrue(output.contains("Loaded 296 place(s)"), output);
        assertTrue(output.contains("Name:       Worten"), output);
        assertTrue(output.contains("Goodbye!"));
    }

    @Test
    @DisplayName("USEI09 - option 9 is hidden when its flag is off")
    void regionSearchIsHiddenWhenFlagIsOff() {
        System.setProperty(BackOfficeConsoleUI.REGION_SEARCH_FLAG, "false");
        try {
            String output = run("9\n0\n");
            assertTrue(output.contains("9 - Find amenities and shops in a 3D region (KD-Tree)"));
            assertTrue(output.contains("This feature is not available yet."));
        } finally {
            System.clearProperty(BackOfficeConsoleUI.REGION_SEARCH_FLAG);
        }
    }

    @Test
    @DisplayName("USEI09 - option 9 uses the tree of option 8 and finds the restaurants of a region, with no database")
    void option9FindsPlacesInARegion() {
        String output = run("8\n../data/export-norteshopping.geojson\n\n"
                + "9\nrestaurant\n-8.6600 41.1750 -10\n-8.6500 41.1850 10\n\n0\n");

        assertTrue(output.contains("establishment point(s)"), output);
        assertTrue(output.contains("place(s) found."), output);
        assertTrue(output.contains("Goodbye!"));
    }

    @Test
    @DisplayName("USEI09 - option 9 before option 8 asks to load the map first")
    void option9WithoutMapAsksToLoadIt() {
        assertTrue(run("9\n0\n").contains("Load the map first (option 8)."));
    }

    @Test
    @DisplayName("USEI07 - option 10 is hidden when its flag is off")
    void searchIsHiddenWhenFlagIsOff() {
        System.setProperty(BackOfficeConsoleUI.SEARCH_FLAG, "false");
        try {
            String output = run("10\n0\n");
            assertTrue(output.contains("10 - Search places by name or type in an id range (BST)"));
            assertTrue(output.contains("This feature is not available yet."));
        } finally {
            System.clearProperty(BackOfficeConsoleUI.SEARCH_FLAG);
        }
    }

    @Test
    @DisplayName("USEI07 - option 10 before option 8 asks to load the map first")
    void option10WithoutMapAsksToLoadIt() {
        assertTrue(run("10\n0\n").contains("Load the map first (option 8)."));
    }

    @Test
    @DisplayName("USEI07 - option 10 uses the tree of option 8 and finds a place by name, with no database")
    void option10SearchesTheLoadedMap() {
        String output = run("8\n../data/export-norteshopping.geojson\n\n"
                + "10\nway/1368109297\nway/1368109297\n1\nO Boticário\n0\n0\n");

        assertTrue(output.contains("1 place(s) selected."), output);
        assertTrue(output.contains("1 place(s) found."), output);
        assertTrue(output.contains("O Boticário"), output);
        assertTrue(output.contains("Goodbye!"));
    }

    @Test
    @DisplayName("USEI10 - option 13 is hidden when its flag is off")
    void nearestIsHiddenWhenFlagIsOff() {
        System.setProperty(BackOfficeConsoleUI.NEAREST_FLAG, "false");
        try {
            String output = run("13\n0\n");
            assertTrue(output.contains("13 - Find the nearest amenity or shop of a type (KD-Tree)"));
            assertTrue(output.contains("This feature is not available yet."));
        } finally {
            System.clearProperty(BackOfficeConsoleUI.NEAREST_FLAG);
        }
    }

    @Test
    @DisplayName("USEI10 - option 13 before option 8 asks to load the map first")
    void option13WithoutMapAsksToLoadIt() {
        assertTrue(run("13\n0\n").contains("Load the map first (option 8)."));
    }

    @Test
    @DisplayName("USEI10 - option 13 uses the places of option 8 and finds the nearest restaurant, with no database")
    void option13FindsTheNearestPlace() {
        String output = run("8\n../data/export-norteshopping.geojson\n\n"
                + "13\nrestaurant\n1\n-8.6555 41.1805 0\n\n0\n");

        assertTrue(output.contains("establishment point(s)"), output);
        assertTrue(output.contains("Nearest: "), output);
        assertTrue(output.contains("Goodbye!"));
    }

    @Test
    void endOfInputStopsTheMenu() {
        // Must return instead of waiting forever when there is no more input.
        assertTrue(run("").contains("Option: "));
    }

    @Test
    void menuShowsTheOrderOptions() {
        String output = run("0\n");
        assertTrue(output.contains("3 - Pending orders queue"));
        assertTrue(output.contains("4 - Assign an order to one robot"));
        assertTrue(output.contains("5 - Split an order across robots"));
    }

    @Test
    void orderOptionsWithoutOrdersSaySo() {
        String output = run("3\n4\n5\n0\n");
        assertEquals(3, output.split("No pending orders\\.", -1).length - 1);
    }

    @Test
    @DisplayName("USEI03 AC3 - an order assigned in option 4 leaves the queue of option 3 and frees its station spot")
    void optionsShareTheQueueAndTheRobots() {
        SystemData data = new SystemData();
        data.getStations().put("S001", new Station("S001", "North", 5, 0.0, 0.0));
        data.getRobots().put("R0001", new Robot("R0001", 60.0, 220.0, false, 95, Robot.READY, "S001"));
        Order order = new Order("O00001", "C0001", LocalDateTime.parse("2026-10-06T10:00"));
        order.addItem(new OrderItem("Item", "Shop", 5.0, 5.0, false));
        data.getOrders().put("O00001", order);

        String output = run("4\n\n\ny\n3\n2\n\n0\n", data);

        assertTrue(output.contains("Order O00001 assigned to robot R0001"));
        assertTrue(output.contains("No pending orders."));
        assertTrue(output.contains("S001 - North | capacity 5 | occupied 0 | free 5"));
    }

    // ---------- USLP09: option 6, import a test product catalogue ----------

    @Test
    @DisplayName("USLP09 AC1 - the menu shows option 6")
    void menuShowsOption6() {
        assertTrue(runWithCatalogue("0\n").contains("6 - Import a test product catalogue"));
    }

    @Test
    @DisplayName("USLP09 AC1/forum 02/11 - two shops with the same name are listed with their level and map id")
    void option6ListsTheShopsWithTheSameName() {
        // Worten, then an invalid choice: back to the menu
        String output = runWithCatalogue("6\nWorten\n9\n0\n");

        assertTrue(output.contains("1 - Worten | level 0 | way/1368168053"), output);
        assertTrue(output.contains("2 - Worten | level 0 | way/1368388223"), output);
        assertTrue(output.contains("Invalid choice."), output);
    }

    @Test
    @DisplayName("USLP09 AC1/AC3 - option 6 imports the products into the chosen shop")
    void option6ImportsTheCatalogue() throws IOException {
        Path file = wortenOrdersFile();

        // shop Worten, the second one (Loja 515), filter Enter = Worten, the file
        String output = runWithCatalogue("6\nWorten\n2\n\n" + file + "\n0\n");

        assertTrue(output.contains("way/1368388223"), output);
        assertTrue(output.contains("2 new, 0 updated"), output);
        assertTrue(output.contains("Livros"), output);
        assertTrue(output.contains("Queijo"), output);
        assertFalse(output.contains("Casaco"), output);
    }

    @Test
    @DisplayName("USLP09 forum 30/10 - the products with different values are shown as warnings")
    void option6ShowsTheWarnings() throws IOException {
        Path file = wortenOrdersFile();

        String output = runWithCatalogue("6\nWorten\n1\n\n" + file + "\n0\n");

        assertTrue(output.contains("Warning:"), output);
        assertTrue(output.contains("Livros"), output);
    }

    @Test
    @DisplayName("USLP09 forum 11/11 - the store of the filter can be another shop than the chosen one")
    void option6FilterCanBeAnotherShop() throws IOException {
        Path file = wortenOrdersFile();

        // FNAC has only one shop, so there is no choice; the filter is Worten
        String output = runWithCatalogue("6\nFNAC\nWorten\n" + file + "\n0\n");

        assertTrue(output.contains("FNAC"), output);
        assertTrue(output.contains("Livros"), output);
        assertFalse(output.contains("Casaco"), output);
    }

    @Test
    @DisplayName("USLP09 forum 30/10 - a store of orders.csv that is not a shop of the mall is ignored")
    void option6StoreNotInTheMallIsIgnored() throws IOException {
        Path file = wortenOrdersFile();

        String output = runWithCatalogue("6\nFNAC\nPingo Doce\n" + file + "\n0\n");

        assertTrue(output.contains("Pingo Doce is not a shop of the mall: its lines are ignored."), output);
    }

    @Test
    @DisplayName("USLP09 - a shop that is not in the database gives Shop not found")
    void option6ShopNotFound() {
        assertTrue(runWithCatalogue("6\nNope\n0\n").contains("Shop not found: Nope"));
    }

    @Test
    @DisplayName("USLP09 - an empty shop name gives a message and goes back to the menu")
    void option6EmptyName() {
        String output = runWithCatalogue("6\n\n0\n");

        assertTrue(output.contains("No shop name given."), output);
        assertTrue(output.contains("Goodbye!"), output);
    }

    @Test
    @DisplayName("USLP09 DoD - option 6 is hidden when the feature flag is off")
    void option6HiddenByTheFlag() {
        System.setProperty(BackOfficeConsoleUI.PRODUCTS_FLAG, "false");

        assertTrue(runWithCatalogue("6\n0\n").contains("This feature is not available yet."));
    }

    @Test
    @DisplayName("USLP09 - without a catalogue importer (4-parameter constructor) option 6 is not available")
    void option6NotAvailableWithoutImporter() {
        assertTrue(run("6\n0\n").contains("This feature is not available yet."));
    }

    @Test
    @DisplayName("USLP07 - the menu shows option 12")
    void menuShowsOption12() {
        assertTrue(run("0\n").contains("12 - Import all shops, crafts, amenities and elevators (GeoJSON)"));
    }

    @Test
    @DisplayName("USLP07 DoD - option 12 is hidden when the feature flag is off")
    void option12HiddenByTheFlag() {
        System.setProperty(BackOfficeConsoleUI.PLACES_IMPORT_FLAG, "false");
        try {
            assertTrue(run("12\n0\n").contains("This feature is not available yet."));
        } finally {
            System.clearProperty(BackOfficeConsoleUI.PLACES_IMPORT_FLAG);
        }
    }

    @Test
    @DisplayName("USLP07 - without a place importer (4-parameter constructor) option 12 is not available")
    void option12NotAvailableWithoutImporter() {
        assertTrue(run("12\n0\n").contains("This feature is not available yet."));
    }

    @Test
    @DisplayName("USLP07 - option 12 imports the map and shows the summary, with a fake DAO and no database")
    void option12ImportsTheMap() {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        MallPlaceDao noDatabase = (locationId, place) -> 1;
        new BackOfficeConsoleUI(
                new ByteArrayInputStream("12\n../data/export-norteshopping.geojson\n0\n".getBytes(StandardCharsets.UTF_8)),
                new PrintStream(buffer, true, StandardCharsets.UTF_8), NO_DATABASE, new SystemData(), null,
                new MallPlaceImporter(noDatabase, new MallPlaceReader())).start();
        String output = buffer.toString(StandardCharsets.UTF_8);

        assertTrue(output.contains("Imported 283 place(s) on 10 level(s)."), output);
        assertTrue(output.contains("Goodbye!"), output);
    }

    @Test
    @Disabled("USLP14 in progress: enabled in #311")
    @DisplayName("USLP14 - the menu shows option 16")
    void menuShowsOption16() {
        assertTrue(run("0\n").contains("16 - Register a robot station"));
    }

    @Test
    @Disabled("USLP14 in progress: enabled in #311")
    @DisplayName("USLP14 DoD - option 16 is hidden when the feature flag is off")
    void option16HiddenByTheFlag() {
        System.setProperty("feature.registerStation", "false");
        try {
            assertTrue(run("16\n0\n").contains("This feature is not available yet."));
        } finally {
            System.clearProperty("feature.registerStation");
        }
    }

    @Test
    @Disabled("USLP14 in progress: enabled in #311")
    @DisplayName("USLP14 - without the station service (4-parameter constructor) option 16 is not available")
    void option16NotAvailableWithoutService() {
        assertTrue(run("16\n0\n").contains("This feature is not available yet."));
    }
}
