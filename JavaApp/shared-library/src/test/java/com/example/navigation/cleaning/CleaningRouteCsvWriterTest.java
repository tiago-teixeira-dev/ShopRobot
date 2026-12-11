package com.example.navigation.cleaning;

import com.example.navigation.NavigationGraph;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** USEI16 (#400): the CSV file with the full cleaning route (D9), on the small mall of {@link CleaningMall}. */
class CleaningRouteCsvWriterTest {

    @TempDir
    Path folder;

    @Test
    @DisplayName("D9 Given the route of S1 from STATION_A, when written, then the three parts in the order the robot walks them")
    void writesTheThreeParts() throws Exception {
        NavigationGraph nav = CleaningMall.graph();
        CleaningRoute route = CleaningRoutePlanner.plan(nav, "S1", "STATION_A");
        Path file = folder.resolve("route.csv");

        CleaningRouteCsvWriter.write(route, file);

        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        assertEquals(1 + 2 + 4 + 2, lines.size(), "header, 2 steps out, 4 cleaning, 2 back");
        assertEquals(CleaningRouteCsvWriter.HEADER, lines.get(0));
        assertEquals("out;1;5;6;1.0;S2;false", lines.get(1));
        assertEquals("out;2;6;3;1.0;S2;false", lines.get(2));
        assertEquals("cleaning;3;3;", lines.get(3).substring(0, "cleaning;3;3;".length()));
        assertEquals("back;8;6;5;1.0;S2;false", lines.get(8));
    }

    @Test
    @DisplayName("D9 Given repeated segments, when written, then they are marked true")
    void repeatedStepsAreMarked() throws Exception {
        CleaningRoute route = CleaningRoutePlanner.plan(CleaningMall.graph(), "S3", "STATION_A");
        Path file = folder.resolve("route.csv");

        CleaningRouteCsvWriter.write(route, file);

        long repeated = Files.readAllLines(file, StandardCharsets.UTF_8).stream()
                .filter(line -> line.endsWith(";true")).count();
        assertEquals(3, (int) repeated);
    }

    @Test
    @DisplayName("Given a folder that does not exist, when written, then it is created")
    void createsTheFolder() throws Exception {
        CleaningRoute route = CleaningRoutePlanner.plan(CleaningMall.graph(), "S1", "STATION_IN");
        Path file = folder.resolve("output").resolve("usei16-cleaning-route.csv");

        CleaningRouteCsvWriter.write(route, file);

        assertEquals(1 + 4, Files.readAllLines(file, StandardCharsets.UTF_8).size(), "header and 4 cleaning steps");
    }

    @Test
    @DisplayName("Given a path that is a file, when written, then an IOException")
    void blockedPathThrows() throws Exception {
        CleaningRoute route = CleaningRoutePlanner.plan(CleaningMall.graph(), "S1", "STATION_IN");
        Path blocked = folder.resolve("blocked");
        Files.writeString(blocked, "a file, not a folder");

        assertThrows(java.io.IOException.class, () -> CleaningRouteCsvWriter.write(route, blocked.resolve("r.csv")));
    }
}
