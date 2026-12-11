package com.example.navigation.cleaning;

import com.example.navigation.NavEdge;

/**
 * One use of a segment in the cleaning tour (USEI16, D4): the segment itself, or a copy added by the
 * Eulerization ({@code repeated}).
 *
 * @param edge     the segment of the navigation graph
 * @param repeated true if this use is a copy added to make the map Eulerian
 */
public record EdgeUse(NavEdge edge, boolean repeated) {
}
