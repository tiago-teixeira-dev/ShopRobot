package com.example.navigation.cleaning;

import com.example.navigation.NavigationGraph;
import com.example.navigation.NavigationReadException;
import com.example.navigation.NavigationReader;

import java.util.ArrayList;
import java.util.List;

/**
 * Small mall used by the USEI16 tests (lengths in metres):
 * <pre>
 * S1 corridor, square:  1 -1- 2 -1- 3 -1- 4 -1- 1        entrances at 1 and 3
 * S2 station room:      5 -4- 1,  5 -1- 6 -1- 3          STATION_A at 5
 * S3 store, path:       4 -1- 7 -2- 8 -3- 9              entrance at 4 (odd vertices 4 and 9)
 * S4 store, 2 pieces:   3 -1- 10 -1- 11   and   12 -1- 13   entrance at 10
 * S5 passage:           2 -1- 12,  4 -1- 14               no entrance
 * S6 store:             14 (no segments of its own)       entrance at 14
 * S7 store, apart:      15 -1- 16                         STATION_FAR at 15 (outside the reference graph)
 * </pre>
 */
final class CleaningMall {

    private CleaningMall() {
    }

    /** Builds the graph of the small mall from the five files. */
    static NavigationGraph graph() throws NavigationReadException {
        List<String> spaces = new ArrayList<>(List.of("space_id,osm_id,name,type,level,area_m2,capacity_robots_per_min",
                "S1,relation/1,Corridor,corridor,0.0,100.0,15", "S2,relation/2,Station room,service,0.0,20.0,5",
                "S3,relation/3,Path store,store,0.0,30.0,5", "S4,relation/4,Broken store,store,0.0,30.0,5",
                "S5,relation/5,Passage,corridor,0.0,10.0,5", "S6,relation/6,Empty store,store,0.0,10.0,5",
                "S7,relation/7,Far store,store,0.0,10.0,5"));
        List<String> vertices = new ArrayList<>(List.of("vertex_id,longitude,latitude,x_m,y_m,z_m,level"));
        for (int id = 1; id <= 16; id++) {
            vertices.add(id + ",-8.6,41.1," + id + ".0,0.0,0.0,0.0");
        }
        List<String> edges = List.of("edge_id,source_id,target_id,distance_m,space_id,other_space_id,type",
                "1,1,2,1.0,S1,,horizontal", "2,2,3,1.0,S1,,horizontal", "3,3,4,1.0,S1,,horizontal",
                "4,4,1,1.0,S1,,horizontal", "5,5,1,4.0,S2,,horizontal", "6,6,3,1.0,S2,,horizontal",
                "7,5,6,1.0,S2,,horizontal", "8,4,7,1.0,S3,,horizontal", "9,7,8,2.0,S3,,horizontal",
                "10,8,9,3.0,S3,,horizontal", "11,3,10,1.0,S4,,horizontal", "12,10,11,1.0,S4,,horizontal",
                "13,12,13,1.0,S4,,horizontal", "14,2,12,1.0,S5,,horizontal", "15,15,16,1.0,S7,,horizontal",
                "16,4,14,1.0,S5,,horizontal");
        List<String> vertexSpaces = List.of("vertex_id,space_id", "1,S1", "2,S1", "3,S1", "4,S1", "1,S2", "3,S2",
                "5,S2", "6,S2", "4,S3", "7,S3", "8,S3", "9,S3", "3,S4", "10,S4", "11,S4", "12,S4", "13,S4", "2,S5",
                "12,S5", "4,S5", "14,S5", "14,S6", "15,S7", "16,S7");
        List<String> locations = List.of("location_id,type,vertex_id,space_id", "ENT_S1_A,entrance,1,S1",
                "ENT_S1_B,entrance,3,S1", "ENT_S3,entrance,4,S3", "ENT_S4,entrance,10,S4", "ENT_S6,entrance,14,S6",
                "STATION_A,robot_station,5,S2", "STATION_MID,robot_station,2,S1", "STATION_IN,robot_station,1,S1",
                "STATION_FAR,robot_station,15,S7");
        return NavigationGraph.from(NavigationReader.read(spaces, vertices, edges, vertexSpaces, locations));
    }
}
