package com.example.navigation;

import com.example.navigation.NavigationData.EdgeRecord;
import com.example.navigation.NavigationData.VertexSpace;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Reads and validates the five navigation files of a dataset (AC1, AC5): {@code spaces.csv},
 * {@code vertices.csv}, {@code edges.csv}, {@code vertex_spaces.csv} and {@code locations.csv}.
 *
 * <p>A file that cannot be read at all (missing, empty, a needed column absent) stops the reading with a
 * {@link NavigationReadException}. A wrong row does not stop it: the row is left out and reported as a
 * {@link DataIssue}. A row that points to a vertex or a space that does not exist is an invalid reference.</p>
 *
 * <p>The files are read in the order spaces, vertices, edges, vertex_spaces, locations, so that the
 * references of each row can be checked as soon as the row is read. Time: O(n) in the number of rows.</p>
 */
public final class NavigationReader {

    static final String SPACES = "spaces.csv";
    static final String VERTICES = "vertices.csv";
    static final String EDGES = "edges.csv";
    static final String VERTEX_SPACES = "vertex_spaces.csv";
    static final String LOCATIONS = "locations.csv";

    private NavigationReader() {
    }

    /**
     * Reads the five files of a dataset folder.
     *
     * @param folder folder with the five files
     * @return the valid rows and the problems found
     * @throws NavigationReadException if the folder or a file is missing, unreadable or empty
     */
    public static NavigationData read(Path folder) throws NavigationReadException {
        if (folder == null || !Files.isDirectory(folder)) {
            throw new NavigationReadException("The folder " + folder + " does not exist.");
        }
        return read(lines(folder, SPACES), lines(folder, VERTICES), lines(folder, EDGES),
                lines(folder, VERTEX_SPACES), lines(folder, LOCATIONS));
    }

    /**
     * Reads the five files already split into lines (the first line of each is the header).
     *
     * @throws NavigationReadException if a file has no header or a needed column is missing
     */
    public static NavigationData read(List<String> spaces, List<String> vertices, List<String> edges,
                                      List<String> vertexSpaces, List<String> locations)
            throws NavigationReadException {
        List<DataIssue> issues = new ArrayList<>();
        List<NavSpace> spaceRows = readSpaces(spaces, issues);
        List<NavVertex> vertexRows = readVertices(vertices, issues);

        Set<String> spaceIds = new HashSet<>();
        for (NavSpace space : spaceRows) {
            spaceIds.add(space.id());
        }
        Set<Integer> vertexIds = new HashSet<>();
        for (NavVertex vertex : vertexRows) {
            vertexIds.add(vertex.id());
        }

        List<EdgeRecord> edgeRows = readEdges(edges, vertexIds, spaceIds, issues);
        List<VertexSpace> vertexSpaceRows = readVertexSpaces(vertexSpaces, vertexIds, spaceIds, issues);
        List<NavLocation> locationRows = readLocations(locations, vertexIds, spaceIds, issues);
        return new NavigationData(spaceRows, vertexRows, edgeRows, vertexSpaceRows, locationRows, issues);
    }

    // ------------------------------------------------------------------ one reader per file

    private static List<NavSpace> readSpaces(List<String> lines, List<DataIssue> issues)
            throws NavigationReadException {
        Table t = new Table(SPACES, lines, "space_id", "osm_id", "name", "type", "level", "area_m2",
                "capacity_robots_per_min");
        List<NavSpace> rows = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (Row r : t.rows(issues)) {
            try {
                String id = r.text("space_id");
                String type = r.text("type");
                double level = r.number("level");
                double area = r.number("area_m2");
                int capacity = r.whole("capacity_robots_per_min");
                if (id.isEmpty() || type.isEmpty()) {
                    throw new RowException("space_id and type cannot be empty");
                }
                if (area < 0 || capacity < 0) {
                    throw new RowException("area_m2 and capacity_robots_per_min cannot be negative");
                }
                if (!seen.add(id)) {
                    throw new RowException("space " + id + " is repeated");
                }
                rows.add(new NavSpace(id, r.text("osm_id"), r.text("name"), type, level, area, capacity));
            } catch (RowException e) {
                issues.add(r.invalidRecord(e.getMessage()));
            }
        }
        return rows;
    }

