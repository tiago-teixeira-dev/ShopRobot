package com.example.dao;

/**
 * How many products of a test catalogue were new and how many were already in the shop (USLP09).
 *
 * @param created products added to the catalogue, with the default price and stock
 * @param updated products that were already in the catalogue: their weight, volume and cooling
 *                were updated, their price and stock were kept (forum, 30/10)
 */
public record CatalogueSaveResult(int created, int updated) {
}
