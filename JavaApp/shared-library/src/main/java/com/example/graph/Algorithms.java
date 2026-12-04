package com.example.graph;

import com.example.graph.map.MapGraph;
import com.example.graph.matrix.MatrixGraph;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.LinkedList;
import java.util.function.BinaryOperator;

/**
 *
 * @author DEI-ISEP
 *
 */
public class Algorithms {

    /**
     * Finds the connected parts of an undirected graph (USEI11). Time O(V + E), memory O(V).
     *
     * @param g Graph instance, undirected
     * @return one list of vertices per connected part, in the order of the first vertex of each part
     */
    public static <V, E> List<List<V>> connectedComponents(Graph<V, E> g) {

        List<List<V>> parts = new ArrayList<>();
        Set<V> visited = new HashSet<>();

        for (V start : g.vertices()) {
            if (visited.contains(start))
                continue;

            // Breadth-first search with an explicit queue (a recursive search would overflow the stack
            // on the large datasets) and a hash set instead of g.key(), which is O(V) in the lessons' graph.
            List<V> part = new ArrayList<>();
            ArrayDeque<V> queue = new ArrayDeque<>();
            visited.add(start);
            queue.add(start);
            while (!queue.isEmpty()) {
                V current = queue.poll();
                part.add(current);
                for (V next : g.adjVertices(current)) {
                    if (visited.add(next))
                        queue.add(next);
                }
            }
            parts.add(part);
        }

        return parts;
    }

    /**
     * Minimum spanning forest of an undirected graph with Kruskal's algorithm (USEI14): one minimum spanning tree
     * per connected part, so a disconnected graph needs no extra work.
     *
     * <p>The edges are sorted with {@code ce} (smallest first) and each one is taken when it joins two vertices
     * that are not connected yet; a {@link UnionFind} answers "connected yet?" in almost O(1). The undirected
     * graph of the lessons keeps every edge in both directions: the second direction always finds its two
     * vertices already joined, so it is never taken twice. Time O(E log E), memory O(V + E).</p>
     *
     * @param g  Graph instance, undirected; it is not changed
     * @param ce comparator between elements of type E: smaller first. To get always the same forest when there
     *           are ties, it must order every pair of different edges
     * @return a new undirected graph with every vertex of g and only the edges of the forest
     * @throws IllegalArgumentException if g is directed
     */
    public static <V, E> Graph<V, E> kruskal(Graph<V, E> g, Comparator<E> ce) {

        if (g.isDirected())
            throw new IllegalArgumentException("Kruskal needs an undirected graph");

        Graph<V, E> forest = new MapGraph<>(false);
        for (V vert : g.vertices())
            forest.addVertex(vert);

        List<Edge<V, E>> edges = new ArrayList<>(g.edges());
        edges.sort((a, b) -> ce.compare(a.getWeight(), b.getWeight()));

        UnionFind<V> joined = new UnionFind<>(g.vertices());
        for (Edge<V, E> edge : edges) {
            if (joined.union(edge.getVOrig(), edge.getVDest()))
                forest.addEdge(edge.getVOrig(), edge.getVDest(), edge.getWeight());
        }
        return forest;
    }

    /** Performs breadth-first search of a Graph starting in a vertex
     *
     * @param g Graph instance
     * @param vert vertex that will be the source of the search
     * @return a LinkedList with the vertices of breadth-first search
     */
    public static <V, E> LinkedList<V> BreadthFirstSearch(Graph<V, E> g, V vert) {

        throw new UnsupportedOperationException("Not supported yet.");
    }

    /** Performs depth-first search starting in a vertex
     *
     * @param g Graph instance
     * @param vOrig vertex of graph g that will be the source of the search
     * @param visited set of previously visited vertices
     * @param qdfs return LinkedList with vertices of depth-first search
     */
    private static <V, E> void DepthFirstSearch(Graph<V, E> g, V vOrig, boolean[] visited, LinkedList<V> qdfs) {

        throw new UnsupportedOperationException("Not supported yet.");
    }

    /** Performs depth-first search starting in a vertex
     *
     * @param g Graph instance
     * @param vert vertex of graph g that will be the source of the search

     * @return a LinkedList with the vertices of depth-first search
     */
    public static <V, E> LinkedList<V> DepthFirstSearch(Graph<V, E> g, V vert) {

        throw new UnsupportedOperationException("Not supported yet.");
    }

