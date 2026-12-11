package com.example.navigation.cleaning;

import com.example.navigation.NavEdge;
import com.example.navigation.NavVertex;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.example.navigation.cleaning.MeshFixture.edge;
import static com.example.navigation.cleaning.MeshFixture.map;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Disabled("USEI16: enabled with #398")
class SpaceMeshTest {

    /** Each segment once, although the lesson graph keeps both directions. */
    @Test
    void edgesAreListedOnceByEdgeId() {
        SpaceMesh mesh = SpaceMesh.of(map(MeshFixture.square()));

        List<Integer> ids = mesh.edges().stream().map(NavEdge::edgeId).toList();
        assertEquals(List.of(1, 2, 3, 4), ids);
    }

    /** D3: a square has no odd vertex and is Eulerian. */
    @Test
    void squareIsEulerian() {
        SpaceMesh mesh = SpaceMesh.of(map(MeshFixture.square()));

        assertTrue(mesh.oddVertices().isEmpty());
        assertTrue(mesh.isConnected());
        assertTrue(mesh.isEulerian());
    }

    /** D3: the two ends of a path are odd, so it is not Eulerian. */
    @Test
    void pathHasTwoOddVertices() {
        SpaceMesh mesh = SpaceMesh.of(map(MeshFixture.path()));

        List<Integer> odd = mesh.oddVertices().stream().map(NavVertex::id).toList();
        assertEquals(List.of(1, 3), odd);
        assertTrue(mesh.isConnected());
        assertFalse(mesh.isEulerian());
    }

    /** D3: vertices without segments are ignored by the connection check. */
    @Test
    void connectedIgnoringVerticesWithoutSegments() {
        SpaceMesh mesh = SpaceMesh.of(map(List.of(9), MeshFixture.square()));

        assertTrue(mesh.isConnected());
        assertTrue(mesh.isEulerian());
    }

    /** A4: two separate pieces are not connected and not Eulerian. */
    @Test
    void separatePiecesAreNotConnected() {
        SpaceMesh mesh = SpaceMesh.of(map(edge(1, 1, 2, 1), edge(2, 3, 4, 1)));

        assertFalse(mesh.isConnected());
        assertFalse(mesh.isEulerian());
    }

    /** A map without segments has nothing to clean: not connected, not Eulerian. */
    @Test
    void mapWithoutSegments() {
        SpaceMesh mesh = SpaceMesh.of(map(List.of(1, 2)));

        assertTrue(mesh.edges().isEmpty());
        assertFalse(mesh.isConnected());
        assertFalse(mesh.isEulerian());
    }
}
