package com.example.navigation;

import com.example.graph.Graph;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** The three-dimensional navigation graph of the mall and everything attached to it. */
public final class NavigationGraph {

    private NavigationGraph() {
    }

    public static NavigationGraph from(NavigationData data) {
        throw new UnsupportedOperationException("USEI11 #356");
    }

    public Graph<NavVertex, NavEdge> originalGraph() { throw new UnsupportedOperationException(); }
    public Graph<NavVertex, NavEdge> referenceGraph() { throw new UnsupportedOperationException(); }
    public int connections(Graph<NavVertex, NavEdge> graph) { throw new UnsupportedOperationException(); }
    public int connectionCount(EdgeKind kind) { throw new UnsupportedOperationException(); }
    public List<ComponentInfo> components() { throw new UnsupportedOperationException(); }
    public List<String> unreachableSpaces() { throw new UnsupportedOperationException(); }
    public RemovalReport removal() { throw new UnsupportedOperationException(); }
    public List<DataIssue> issues() { throw new UnsupportedOperationException(); }
    public Collection<NavSpace> spaces() { throw new UnsupportedOperationException(); }
    public Optional<NavSpace> space(String id) { throw new UnsupportedOperationException(); }
    public NavVertex vertex(int id) { throw new UnsupportedOperationException(); }
    public Set<NavVertex> verticesOf(String spaceId) { throw new UnsupportedOperationException(); }
    public List<NavLocation> locations() { throw new UnsupportedOperationException(); }
    public List<NavLocation> entrancesOf(String spaceId) { throw new UnsupportedOperationException(); }
    public Optional<NavLocation> mainEntranceOf(String spaceId) { throw new UnsupportedOperationException(); }
    public List<NavLocation> robotStations() { throw new UnsupportedOperationException(); }
    public List<NavLocation> deliverySpots() { throw new UnsupportedOperationException(); }
    public Graph<NavVertex, NavEdge> internalMapOf(String spaceId) { throw new UnsupportedOperationException(); }
    public Set<String> linkedSpaces(String spaceId) { throw new UnsupportedOperationException(); }
    public List<String> brokenLinks() { throw new UnsupportedOperationException(); }
}
