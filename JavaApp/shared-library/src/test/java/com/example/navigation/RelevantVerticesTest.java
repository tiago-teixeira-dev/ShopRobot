package com.example.navigation;

import com.example.navigation.reduced.NavigationReducer;
import com.example.navigation.reduced.ReducedNavigationGraph;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * USEI12, AC2 and AC7: the relevant vertices of the reference graph of USEI11, with the small mall of
 * {@link NavFixture} (this test is in this package because the fixture is package-private).
 *
 * <p>In the reference graph (V1 to V6): V1 is an entrance and a robot station, V2 a delivery spot, V4 an
 * entrance; V2 and V3 are in S1 and S2, V5 in S2 and S3 (shared vertices); V5-V6 is a vertical edge. V3-V4 joins
 * S1 and S2 on the same level, which alone does not make a vertex relevant (forum, 02/12): V3 and V4 are relevant for
 * the other reasons.
 * The station of V7 is in a removed part.</p>
 *
 * <p>Written first (TDD) in #363.</p>
 */
class RelevantVerticesTest {

    /** Ids of the vertices. */
    private static Set<Integer> ids(Set<NavVertex> vertices) {
        return vertices.stream().map(NavVertex::id).collect(Collectors.toSet());
    }

    @Test
    @DisplayName("AC2 Given the small mall, when chosen, then entrances, station, spot and the vertices that connect spaces or levels")
    void givenMall_whenChosen_thenTheRelevantVertices() throws Exception {
        NavigationGraph nav = NavFixture.mall().graph();

        Set<NavVertex> relevant = NavigationReducer.relevantVertices(nav);

        assertEquals(Set.of(1, 2, 3, 4, 5, 6), ids(relevant));
        assertFalse(ids(relevant).contains(7), "the station of the removed part is not relevant");
    }

    @Test
    @DisplayName("AC2 Given a vertex inside one space with no location, when chosen, then it is not relevant")
    void givenPlainVertex_whenChosen_thenNotRelevant() throws Exception {
        NavFixture fixture = NavFixture.mall();
        fixture.vertices.add("10,-8.6,41.1,10.0,0.0,0.0,0.0");
        fixture.edges.add("8,1,10,1.0,S1,,horizontal");
        fixture.edges.add("9,10,2,1.0,S1,,horizontal");
        fixture.vertexSpaces.add("10,S1");

        Set<NavVertex> relevant = NavigationReducer.relevantVertices(fixture.graph());

        assertFalse(ids(relevant).contains(10));
        assertTrue(ids(relevant).containsAll(Set.of(1, 2)));
    }

    @Test
    @DisplayName("AC2 Given a vertex of one space at the end of a horizontal segment between two spaces, then not relevant")
    void givenEndOfHorizontalSegmentBetweenSpaces_whenChosen_thenNotRelevant() throws Exception {
        NavFixture fixture = NavFixture.mall();
        fixture.vertices.add("11,-8.6,41.1,11.0,0.0,0.0,0.0");
        fixture.edges.add("10,1,11,1.0,S1,S2,horizontal");
        fixture.vertexSpaces.add("11,S1");

        Set<NavVertex> relevant = NavigationReducer.relevantVertices(fixture.graph());

        assertFalse(ids(relevant).contains(11), "only the ends of vertical edges count (forum, 02/12)");
        assertTrue(ids(relevant).containsAll(Set.of(5, 6)), "the ends of the vertical edge V5-V6");
    }

    @Test
    @DisplayName("AC1 AC8 Given the small mall with a plain vertex, when reduced, then only the relevant vertices and the sizes")
    void givenMall_whenReduced_thenSizesOfBothGraphs() throws Exception {
        NavFixture fixture = NavFixture.mall();
        fixture.vertices.add("10,-8.6,41.1,10.0,0.0,0.0,0.0");
        fixture.edges.add("8,1,10,1.0,S1,,horizontal");
        fixture.edges.add("9,10,2,1.0,S1,,horizontal");
        fixture.vertexSpaces.add("10,S1");
        NavigationGraph nav = fixture.graph();

        ReducedNavigationGraph reduced = NavigationReducer.reduce(nav);

        assertEquals(6, reduced.graph().numVertices());
        assertEquals(7, reduced.report().detailedVertices());
        assertEquals(nav.connections(nav.referenceGraph()), reduced.report().detailedEdges());
        assertEquals(6, reduced.report().reducedVertices());
        assertEquals(100.0 / 7, reduced.report().vertexReductionPercent(), 1e-9);
    }
}