    /** Returns all paths from vOrig to vDest
     *
     * @param g       Graph instance
     * @param vOrig   Vertex that will be the source of the path
     * @param vDest   Vertex that will be the end of the path
     * @param visited set of discovered vertices
     * @param path    stack with vertices of the current path (the path is in reverse order)
     * @param paths   ArrayList with all the paths (in correct order)
     */
    private static <V, E> void allPaths(Graph<V, E> g, V vOrig, V vDest, boolean[] visited,
                                        LinkedList<V> path, ArrayList<LinkedList<V>> paths) {

        throw new UnsupportedOperationException("Not supported yet.");
    }

    /** Returns all paths from vOrig to vDest
     *
     * @param g     Graph instance
     * @param vOrig information of the Vertex origin
     * @param vDest information of the Vertex destination
     * @return paths ArrayList with all paths from vOrig to vDest
     */
    public static <V, E> ArrayList<LinkedList<V>> allPaths(Graph<V, E> g, V vOrig, V vDest) {

        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * Computes shortest-path distance from a source vertex to all reachable
     * vertices of a graph g with non-negative edge weights
     * This implementation uses Dijkstra's algorithm
     *
     * @param g        Graph instance
     * @param vOrig    Vertex that will be the source of the path
     * @param visited  set of previously visited vertices
     * @param pathKeys minimum path vertices keys
     * @param dist     minimum distances
     */
    private static <V, E> void shortestPathDijkstra(Graph<V, E> g, V vOrig,
                                                    Comparator<E> ce, BinaryOperator<E> sum, E zero,
                                                    boolean[] visited, V [] pathKeys, E [] dist) {
        
        throw new UnsupportedOperationException("Not supported yet.");
    }

   
    /** Shortest-path between two vertices
     *
     * @param g graph
     * @param vOrig origin vertex
     * @param vDest destination vertex
     * @param ce comparator between elements of type E
     * @param sum sum two elements of type E
     * @param zero neutral element of the sum in elements of type E
     * @param shortPath returns the vertices which make the shortest path
     * @return if vertices exist in the graph and are connected, true, false otherwise
     */
    public static <V, E> E shortestPath(Graph<V, E> g, V vOrig, V vDest,
                                        Comparator<E> ce, BinaryOperator<E> sum, E zero,
                                        LinkedList<V> shortPath) {

        throw new UnsupportedOperationException("Not supported yet.");
    }

    /** Shortest-path between a vertex and all other vertices
     *
     * @param g graph
     * @param vOrig start vertex
     * @param ce comparator between elements of type E
     * @param sum sum two elements of type E
     * @param zero neutral element of the sum in elements of type E
     * @param paths returns all the minimum paths
     * @param dists returns the corresponding minimum distances
     * @return if vOrig exists in the graph true, false otherwise
     */
    public static <V, E> boolean shortestPaths(Graph<V, E> g, V vOrig,
                                               Comparator<E> ce, BinaryOperator<E> sum, E zero,
                                               ArrayList<LinkedList<V>> paths, ArrayList<E> dists) {

        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * Extracts from pathKeys the minimum path between voInf and vdInf
     * The path is constructed from the end to the beginning
     *
     * @param g        Graph instance
     * @param vOrig    information of the Vertex origin
     * @param vDest    information of the Vertex destination
     * @param pathKeys minimum path vertices keys
     * @param path     stack with the minimum path (correct order)
     */
    private static <V, E> void getPath(Graph<V, E> g, V vOrig, V vDest,
                                       V [] pathKeys, LinkedList<V> path) {

        throw new UnsupportedOperationException("Not supported yet.");
    }

    /** Calculates the minimum distance graph using Floyd-Warshall
     * 
     * @param g initial graph
     * @param ce comparator between elements of type E
     * @param sum sum two elements of type E
     * @return the minimum distance graph
     */
    public static <V,E> MatrixGraph <V,E> minDistGraph(Graph <V,E> g, Comparator<E> ce, BinaryOperator<E> sum) {
        
        throw new UnsupportedOperationException("Not supported yet.");
    }

}