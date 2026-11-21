package com.example.importer;

import com.example.dao.CatalogueSaveResult;
import com.example.dao.ProductCatalogueDao;
import com.example.domain.MallShop;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/** Tests {@link ProductCatalogueImporter} with the DAO mocked by Mockito and the real reader. */
class ProductCatalogueImporterTest {

    private static final String HEADER =
            "order_id,customer_id,item_name,store_name,weight_kg,volume_l,needs_cooling,delivery_time\n";

    /** The two Worten shops of level 0 ("Loja 112" and "Loja 515"). */
    private static final List<MallShop> WORTEN_SHOPS = List.of(
            new MallShop(1, "Worten", 0.0, "way/1368168053"),
            new MallShop(2, "Worten", 0.0, "way/1368388223"));

    @TempDir
    Path tempDir;

    private ProductCatalogueDao dao;
    private ProductCatalogueImporter importer;
    private Path wortenFile;

    @BeforeEach
    void setUp() throws IOException {
        dao = mock(ProductCatalogueDao.class);
        importer = new ProductCatalogueImporter(dao, new ProductCatalogueReader());
        wortenFile = tempDir.resolve("orders.csv");
        Files.writeString(wortenFile, HEADER
                + "O00001,C0001,Livros,Worten,3.2,5.0,false,2026-10-06 18:30\n"
                + "O00002,C0001,Livros,Worten,6.4,10.0,false,2026-10-06 18:30\n"
                + "O00002,C0001,Queijo,Worten,0.45,0.7,true,2026-10-06 18:30\n");
        when(dao.findShopsByName("Worten")).thenReturn(WORTEN_SHOPS);
        when(dao.saveCatalogue(anyInt(), anyList(), anyDouble(), anyInt()))
                .thenReturn(new CatalogueSaveResult(2, 0));
    }

    @Test
    @DisplayName("AC1/forum 02/11 - every shop with that name is given, so the Merchant chooses one")
    void findShopsGivesEveryShopWithThatName() {
        List<MallShop> shops = importer.findShops("  Worten ");

        assertEquals(WORTEN_SHOPS, shops);
        verify(dao).findShopsByName("Worten");
    }

    @Test
    @DisplayName("AC5/forum 02/11 - the products go to the chosen shop, with price 10 and stock 5")
    void savesInTheChosenShopWithPrice10AndStock5() throws IOException {
        importer.importCatalogue(2, "Worten", wortenFile);

        verify(dao).saveCatalogue(eq(2), anyList(), eq(10.0), eq(5));
    }

    @Test
    @DisplayName("forum 11/11 - the store name of the filter can be another shop than the chosen one")
    void theFilterCanBeAnotherShop() throws IOException {
        // the FNAC shop (id 3) imports the products of the Worten lines
        CatalogueImportResult result = importer.importCatalogue(3, "Worten", wortenFile);

        assertTrue(result.storeInMall());
        assertEquals(2, result.products().size());
        verify(dao).saveCatalogue(eq(3), anyList(), eq(10.0), eq(5));
    }

    @Test
    @DisplayName("forum 30/10 - a store of orders.csv that is not a shop of the mall is ignored")
    void storeNotInTheMallIsIgnored() throws IOException {
        when(dao.findShopsByName("Pingo Doce")).thenReturn(List.of());

        // a file that does not exist: if the importer read it, it would throw IOException
        CatalogueImportResult result = importer.importCatalogue(1, "Pingo Doce", tempDir.resolve("missing.csv"));

        assertFalse(result.storeInMall());
        verify(dao, never()).saveCatalogue(anyInt(), anyList(), anyDouble(), anyInt());
    }

    @Test
    @DisplayName("forum 30/10 - the result counts the new and the updated products")
    void returnsTheNewAndTheUpdatedProducts() throws IOException {
        when(dao.saveCatalogue(anyInt(), anyList(), anyDouble(), anyInt()))
                .thenReturn(new CatalogueSaveResult(1, 1));

        CatalogueImportResult result = importer.importCatalogue(1, "Worten", wortenFile);

        assertEquals(2, result.products().size());
        assertEquals(1, result.created());
        assertEquals(1, result.updated());
    }

    @Test
    @DisplayName("forum 30/10 - the products with different values in the file are given as warnings")
    void returnsTheWarnings() throws IOException {
        CatalogueImportResult result = importer.importCatalogue(1, "Worten", wortenFile);

        assertEquals(1, result.warnings().size(), String.valueOf(result.warnings()));
        assertTrue(result.warnings().get(0).contains("Livros"));
    }

    @Test
    @DisplayName("a store of the mall without lines in the file: nothing is saved")
    void noProductsSavesNothing() throws IOException {
        when(dao.findShopsByName("Sephora")).thenReturn(List.of(new MallShop(4, "Sephora", 1.0, "way/4")));

        CatalogueImportResult result = importer.importCatalogue(4, "Sephora", wortenFile);

        assertTrue(result.storeInMall());
        assertTrue(result.products().isEmpty());
        verify(dao, never()).saveCatalogue(anyInt(), anyList(), anyDouble(), anyInt());
    }

    @Test
    @DisplayName("AC2 - the store name of the filter is used without the spaces around it")
    void trimsTheStoreName() throws IOException {
        importer.importCatalogue(1, "  Worten ", wortenFile);

        verify(dao).findShopsByName("Worten");
    }

    @Test
    @DisplayName("forum 05/11 - a product above 30 kg or 80 l is saved but given as a warning: not shown to customers")
    void warnsAboutAProductAboveTheRobotLimits() throws IOException {
        Path file = tempDir.resolve("heavy.csv");
        Files.writeString(file, HEADER
                + "O00001,C0001,Televisor 55,Worten,36.0,280.0,false,2026-10-06 18:30\n"
                + "O00002,C0001,Saco de racao,Worten,45.0,72.0,false,2026-10-06 18:30\n"
                + "O00003,C0001,Mala de viagem,Worten,10.0,150.0,false,2026-10-06 18:30\n"
                + "O00004,C0001,Queijo,Worten,0.45,0.7,true,2026-10-06 18:30\n");

        CatalogueImportResult result = importer.importCatalogue(1, "Worten", file);

        assertEquals(4, result.products().size(), "every product is saved");
        verify(dao).saveCatalogue(eq(1), argThat(products -> products.size() == 4), eq(10.0), eq(5));
        assertEquals(3, result.warnings().size(), String.valueOf(result.warnings()));
        for (String name : List.of("Mala de viagem", "Saco de racao", "Televisor 55")) {
            assertTrue(result.warnings().stream()
                            .anyMatch(w -> w.startsWith(name + ":") && w.contains("not shown to customers")),
                    name + " " + result.warnings());
        }
        assertTrue(result.warnings().stream().noneMatch(w -> w.contains("Queijo")));
    }

    @Test
    @DisplayName("forum 05/11 - a product of exactly 30 kg and 80 l is within the limits: no warning")
    void noWarningAtTheRobotLimits() throws IOException {
        Path file = tempDir.resolve("limit.csv");
        Files.writeString(file, HEADER
                + "O00001,C0001,Pack de agua,Worten,30.0,80.0,false,2026-10-06 18:30\n");

        CatalogueImportResult result = importer.importCatalogue(1, "Worten", file);

        assertTrue(result.warnings().isEmpty(), String.valueOf(result.warnings()));
    }
}
