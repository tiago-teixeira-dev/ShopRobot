package com.example.importer;

import com.example.domain.CatalogueProduct;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Acceptance tests of {@link ProductCatalogueReader} (USLP09): the distinct products of one store
 * read from {@code orders.csv}. A product with different values keeps the worst case and gives
 * a warning (client's answer in the forum, 30/10).
 */
@Disabled("USLP09 in progress: enabled with the reader (#137)")
class ProductCatalogueReaderTest {

    private static final double DELTA = 1e-9;

    private static final String HEADER =
            "order_id,customer_id,item_name,store_name,weight_kg,volume_l,needs_cooling,delivery_time\n";

    @TempDir
    Path tempDir;

    private final ProductCatalogueReader reader = new ProductCatalogueReader();

    /** The orders file of the project, found from the module folder or from JavaApp. */
    private static Path realOrdersFile() {
        for (Path candidate : new Path[]{Path.of("..", "data", "orders.csv"), Path.of("data", "orders.csv")}) {
            if (Files.isRegularFile(candidate)) {
                return candidate;
            }
        }
        throw new IllegalStateException("orders.csv not found");
    }

    /** Writes a small orders file with the header and the given lines (the header is line 1). */
    private Path ordersFile(String... lines) throws IOException {
        Path file = tempDir.resolve("orders.csv");
        Files.writeString(file, HEADER + String.join("\n", lines) + "\n");
        return file;
    }

    /** One line of the orders file. Note: the shop comes first here, but after the product in the file. */
    private static String line(String shop, String product, String weight, String volume, String cooling) {
        return "O00001,C0001," + product + "," + shop + "," + weight + "," + volume + "," + cooling
                + ",2026-10-06 18:30";
    }

    /** The product with the given name, or a failed test if it is not in the result. */
    private static CatalogueProduct product(CatalogueReadResult result, String name) {
        return result.products().stream()
                .filter(p -> p.name().equals(name))
                .findFirst()
                .orElseThrow(() -> new AssertionError("product not found: " + name));
    }

    /** The names of the products, in the order of the result. */
    private static List<String> names(CatalogueReadResult result) {
        List<String> names = new ArrayList<>();
        for (CatalogueProduct p : result.products()) {
            names.add(p.name());
        }
        return names;
    }

    @Test
    @DisplayName("AC3/AC4 - the real file gives the 20 products of Worten, with the worst case of each")
    void readsTheWortenCatalogueFromTheRealFile() throws IOException {
        CatalogueReadResult result = reader.read(realOrdersFile(), "Worten");

        assertEquals(20, result.products().size());
        assertTrue(result.errors().isEmpty());
        // Televisor 55 appears with 18 kg / 145 l and 36 kg / 280 l
        CatalogueProduct tv = product(result, "Televisor 55");
        assertEquals(36.0, tv.weight(), DELTA);
        assertEquals(280.0, tv.volume(), DELTA);
        assertFalse(tv.refrigerated());
        // Queijo appears with 0.45 kg / 0.7 l and 0.9 kg / 1.4 l
        CatalogueProduct cheese = product(result, "Queijo");
        assertEquals(0.9, cheese.weight(), DELTA);
        assertEquals(1.4, cheese.volume(), DELTA);
        assertTrue(cheese.refrigerated());
        // 8 of the 20 products of Worten have different values in the file
        assertEquals(8, result.warnings().size(), String.valueOf(result.warnings()));
    }

    @Test
    @DisplayName("AC2 - the shop is found whatever the case and the spaces")
    void findsTheShopWhateverTheCase() throws IOException {
        List<String> expected = names(reader.read(realOrdersFile(), "Worten"));
        assertEquals(20, expected.size());

        assertEquals(expected, names(reader.read(realOrdersFile(), "worten")));
        assertEquals(expected, names(reader.read(realOrdersFile(), "WORTEN")));
        assertEquals(expected, names(reader.read(realOrdersFile(), "  Worten ")));
    }

    @Test
    @DisplayName("AC3 - a product in several lines is imported once, with the highest weight (forum 30/10)")
    void importsARepeatedProductOnce() throws IOException {
        Path file = ordersFile(
                line("Worten", "Livros", "6.4", "10.0", "false"),
                line("Worten", "Livros", "3.2", "5.0", "false"),
                line("Worten", "Livros", "9.6", "15.0", "false"));

        CatalogueReadResult result = reader.read(file, "Worten");

        assertEquals(1, result.products().size());
        assertEquals(9.6, result.products().get(0).weight(), DELTA);
        assertEquals(15.0, result.products().get(0).volume(), DELTA);
    }

    @Test
    @DisplayName("forum 30/10 - worst case: the highest weight and the highest volume, also from different lines")
    void keepsTheHighestWeightAndVolumeEvenFromDifferentLines() throws IOException {
        Path file = ordersFile(
                line("Worten", "Livros", "6.4", "5.0", "false"),
                line("Worten", "Livros", "3.2", "10.0", "false"));

        CatalogueReadResult result = reader.read(file, "Worten");

        assertEquals(1, result.products().size());
        CatalogueProduct books = result.products().get(0);
        assertEquals(6.4, books.weight(), DELTA);
        assertEquals(10.0, books.volume(), DELTA);
    }

    @Test
    @DisplayName("forum 30/10 - a product with different values in the file is shown as a warning")
    void warnsAboutAProductWithDifferentValues() throws IOException {
        Path file = ordersFile(
                line("Worten", "Livros", "3.2", "5.0", "false"),
                line("Worten", "Livros", "6.4", "10.0", "false"),
                line("Worten", "Gelado", "0.8", "1.6", "true"));

        CatalogueReadResult result = reader.read(file, "Worten");

        assertEquals(1, result.warnings().size(), String.valueOf(result.warnings()));
        assertTrue(result.warnings().get(0).contains("Livros"), result.warnings().get(0));
        assertTrue(result.errors().isEmpty(), "a different value is a warning, not an error");
    }

    @Test
    @DisplayName("forum 30/10 - a product repeated with the same values gives no warning")
    void noWarningForRepeatedLinesWithTheSameValues() throws IOException {
        Path file = ordersFile(
                line("Worten", "Livros", "3.2", "5.0", "false"),
                line("Worten", "Livros", "3.2", "5.0", "false"));

        CatalogueReadResult result = reader.read(file, "Worten");

        assertEquals(1, result.products().size());
        assertTrue(result.warnings().isEmpty(), String.valueOf(result.warnings()));
    }

    @Test
    @DisplayName("AC4/forum 30/10 - a product is refrigerated if any of its lines needs cooling, with a warning")
    void refrigeratedIfAnyLineNeedsCooling() throws IOException {
        Path file = ordersFile(
                line("Celeiro", "Artigo sobredimensionado", "110.0", "390.0", "false"),
                line("Celeiro", "Artigo sobredimensionado", "110.0", "390.0", "true"));

        CatalogueReadResult result = reader.read(file, "Celeiro");

        assertEquals(1, result.products().size());
        assertTrue(result.products().get(0).refrigerated());
        assertEquals(1, result.warnings().size());
    }

    @Test
    @DisplayName("A3 - the same name in upper or lower case is the same product")
    void sameProductWhateverTheCase() throws IOException {
        Path file = ordersFile(
                line("Worten", "Livros", "3.2", "5.0", "false"),
                line("Worten", "LIVROS", "3.2", "5.0", "false"));

        assertEquals(1, reader.read(file, "Worten").products().size());
    }

    @Test
    @DisplayName("AC1 - only the lines of the chosen shop are read")
    void ignoresTheLinesOfOtherShops() throws IOException {
        Path file = ordersFile(
                line("Zara", "Casaco", "1.0", "12.0", "false"),
                line("Worten", "Livros", "3.2", "5.0", "false"));

        assertEquals(List.of("Livros"), names(reader.read(file, "Worten")));
    }

    @Test
    @DisplayName("a store that is not in the file gives no products, no problems and no warnings")
    void unknownShopGivesNoProductsAndNoProblems() throws IOException {
        CatalogueReadResult result = reader.read(realOrdersFile(), "Nope");

        assertTrue(result.products().isEmpty());
        assertTrue(result.errors().isEmpty());
        assertTrue(result.warnings().isEmpty());
    }

    @Test
    @DisplayName("D4 - a line with missing columns is reported and the others are read")
    void reportsALineWithMissingColumns() throws IOException {
        Path file = ordersFile(
                line("Worten", "Livros", "3.2", "5.0", "false"),
                "O00002,C0002,Queijo,Worten,0.45,0.7,true",
                line("Worten", "Gelado", "0.8", "1.6", "true"));

        CatalogueReadResult result = reader.read(file, "Worten");

        assertEquals(List.of("Gelado", "Livros"), names(result));
        assertEquals(1, result.errors().size());
        assertTrue(result.errors().get(0).contains("Line 3"), result.errors().get(0));
    }

    @Test
    @DisplayName("D4 - an invalid weight is reported, the product is left out and the others are read")
    void reportsAnInvalidWeight() throws IOException {
        Path file = ordersFile(
                line("Worten", "Livros", "abc", "5.0", "false"),
                line("Worten", "Gelado", "0.8", "1.6", "true"));

        CatalogueReadResult result = reader.read(file, "Worten");

        assertEquals(List.of("Gelado"), names(result));
        assertEquals(1, result.errors().size());
        assertTrue(result.errors().get(0).contains("Line 2"), result.errors().get(0));
    }

    @Test
    @DisplayName("D4 - a volume of zero is reported and the others are read")
    void reportsAZeroVolume() throws IOException {
        Path file = ordersFile(
                line("Worten", "Livros", "3.2", "0", "false"),
                line("Worten", "Gelado", "0.8", "1.6", "true"));

        CatalogueReadResult result = reader.read(file, "Worten");

        assertEquals(List.of("Gelado"), names(result));
        assertEquals(1, result.errors().size());
        assertTrue(result.errors().get(0).contains("Line 2"), result.errors().get(0));
    }

    @Test
    @DisplayName("D4 - a cooling value that is not true or false is reported and the others are read")
    void reportsAnInvalidCooling() throws IOException {
        Path file = ordersFile(
                line("Worten", "Livros", "3.2", "5.0", "maybe"),
                line("Worten", "Gelado", "0.8", "1.6", "true"));

        CatalogueReadResult result = reader.read(file, "Worten");

        assertEquals(List.of("Gelado"), names(result));
        assertEquals(1, result.errors().size());
        assertTrue(result.errors().get(0).contains("Line 2"), result.errors().get(0));
    }

    @Test
    @DisplayName("D5 - the products are sorted by name")
    void sortsTheProductsByName() throws IOException {
        Path file = ordersFile(
                line("Worten", "Queijo", "0.45", "0.7", "true"),
                line("Worten", "Cafeteira", "3.5", "16.0", "false"),
                line("Worten", "Livros", "3.2", "5.0", "false"));

        assertEquals(List.of("Cafeteira", "Livros", "Queijo"), names(reader.read(file, "Worten")));
    }

    @Test
    @DisplayName("a missing file throws an IOException")
    void missingFileThrowsIOException() {
        assertThrows(IOException.class, () -> reader.read(tempDir.resolve("missing.csv"), "Worten"));
    }
}