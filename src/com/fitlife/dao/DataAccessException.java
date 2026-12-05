package com.fitlife.dao;

/**
 * Unchecked wrapper around {@link java.sql.SQLException}.
 *
 * <p>Wrapping the checked JDBC exception once, in the DAO layer, keeps the
 * service and Swing layers free of {@code try/catch(SQLException)} noise while
 * still surfacing a useful message to the user.</p>
 *
 * @author INFO5100 Final Project
 */
public class DataAccessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }

    public DataAccessException(String message) {
        super(message);
    }
}