    private static List<NavVertex> readVertices(List<String> lines, List<DataIssue> issues)
            throws NavigationReadException {
        Table t = new Table(VERTICES, lines, "vertex_id", "longitude", "latitude", "x_m", "y_m", "z_m", "level");
        List<NavVertex> rows = new ArrayList<>();
        Set<Integer> seen = new HashSet<>();
        for (Row r : t.rows(issues)) {
            try {
                int id = r.whole("vertex_id");
                NavVertex vertex = new NavVertex(id, r.number("longitude"), r.number("latitude"), r.number("x_m"),
                        r.number("y_m"), r.number("z_m"), r.number("level"));
                if (!seen.add(id)) {
                    throw new RowException("vertex " + id + " is repeated");
                }
                rows.add(vertex);
            } catch (RowException e) {
                issues.add(r.invalidRecord(e.getMessage()));
            }
        }
        return rows;
    }

    private static List<EdgeRecord> readEdges(List<String> lines, Set<Integer> vertexIds, Set<String> spaceIds,
                                              List<DataIssue> issues) throws NavigationReadException {
        Table t = new Table(EDGES, lines, "edge_id", "source_id", "target_id", "distance_m", "space_id",
                "other_space_id", "type");
        List<EdgeRecord> rows = new ArrayList<>();
        Set<Integer> seen = new HashSet<>();
        for (Row r : t.rows(issues)) {
            EdgeRecord edge;
            try {
                int id = r.whole("edge_id");
                int source = r.whole("source_id");
                int target = r.whole("target_id");
                double distance = r.number("distance_m");
                String space = r.text("space_id");
                String other = r.text("other_space_id");
                String type = r.text("type");
                if (distance <= 0) {
                    throw new RowException("distance_m must be more than 0 but is " + r.text("distance_m"));
                }
                if (source == target) {
                    throw new RowException("the segment starts and ends in vertex " + source);
                }
                if (space.isEmpty()) {
                    throw new RowException("space_id cannot be empty");
                }
                if (!type.equals("horizontal") && !type.equals("vertical")) {
                    throw new RowException("type must be horizontal or vertical but is '" + type + "'");
                }
                if (!seen.add(id)) {
                    throw new RowException("edge " + id + " is repeated");
                }
                edge = new EdgeRecord(r.line(), id, source, target, distance, space, other, type.equals("vertical"));
            } catch (RowException e) {
                issues.add(r.invalidRecord(e.getMessage()));
                continue;
            }
            boolean valid = true;
            valid &= checkVertex(r, edge.source(), vertexIds, issues);
            valid &= checkVertex(r, edge.target(), vertexIds, issues);
            valid &= checkSpace(r, edge.spaceId(), spaceIds, issues);
            if (!edge.otherSpaceId().isEmpty()) {
                valid &= checkSpace(r, edge.otherSpaceId(), spaceIds, issues);
            }
            if (valid) {
                rows.add(edge);
            }
        }
        return rows;
    }

    private static List<VertexSpace> readVertexSpaces(List<String> lines, Set<Integer> vertexIds,
                                                      Set<String> spaceIds, List<DataIssue> issues)
            throws NavigationReadException {
        Table t = new Table(VERTEX_SPACES, lines, "vertex_id", "space_id");
        Set<VertexSpace> rows = new LinkedHashSet<>();
        for (Row r : t.rows(issues)) {
            VertexSpace row;
            try {
                String space = r.text("space_id");
                if (space.isEmpty()) {
                    throw new RowException("space_id cannot be empty");
                }
                row = new VertexSpace(r.whole("vertex_id"), space);
            } catch (RowException e) {
                issues.add(r.invalidRecord(e.getMessage()));
                continue;
            }
            boolean valid = checkVertex(r, row.vertexId(), vertexIds, issues);
            valid &= checkSpace(r, row.spaceId(), spaceIds, issues);
            if (valid) {
                rows.add(row); // the same vertex and space twice is the same fact: kept once
            }
        }
        return new ArrayList<>(rows);
    }

    private static List<NavLocation> readLocations(List<String> lines, Set<Integer> vertexIds, Set<String> spaceIds,
                                                   List<DataIssue> issues) throws NavigationReadException {
        Table t = new Table(LOCATIONS, lines, "location_id", "type", "vertex_id", "space_id");
        List<NavLocation> rows = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (Row r : t.rows(issues)) {
            NavLocation location;
            try {
                String id = r.text("location_id");
                String type = r.text("type");
                String space = r.text("space_id");
                int vertex = r.whole("vertex_id");
                if (id.isEmpty() || space.isEmpty()) {
                    throw new RowException("location_id and space_id cannot be empty");
                }
                LocationType locationType = LocationType.fromFile(type)
                        .orElseThrow(() -> new RowException("type '" + type + "' is not entrance, main_entrance, "
                                + "robot_station or delivery_spot"));
                if (!seen.add(id)) {
                    throw new RowException("location " + id + " is repeated");
                }
                location = new NavLocation(id, locationType, vertex, space);
            } catch (RowException e) {
                issues.add(r.invalidRecord(e.getMessage()));
                continue;
            }
            boolean valid = checkVertex(r, location.vertexId(), vertexIds, issues);
            valid &= checkSpace(r, location.spaceId(), spaceIds, issues);
            if (valid) {
                rows.add(location);
            }
        }
        return rows;
    }

