package com.example.navigation.cleaning;

import com.example.graph.Graph;
import com.example.graph.map.MapGraph;
import com.example.navigation.EdgeKind;
import com.example.navigation.NavEdge;
import com.example.navigation.NavVertex;

import java.util.ArrayList;
import java.util.List;

/** Small maps of one space used by the USEI16 tests (lengths in metres). */
final class MeshFixture {

    private MeshFixture() {
    }

    /** Segment inside the space S. */
    static NavEdge edge(int id, int a, int b, double metres) {
        return new NavEdge(id, a, b, metres, EdgeKind.INSIDE_SPACE, List.of("S"));
    }

    /** Undirected map of the lessons with the segments and some vertices without segments. */
    static Graph<NavVertex, NavEdge> map(List<Integer> isolated, NavEdge... edges) {
        Graph<NavVertex, NavEdge> map = new MapGraph<>(false);
        for (int id : isolated) {
            map.addVertex(NavVertex.of(id, 0));
        }
        for (NavEdge e : edges) {
            map.addEdge(NavVertex.of(e.vertexA(), 0), NavVertex.of(e.vertexB(), 0), e);
        }
        return map;
    }

    /** Undirected map of the lessons with the segments. */
    static Graph<NavVertex, NavEdge> map(NavEdge... edges) {
        return map(List.of(), edges);
    }

    /** Square A=1, B=2, C=3, D=4 with segments of 1 m: every vertex even. */
    static NavEdge[] square() {
        return new NavEdge[] {edge(1, 1, 2, 1), edge(2, 2, 3, 1), edge(3, 3, 4, 1), edge(4, 4, 1, 1)};
    }

    /** Path A=1 -2- B=2 -3- C=3: A and C are odd. */
    static NavEdge[] path() {
        return new NavEdge[] {edge(1, 1, 2, 2), edge(2, 2, 3, 3)};
    }

    /** Each segment used once, none repeated. */
    static List<EdgeUse> uses(NavEdge... edges) {
        List<EdgeUse> uses = new ArrayList<>();
        for (NavEdge e : edges) {
            uses.add(new EdgeUse(e, false));
        }
        return uses;
    }
}
