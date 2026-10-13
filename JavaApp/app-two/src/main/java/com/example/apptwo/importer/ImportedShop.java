package com.example.apptwo.importer;

import java.util.List;

/**
 * A shop area read from the GeoJSON file, not yet saved in the database.
 *
 * @param sourceId    identifier of the element in the file (for example "way/123")
 * @param name        name of the shop
 * @param type        kind of shop, the value of the "shop" property (for example "clothes")
 * @param levelNumber level where the shop is
 * @param polygon     corners of the area, in order, without repeating the first one
 */
public record ImportedShop(String sourceId, String name, String type,
                           int levelNumber, List<Coordinate> polygon) {
}