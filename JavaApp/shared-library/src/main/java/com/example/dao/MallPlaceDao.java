package com.example.dao;

import com.example.mallmap.MallPlace;

/**
 * Saves the shops, crafts, amenities and elevators imported from the map file (USLP07).
 */
public interface MallPlaceDao {

    /**
     * Saves one place on its main level, with its name, type, category and location point.
     * The level, the type and the category are created if they do not exist yet; a shop is saved
     * as an active shop, so it can sell products (forum 13/11). Two shops with the same name are
     * two different shops (USLP09, forum 02/11).
     *
     * @param locationId shopping location the place belongs to
     * @param place      the place to save
     * @return the id of the saved area
     * @throws DaoException if the place cannot be saved; nothing of it is saved in that case
     */
    int savePlace(int locationId, MallPlace place);
}
