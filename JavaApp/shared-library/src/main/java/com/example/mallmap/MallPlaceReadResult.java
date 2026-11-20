package com.example.mallmap;

import java.util.List;

/**
 * Result of reading the shops, crafts, amenities and elevators of a map file (USLP07).
 *
 * @param places the places that can be imported, in the order of the file
 * @param errors one message per place that cannot be imported, naming the place and the reason
 */
public record MallPlaceReadResult(List<MallPlace> places, List<String> errors) {
}
