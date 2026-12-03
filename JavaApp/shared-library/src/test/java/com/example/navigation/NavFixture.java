package com.example.navigation;

import java.util.ArrayList;
import java.util.List;

/**
 * Small mall written as the five files, used by the USEI11 tests.
 *
 * <pre>
 * Part 1 (6 vertices, 5 connections): V1 - V2 - V3 - V4 - V5 - V6   (V5-V6 is an elevator between levels)
 * Part 2 (2 vertices, 1 connection):  V7 - V8                        (has a robot station)
 * Part 3 (1 vertex, no connection):   V9                             (no robot station)
 * </pre>
 *
 * <p>Records 2 and 4 describe the same segment V2-V3 (once in each direction, one for each space).</p>
 */
final class NavFixture {

    static final String SPACES_HEADER = "space_id,osm_id,name,type,level,area_m2,capacity_robots_per_min";
    static final String VERTICES_HEADER = "vertex_id,longitude,latitude,x_m,y_m,z_m,level";
    static final String EDGES_HEADER = "edge_id,source_id,target_id,distance_m,space_id,other_space_id,type";
    static final String VERTEX_SPACES_HEADER = "vertex_id,space_id";
    static final String LOCATIONS_HEADER = "location_id,type,vertex_id,space_id";

    final List<String> spaces = new ArrayList<>();
    final List<String> vertices = new ArrayList<>();
    final List<String> edges = new ArrayList<>();
    final List<String> vertexSpaces = new ArrayList<>();
    final List<String> locations = new ArrayList<>();

    /** The five files with only the header line. */
    static NavFixture empty() {
        NavFixture f = new NavFixture();
        f.spaces.add(SPACES_HEADER);
        f.vertices.add(VERTICES_HEADER);
        f.edges.add(EDGES_HEADER);
        f.vertexSpaces.add(VERTEX_SPACES_HEADER);
        f.locations.add(LOCATIONS_HEADER);
        return f;
    }

    /** The small mall of the class comment. */
    static NavFixture mall() {
        NavFixture f = empty();
        f.spaces.addAll(List.of(
                "S1,relation/1,Main street,corridor,0.0,100.0,15",
                "S2,relation/2,\"Shoes, and more\",store,0.0,50.0,5",
                "S3,relation/3,,elevator,0.0,4.0,2",
                "S4,relation/4,,elevator,1.0,4.0,2",
                "S5,relation/5,Far store,store,0.0,30.0,5",
                "S6,relation/6,Lonely store,store,0.0,20.0,5"));
        for (int id = 1; id <= 9; id++) {
            f.vertices.add(id + ",-8.6,41.1," + id + ".0,0.0," + (id == 6 ? "5.0" : "0.0") + "," + (id == 6 ? "1.0" : "0.0"));
        }
        f.edges.addAll(List.of(
                "1,1,2,2.0,S1,,horizontal",
                "2,2,3,3.0,S1,,horizontal",
                "3,3,4,1.5,S1,S2,horizontal",
                "4,3,2,3.0,S2,,horizontal",
                "5,4,5,4.0,S2,,horizontal",
                "6,5,6,5.0,S3,S4,vertical",
                "7,7,8,1.0,S5,,horizontal"));
        f.vertexSpaces.addAll(List.of(
                "1,S1", "2,S1", "3,S1", "2,S2", "3,S2", "4,S2", "5,S2", "5,S3", "6,S4", "7,S5", "8,S5", "9,S6"));
        f.locations.addAll(List.of(
                "ENT_S1_1,entrance,1,S1",
                "ENT_S2_4,entrance,4,S2",
                "MAIN_S2,main_entrance,4,S2",
                "STATION_A,robot_station,1,S1",
                "DELIVERY_A,delivery_spot,2,S1",
                "STATION_B,robot_station,7,S5"));
        return f;
    }

    NavigationData read() throws NavigationReadException {
        return NavigationReader.read(spaces, vertices, edges, vertexSpaces, locations);
    }

    NavigationGraph graph() throws NavigationReadException {
        return NavigationGraph.from(read());
    }
}
