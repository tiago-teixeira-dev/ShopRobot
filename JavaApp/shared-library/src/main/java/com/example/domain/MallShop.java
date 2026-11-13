package com.example.domain;

/**
 * A shop of the shopping mall, as the Merchant chooses it for the test catalogue (USLP09).
 *
 * <p>Several shops can have the same name (for example the two Worten shops of level 0,
 * "Loja 112" and "Loja 515"), so the level and the identifier in the map tell them apart
 * (forum, 30/10 and 02/11).</p>
 *
 * @param shopId   id of the shop in the database
 * @param name     name of the shop
 * @param level    level of the shop
 * @param sourceId identifier of the shop in the map file, for example "way/1368168053"
 */
public record MallShop(int shopId, String name, double level, String sourceId) {
}
