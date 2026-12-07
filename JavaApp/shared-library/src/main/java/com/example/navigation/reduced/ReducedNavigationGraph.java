package com.example.navigation.reduced;

import com.example.graph.Graph;
import com.example.navigation.NavVertex;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

/**
 * The reduced navigation graph of USEI12 and the shortest-distance matrix between its vertices.
 *
 * <p>It is built once by {@link NavigationReducer} when the network is loaded and kept in memory while the
 * network does not change (AC7): the object cannot be changed after it is built.</p>
 *
 * <p>The matrix is symmetric (the graph is undirected) and its diagonal is 0, so only the cells above the
 * diagonal are kept, row after row, in one array of n x (n - 1) / 2 values: half of the memory of a full
 * n x n matrix (about 415 MB instead of 830 MB for the 10 189 vertices of the Large dataset).</p>
 */
public final class ReducedNavigationGraph {

    private final Graph<NavVertex, ReducedEdge> graph;
    private final Set<NavVertex> relevant;
    private final Map<NavVertex, Integer> index;
    private final double[] upperMatrix;
    private final ReductionReport report;

    /**
     * Creates the reduced graph. Built by {@link NavigationReducer}.
     *
     * @param graph       the reduced graph
     * @param relevant    the relevant vertices (the vertices of the graph)
     * @param index       the row (and column) of each vertex in the matrix, from 0 to n - 1
     * @param upperMatrix the cells above the diagonal of the matrix, row after row
     * @param report      the sizes of both graphs
     */
    ReducedNavigationGraph(Graph<NavVertex, ReducedEdge> graph, Set<NavVertex> relevant,
                           Map<NavVertex, Integer> index, double[] upperMatrix, ReductionReport report) {
        this.graph = graph;
        this.relevant = Collections.unmodifiableSet(relevant);
        this.index = Map.copyOf(index);
        this.upperMatrix = upperMatrix;
        this.report = report;
    }

    /**
     * The reduced graph: only the relevant vertices, each edge a real path of the detailed graph (AC1, AC4).
     *
     * @return an undirected graph of the ESINF lessons
     */
    public Graph<NavVertex, ReducedEdge> graph() {
        return graph;
    }

    /**
     * The relevant vertices kept in the reduced graph (AC2).
     *
     * @return the vertices, also those with no link
     */
    public Set<NavVertex> relevantVertices() {
        return relevant;
    }

    /**
     * Shortest distance between two vertices of the reduced graph, read from the matrix (AC6). O(1).
     *
     * @param from one vertex of the reduced graph
     * @param to   the other vertex
     * @return the distance in metres; 0 from a vertex to itself; {@link Double#POSITIVE_INFINITY} when they are
     * not connected
     * @throws IllegalArgumentException if a vertex is not in the reduced graph
     */
    public double distance(NavVertex from, NavVertex to) {
        int i = rowOf(from);
        int j = rowOf(to);
        if (i == j) {
            return 0.0;
        }
        return upperMatrix[(int) cell(Math.min(i, j), Math.max(i, j), index.size())];
    }

    /**
     * Sizes of both graphs and the reduction in vertices (AC8).
     *
     * @return the report
     */
    public ReductionReport report() {
        return report;
    }

    /**
     * Position of the cell (i, j), with i &lt; j, in the array of the cells above the diagonal: the rows before i
     * have n - 1, n - 2, ..., n - i cells, then j - i - 1 cells of row i come before it.
     *
     * @param i the row
     * @param j the column, greater than i
     * @param n the number of vertices
     * @return the position in the array
     */
    static long cell(int i, int j, int n) {
        return (long) i * (2L * n - i - 1) / 2 + (j - i - 1);
    }

    private int rowOf(NavVertex vertex) {
        Integer row = index.get(vertex);
        if (row == null) {
            throw new IllegalArgumentException("The vertex " + vertex + " is not in the reduced graph.");
        }
        return row;
    }
}
