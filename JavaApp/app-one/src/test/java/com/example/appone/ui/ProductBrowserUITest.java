package com.example.appone.ui;

import com.example.dao.DaoException;
import com.example.dao.ProductDao;
import com.example.domain.Customer;
import com.example.domain.MallShop;
import com.example.domain.ProductDetails;
import com.example.domain.ProductSummary;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Acceptance tests of USLP11, disabled until the screen is done (#151, #152). */
class ProductBrowserUITest {

    /** DAO in memory: shop FNAC (id 1) with three products. */
    private static class FakeProductDao implements ProductDao {

        private final List<ProductDetails> products = List.of(
                new ProductDetails(12, "Livro", "Romance", 10.0, 3.2, 6.4, false, 5),
                new ProductDetails(13, "Lindt", null, 10.0, 0.1, 0.2, true, 5),
                new ProductDetails(14, "Caneta", null, 10.0, 0.05, 0.1, false, 5));

        private final List<String> prefixes = new ArrayList<>();

        private final List<String> added = new ArrayList<>();

        private final Map<Integer, Integer> cart = new HashMap<>();

        @Override
        public List<MallShop> findShops() {
            return List.of(new MallShop(1, "FNAC", 0, "way/1"));
        }

        @Override
        public int countProducts(int shopId) {
            return shopId == 1 ? products.size() : 0;
        }

        @Override
        public List<ProductSummary> findProducts(int shopId, String prefix) {
            prefixes.add(prefix);
            List<ProductSummary> found = new ArrayList<>();
            for (ProductDetails p : products) {
                if (p.name().toLowerCase(Locale.ROOT).startsWith(prefix.toLowerCase(Locale.ROOT))) {
                    found.add(new ProductSummary(p.productId(), p.name()));
                }
            }
            return found;
        }

        @Override
        public Optional<ProductDetails> findProduct(int shopId, int productId) {
            return products.stream().filter(p -> p.productId() == productId).findFirst();
        }

        /** Like fn_add_to_cart: fails when the cart would have more than the stock of 5. */
        @Override
        public int addToCart(String customerId, int productId, int quantity) {
            int total = cart.getOrDefault(productId, 0) + quantity;
            if (total > 5) {
                throw new DaoException("ORA-20004: Only 5 units in stock.", null);
            }
            cart.put(productId, total);
            added.add(customerId + "," + productId + "," + quantity);
            return total;
        }
    }

    private FakeProductDao dao;

    @BeforeEach
    void setUp() {
        dao = new FakeProductDao();
    }

    private String run(String input) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        Customer ana = Customer.fromDatabase("C0001", "ana@mail.com", "Ana Silva");
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
        new ProductBrowserUI(dao, ana, scanner, new PrintStream(output, true, StandardCharsets.UTF_8)).run();
        return output.toString(StandardCharsets.UTF_8);
    }

    private static int count(String text, String part) {
        return text.split(java.util.regex.Pattern.quote(part), -1).length - 1;
    }

    // input: shop, filter, product code, ... (0 goes back)
    @Test
    void ac1_showsTheNumberOfProductsBeforeTheFilter() {
        String out = run("1\n\n0\n0\n");

        assertTrue(out.contains("FNAC has 3 products."));
        assertTrue(out.indexOf("FNAC has 3 products.") < out.indexOf("Start of the product name"));
    }

    @Test
    void ac2_emptyFilterListsEveryProduct() {
        String out = run("1\n\n0\n0\n");

        assertEquals(List.of(""), dao.prefixes);
        assertTrue(out.contains("3 products match."));
    }

    @Test
    void ac2_filterIsTheStartOfTheNameAndIsTrimmed() {
        String out = run("1\n  Li  \n0\n0\n");

        assertEquals(List.of("Li"), dao.prefixes);
        assertTrue(out.contains("2 products match."));
    }

    @Test
    void ac3_listShowsTheCodeAndNameOfEachProduct() {
        String out = run("1\nli\n0\n0\n");

        assertTrue(out.contains("12 - Livro"));
        assertTrue(out.contains("13 - Lindt"));
        assertTrue(!out.contains("14 - Caneta"));
    }

    @Test
    void ac4_productCodeShowsItsDetails() {
        String out = run("1\n\n12\n0\n\n0\n0\n");

        assertTrue(out.contains("Livro"));
        assertTrue(out.contains("Price: 10.00"));
        assertTrue(out.contains("Weight: 3.20 kg"));
        assertTrue(out.contains("Volume: 6.40 l"));
        assertTrue(out.contains("Refrigerated: no"));
        assertTrue(out.contains("Stock: 5"));
    }

    @Test
    void ac4_unknownCodeIsReportedAndTheProcessStartsAgain() {
        String out = run("1\n\n99\n\n0\n0\n");

        assertTrue(out.contains("Product 99 not found."));
        assertEquals(2, count(out, "FNAC has 3 products."));
    }

    @Test
    void ac5_quantityIsAddedToTheCartOfTheCustomer() {
        String out = run("1\n\n12\n2\n\n0\n0\n");

        assertEquals(List.of("C0001,12,2"), dao.added);
        assertTrue(out.contains("Added 2 x Livro to your cart."));
        assertEquals(2, count(out, "FNAC has 3 products."));
    }

    @Test
    void ac5_zeroGoesBackToTheBeginningWithoutAdding() {
        String out = run("1\n\n12\n0\n\n0\n0\n");

        assertTrue(dao.added.isEmpty());
        assertEquals(2, count(out, "FNAC has 3 products."));
    }

    @Test
    void ac5_invalidQuantityOrMoreThanTheStockIsAskedAgain() {
        String out = run("1\n\n12\nabc\n9\n0\n\n0\n0\n");

        assertTrue(out.contains("Enter a whole number greater than 0."));
        assertTrue(out.contains("Only 5 units in stock."));
        assertTrue(dao.added.isEmpty());
    }

    @Test
    void ac5_moreThanTheStockWithTheCartIsReportedAndTheProcessContinues() {
        String out = run("1\n\n12\n2\n\n12\n4\n\n0\n0\n");

        assertEquals(List.of("C0001,12,2"), dao.added);
        assertTrue(out.contains("Could not add: your cart would have more than the 5 units in stock."));
        assertEquals(3, count(out, "FNAC has 3 products."));
    }

    @Test
    void emptyProductCodeAsksForACodeFromTheList() {
        String out = run("1\n\n\n\n0\n0\n");

        assertTrue(out.contains("Enter a product code from the list."));
        assertTrue(!out.contains("not found"));
    }
}
