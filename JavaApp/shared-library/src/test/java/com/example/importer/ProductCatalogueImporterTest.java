package com.example.importer;

import com.example.dao.ProductCatalogueDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/** Tests {@link ProductCatalogueImporter} with the DAO mocked by Mockito and the real reader. */
@Disabled("USLP09 in progress: enabled with the importer (#140)")
class ProductCatalogueImporterTest {

    private static final String HEADER =
            "order_id,customer_id,item_name,store_name,weight_kg,volume_l,needs_cooling,delivery_time\n";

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
                + "O00002,C0001,Queijo,Worten,0.45,0.7,true,2026-10-06 18:30\n");
    }

    @Test
    @DisplayName("D2 - a shop that is not in the database: the file is not read and nothing is saved")
    void unknownShopReadsAndSavesNothing() throws IOException {
        when(dao.findShopId("Nope")).thenReturn(0);

        // a file that does not exist: if the importer read it, it would throw IOException
        CatalogueImportResult result = importer.importCatalogue("Nope", tempDir.resolve("missing.csv"));

        assertFalse(result.shopFound());
        verify(dao, never()).saveCatalogue(anyInt(), anyList(), anyDouble(), anyInt());
    }

    @Test
    @DisplayName("AC5 - the products are saved with price 10 and stock 5")
    void savesWithPrice10AndStock5() throws IOException {
        when(dao.findShopId("Worten")).thenReturn(1);

        importer.importCatalogue("Worten", wortenFile);

        verify(dao).saveCatalogue(eq(1), anyList(), eq(10.0), eq(5));
    }

    @Test
    @DisplayName("the result has the products of the file and how many were saved")
    void returnsHowManyWereSaved() throws IOException {
        when(dao.findShopId("Worten")).thenReturn(1);
        when(dao.saveCatalogue(eq(1), anyList(), eq(10.0), eq(5))).thenReturn(2);

        CatalogueImportResult result = importer.importCatalogue("Worten", wortenFile);

        assertTrue(result.shopFound());
        assertEquals(2, result.products().size());
        assertEquals(1, result.saved());
    }

    @Test
    @DisplayName("a shop without lines in the file: nothing is saved")
    void noProductsSavesNothing() throws IOException {
        when(dao.findShopId("Sephora")).thenReturn(4);

        CatalogueImportResult result = importer.importCatalogue("Sephora", wortenFile);

        assertTrue(result.products().isEmpty());
        assertEquals(0, result.saved());
        verify(dao, never()).saveCatalogue(anyInt(), anyList(), anyDouble(), anyInt());
    }

    @Test
    @DisplayName("AC1/AC2 - the name of the shop is searched without the spaces around it")
    void trimsTheShopName() throws IOException {
        when(dao.findShopId("Worten")).thenReturn(1);

        importer.importCatalogue("  Worten ", wortenFile);

        verify(dao).findShopId("Worten");
    }
}