    private static boolean checkVertex(Row r, int vertexId, Set<Integer> vertexIds, List<DataIssue> issues) {
        if (vertexIds.contains(vertexId)) {
            return true;
        }
        issues.add(r.invalidReference("vertex " + vertexId + " does not exist"));
        return false;
    }

    private static boolean checkSpace(Row r, String spaceId, Set<String> spaceIds, List<DataIssue> issues) {
        if (spaceIds.contains(spaceId)) {
            return true;
        }
        issues.add(r.invalidReference("space " + spaceId + " does not exist"));
        return false;
    }

    // ------------------------------------------------------------------ files and rows

    private static List<String> lines(Path folder, String name) throws NavigationReadException {
        Path file = folder.resolve(name);
        if (!Files.isRegularFile(file)) {
            throw new NavigationReadException("The file " + name + " is missing in " + folder + ".");
        }
        try {
            return Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new NavigationReadException("The file " + name + " cannot be read: " + e.getMessage(), e);
        }
    }

    /** A wrong value in a row; becomes an invalid record. */
    private static final class RowException extends Exception {
        RowException(String message) {
            super(message);
        }
    }

    /** One row of a file, with the columns found by name. */
    private static final class Row {
        private final String file;
        private final int line;
        private final List<String> fields;
        private final Map<String, Integer> columns;

        Row(String file, int line, List<String> fields, Map<String, Integer> columns) {
            this.file = file;
            this.line = line;
            this.fields = fields;
            this.columns = columns;
        }

        int line() {
            return line;
        }

        String text(String column) {
            return fields.get(columns.get(column)).trim();
        }

        int whole(String column) throws RowException {
            String value = text(column);
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                throw new RowException(column + " '" + value + "' is not a whole number");
            }
        }

        double number(String column) throws RowException {
            String value = text(column);
            try {
                double number = Double.parseDouble(value);
                if (Double.isNaN(number) || Double.isInfinite(number)) {
                    throw new NumberFormatException();
                }
                return number;
            } catch (NumberFormatException e) {
                throw new RowException(column + " '" + value + "' is not a number");
            }
        }

        DataIssue invalidRecord(String message) {
            return new DataIssue(file, line, DataIssue.Type.INVALID_RECORD, message);
        }

        DataIssue invalidReference(String message) {
            return new DataIssue(file, line, DataIssue.Type.INVALID_REFERENCE, message);
        }
    }

    /** The lines of one file: the header gives the column positions. */
    private static final class Table {
        private final String file;
        private final List<String> lines;
        private final int headerIndex;
        private final Map<String, Integer> columns = new HashMap<>();
        private final int width;

        Table(String file, List<String> lines, String... needed) throws NavigationReadException {
            this.file = file;
            this.lines = lines;
            int header = -1;
            for (int i = 0; lines != null && i < lines.size(); i++) {
                if (!lines.get(i).isBlank()) {
                    header = i;
                    break;
                }
            }
            if (header < 0) {
                throw new NavigationReadException("The file " + file + " is empty: it has no header line.");
            }
            this.headerIndex = header;
            String first = lines.get(header);
            if (first.startsWith("﻿")) {
                first = first.substring(1);
            }
            List<String> names = CsvLine.split(first);
            this.width = names.size();
            for (int i = 0; i < names.size(); i++) {
                columns.putIfAbsent(names.get(i).trim(), i);
            }
            for (String column : needed) {
                if (!columns.containsKey(column)) {
                    throw new NavigationReadException("The file " + file + " has no column " + column + ".");
                }
            }
        }

        /** The rows with the right number of columns; a row with another number is reported and skipped. */
        List<Row> rows(List<DataIssue> issues) {
            List<Row> rows = new ArrayList<>();
            for (int i = headerIndex + 1; i < lines.size(); i++) {
                String text = lines.get(i);
                if (text.isBlank()) {
                    continue;
                }
                List<String> fields = CsvLine.split(text);
                if (fields.size() != width) {
                    issues.add(new DataIssue(file, i + 1, DataIssue.Type.INVALID_RECORD,
                            "it has " + fields.size() + " columns but the header has " + width));
                    continue;
                }
                rows.add(new Row(file, i + 1, fields, columns));
            }
            return rows;
        }
    }
}
