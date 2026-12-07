package com.example.navigation.reduced;

/**
 * Size of the detailed and of the reduced navigation graph (USEI12, AC8). The edges are counted once for each
 * pair of vertices (the graphs are undirected).
 *
 * @param detailedVertices vertices of the detailed graph
 * @param detailedEdges    edges of the detailed graph
 * @param reducedVertices  vertices of the reduced graph
 * @param reducedEdges     edges of the reduced graph
 */
public record ReductionReport(int detailedVertices, int detailedEdges, int reducedVertices, int reducedEdges) {

    /**
     * Percentage of the vertices of the detailed graph that are not in the reduced graph.
     *
     * @return a value from 0 to 100; 0 when the detailed graph has no vertex
     */
    public double vertexReductionPercent() {
        if (detailedVertices == 0) {
            return 0.0;
        }
        return 100.0 * (detailedVertices - reducedVertices) / detailedVertices;
    }
}
