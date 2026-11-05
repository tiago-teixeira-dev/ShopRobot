package com.example.indoor;

import java.util.List;

/**
 * Result of reading a GeoJSON map file (USEI06).
 *
 * @param features the eligible places (rooms and areas with a polygon and a unique id)
 * @param errors   one message per eligible place that could not be read
 */
public record MapReadResult(List<IndoorFeature> features, List<String> errors) {
}
