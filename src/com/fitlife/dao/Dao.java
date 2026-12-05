package com.fitlife.dao;

import com.fitlife.model.BaseEntity;

import java.util.List;

/**
 * The CRUD contract every data-access object fulfils.
 *
 * <p>Declaring it as a generic interface means the Swing panels can be written
 * against {@code Dao<T>} instead of a concrete class, which is what lets one
 * abstract table panel drive eight different entity screens.</p>
 *
 * @param <T> the entity type handled by the implementation
 * @author INFO5100 Final Project
 */
public interface Dao<T extends BaseEntity> {

    /**
     * @param id the primary key
     * @return the matching record, or {@code null} when nothing matches
     */
    T findById(int id);

    /**
     * @return every record, in the implementation's natural order
     */
    List<T> findAll();

    /**
     * Inserts a new row and writes the generated key back into the entity.
     *
     * @param entity the record to store
     * @return the same instance, with its id populated
     */
    T insert(T entity);

    /**
     * @param entity the record to update, identified by its id
     * @return {@code true} when exactly one row changed
     */
    boolean update(T entity);

    /**
     * @param id the primary key of the row to remove
     * @return {@code true} when a row was removed
     */
    boolean delete(int id);

    /**
     * @return the number of rows in the table
     */
    long count();
}
