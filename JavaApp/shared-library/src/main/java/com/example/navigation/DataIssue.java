package com.example.navigation;

/**
 * A problem found while reading the navigation files (AC5).
 *
 * @param file    name of the file, for example {@code edges.csv}
 * @param line    line of the file (the header is line 1); 0 when the problem is not in one line
 * @param type    invalid record or invalid reference
 * @param message what is wrong
 */
public record DataIssue(String file, int line, Type type, String message) {

    /** The two kinds of problem asked by the statement. */
    public enum Type {
        /** The row itself is wrong: bad number, missing value, repeated id... */
        INVALID_RECORD,
        /** The row points to a vertex or a space that does not exist. */
        INVALID_REFERENCE
    }

    @Override
    public String toString() {
        String where = line > 0 ? file + " line " + line : file;
        String kind = type == Type.INVALID_REFERENCE ? "invalid reference" : "invalid record";
        return where + ": " + kind + ": " + message;
    }
}
