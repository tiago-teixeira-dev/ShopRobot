package com.example.navigation;

/**
 * One connected part of the navigation graph (AC6).
 *
 * @param number   1 for the largest part, 2 for the next one...
 * @param vertices number of vertices
 * @param edges    number of connections (each segment counted once)
 * @param stations number of robot stations in the part
 */
public record ComponentInfo(int number, int vertices, int edges, int stations) {
}
