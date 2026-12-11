package com.example.appthree.ui;

import com.example.navigation.NavigationGraph;
import com.example.navigation.NavigationReader;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * USEI16 (#400): the night cleaning route option, on a small mall written as the five files (lengths in metres).
 *
 * <pre>
 * S1 corridor, square:  1 -1- 2 -1- 3 -1- 4 -1- 1        entrances at 1 and 3
 * S2 station room:      5 -4- 1,  5 -1- 6 -1- 3          STATION_A at 5
 * S3 store, path:       4 -1- 7 -2- 8 -3- 9              entrance at 4 (odd vertices 4 and 9)
 * S4 store, 2 pieces:   3 -1- 10 -1- 11   and   12 -1- 13   entrance at 10
 * S5 passage:           2 -1- 12                          no entrance
 * </pre>
 * <p>Spaces listed: 1 S1, 2 S2, 3 S3, 4 S4, 5 S5. Stations listed: 1 STATION_A, 2 STATION_MID.</p>
 */
class CleaningRouteUITest {

    @TempDir
    Path folder;

    /** Builds the small mall of the class comment with the reader of USEI11. Complexity: O(1). */
    private static NavigationGraph mall() throws Exception {
        List<String> spaces = List.of("space_id,osm_id,name,type,level,area_m2,capacity_robots_per_min",
                "S1,relation/1,Corridor,corridor,0.0,100.0,15", "S2,relation/2,Station room,service,0.0,20.0,5",
                "S3,relation/3,Path store,store,0.0,30.0,5", "S4,relation/4,Broken store,store,0.0,30.0,5",
                "S5,relation/5,,corridor,0.0,10.0,5");
        List<String> vertices = new ArrayList<>(List.of("vertex_id,longitude,latitude,x_m,y_m,z_m,level"));
        for (int id = 1; id <= 13; id++) {
            vertices.add(id + ",-8.6,41.1," + id + ".0,0.0,0.0,0.0");
        }
        List<String> edges = List.of("edge_id,source_id,target_id,distance_m,space_id,other_space_id,type",
                "1,1,2,1.0,S1,,horizontal", "2,2,3,1.0,S1,,horizontal", "3,3,4,1.0,S1,,horizontal",
                "4,4,1,1.0,S1,,horizontal", "5,5,1,4.0,S2,,horizontal", "6,6,3,1.0,S2,,horizontal",
                "7,5,6,1.0,S2,,horizontal", "8,4,7,1.0,S3,,horizontal", "9,7,8,2.0,S3,,horizontal",
                "10,8,9,3.0,S3,,horizontal", "11,3,10,1.0,S4,,horizontal", "12,10,11,1.0,S4,,horizontal",
                "13,12,13,1.0,S4,,horizontal", "14,2,12,1.0,S5,,horizontal");
        List<String> vertexSpaces = List.of("vertex_id,space_id", "1,S1", "2,S1", "3,S1", "4,S1", "1,S2", "3,S2",
                "5,S2", "6,S2", "4,S3", "7,S3", "8,S3", "9,S3", "3,S4", "10,S4", "11,S4", "12,S4", "13,S4", "2,S5",
                "12,S5");
        List<String> locations = List.of("location_id,type,vertex_id,space_id", "ENT_S1_A,entrance,1,S1",
                "ENT_S1_B,entrance,3,S1", "ENT_S3,entrance,4,S3", "ENT_S4,entrance,10,S4",
                "STATION_A,robot_station,5,S2", "STATION_MID,robot_station,2,S1");
        return NavigationGraph.from(NavigationReader.read(spaces, vertices, edges, vertexSpaces, locations));
    }

    /** Runs the option with the given answers and returns what was printed. */
    private String run(NavigationGraph nav, String input, Path csv) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        new CleaningRouteUI(new BufferedReader(new StringReader(input)),
                new PrintStream(bytes, true, StandardCharsets.UTF_8), csv).run(nav);
        return bytes.toString(StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("AC1 Given the loaded graph, when the option runs, then the spaces with segments and the stations are listed by number")
    void ac1_spacesAndStationsAreListed() throws Exception {
        String output = run(mall(), "3\n1\nn\n", folder.resolve("route.csv"));

        assertTrue(output.contains("  1. S1 Corridor (corridor)"), output);
        assertTrue(output.contains("  5. S5 (corridor)"), output);
        assertTrue(output.contains("  1. STATION_A (V5, space S2)"), output);
        assertTrue(output.contains("  2. STATION_MID (V2, space S1)"), output);
    }

    @Test
    @DisplayName("AC2 AC3 Given space S3 and STATION_A, when planned, then the summary shows the entrance and the lengths")
    void ac2_ac3_summaryIsPrinted() throws Exception {
        String output = run(mall(), "3\n1\nn\n", folder.resolve("route.csv"));

        assertTrue(output.contains("Night cleaning route of space S3 Path store (store) from station STATION_A"), output);
        assertTrue(output.contains("Nearest entrance: ENT_S3 at V4, 3.00 m from the station"), output);
        assertTrue(output.contains("To the entrance: 3 segments, 3.00 m"), output);
        assertTrue(output.contains("Cleaning:        6 segments, 12.00 m (3 repeated, 6.00 m repeated)"), output);
        assertTrue(output.contains("Back to station: 3 segments, 3.00 m"), output);
        assertTrue(output.contains("Total:           12 segments, 18.00 m"), output);
    }

    @Test
    @DisplayName("AC5 Given the answer y, when planned, then the steps are printed in three blocks, numbered in order")
    void ac5_routeIsPrinted() throws Exception {
        String nl = System.lineSeparator();

        String output = run(mall(), "3\n1\ny\n", folder.resolve("route.csv"));

        assertTrue(output.contains("To the entrance:" + nl + "  1  V5 -> V6  1.00 m  S2"), output);
        assertTrue(output.contains("Cleaning:" + nl + "  4  V4 -> "), output);
        assertTrue(output.contains("(repeated)"), output);
        assertTrue(output.contains("Back to the station:" + nl + "  10  V4 -> V3  1.00 m  S1"), output);
        assertTrue(output.contains("  12  V6 -> V5  1.00 m  S2"), output);
    }

    @Test
    @DisplayName("Given the answer n, when planned, then the steps are not printed")
    void answerNo_stepsAreNotPrinted() throws Exception {
        String output = run(mall(), "3\n1\nn\n", folder.resolve("route.csv"));

        assertFalse(output.contains("Back to the station:"), output);
    }

    @Test
    @DisplayName("D9 Given a route, when planned, then the full route is saved in the CSV file")
    void d9_csvIsWritten() throws Exception {
        Path csv = folder.resolve("output").resolve("usei16-cleaning-route.csv");

        String output = run(mall(), "3\n1\nn\n", csv);

        assertTrue(output.contains("The full route was saved in " + csv + "."), output);
        assertEquals(1 + 12, Files.readAllLines(csv, StandardCharsets.UTF_8).size(), "header and 12 steps");
    }

    @Test
    @DisplayName("Given an invalid number, when the option runs, then it asks again")
    void invalidChoiceAsksAgain() throws Exception {
        String output = run(mall(), "9\nabc\n3\n0\n1\nn\n", folder.resolve("route.csv"));

        assertTrue(output.contains("Invalid option! Choose a number from 1 to 5, or Enter to go back."), output);
        assertTrue(output.contains("Invalid option! Choose a number from 1 to 2, or Enter to go back."), output);
        assertTrue(output.contains("Total:           12 segments, 18.00 m"), output);
    }

    @Test
    @DisplayName("Given Enter, when a number is asked, then the option goes back without a route")
    void enterGoesBack() throws Exception {
        Path csv = folder.resolve("route.csv");

        String output = run(mall(), "\n", csv);

        assertFalse(output.contains("Robot stations:"), output);
        assertFalse(Files.exists(csv));
    }

    @Test
    @DisplayName("AC4 Given a space in two pieces, when planned, then the reason and no file")
    void ac4_noRouteShowsTheReason() throws Exception {
        Path csv = folder.resolve("route.csv");

        String output = run(mall(), "4\n1\n", csv);

        assertTrue(output.contains("The map of S4 is not connected, so one robot cannot clean it."), output);
        assertFalse(Files.exists(csv));
    }

    @Test
    @DisplayName("AC4 Given a space without entrance, when planned, then the reason")
    void ac4_noEntranceShowsTheReason() throws Exception {
        String output = run(mall(), "5\n1\n", folder.resolve("route.csv"));

        assertTrue(output.contains("The space S5 has no entrance."), output);
    }

    @Test
    @DisplayName("Given no graph loaded, when the option runs, then 'Load the navigation graph first.'")
    void noGraph_askToLoadFirst() {
        Path csv = folder.resolve("route.csv");

        String output = run(null, "", csv);

        assertTrue(output.contains("Load the navigation graph first."), output);
        assertFalse(Files.exists(csv));
    }

    @Test
    @DisplayName("Given a file that cannot be written, when planned, then an error and the option goes on")
    void fileCannotBeWritten_errorIsShown() throws Exception {
        Path blocked = folder.resolve("blocked");
        Files.writeString(blocked, "a file, not a folder");

        String output = run(mall(), "3\n1\ny\n", blocked.resolve("route.csv"));

        assertTrue(output.contains("Error: the route could not be saved in"), output);
        assertTrue(output.contains("Back to the station:"), output);
    }
}
