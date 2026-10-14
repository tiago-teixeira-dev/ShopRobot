package com.example.importer;

import com.example.domain.SystemData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

public class CsvImporterTest {

    private SystemData systemData;

    @BeforeEach
    public void setUp() {
        systemData = new SystemData();
    }

    @Test
    public void testValidRobotImport() throws IOException {
        // Arrange: Criar um ficheiro CSV temporário válido
        File tempFile = File.createTempFile("valid_robots", ".csv");
        tempFile.deleteOnExit();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("robot_id,max_weight_kg,max_volume_l,has_cooling,battery_pct,status,station_id\n");
            writer.write("R0001,60.0,220.0,false,95,READY,S004\n");
        }

        // Act
        CsvImporter.loadRobots(tempFile.getAbsolutePath(), systemData);

        // Assert
        assertEquals(1, systemData.getRobots().size());
        assertTrue(systemData.getRobots().containsKey("R0001"));
        assertEquals(95, systemData.getRobots().get("R0001").getBatteryPct());
    }

    @Test
    public void testMalformedRobotImport() throws IOException {
        // Arrange: Criar ficheiro com uma linha estragada ("cem" em vez de 100)
        File tempFile = File.createTempFile("malformed_robots", ".csv");
        tempFile.deleteOnExit();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("robot_id,max_weight_kg,max_volume_l,has_cooling,battery_pct,status,station_id\n");
            writer.write("R0001,60.0,220.0,false,cem,READY,S004\n"); // Linha inválida
            writer.write("R0002,60.0,220.0,false,100,READY,S004\n"); // Linha válida
        }

        // Act
        CsvImporter.loadRobots(tempFile.getAbsolutePath(), systemData);

        // Assert: Ignora o R0001 e carrega apenas o R0002
        assertEquals(1, systemData.getRobots().size());
        assertTrue(systemData.getRobots().containsKey("R0002"));
        assertFalse(systemData.getRobots().containsKey("R0001"));
    }

    @Test
    public void testMissingFile() {
        // Act: Tentar importar um ficheiro que não existe
        CsvImporter.loadOrders("ficheiro_inexistente.csv", systemData);

        // Assert: Não deve estoirar, apenas apanhar a exceção, e a lista fica vazia
        assertTrue(systemData.getOrders().isEmpty());
    }
}