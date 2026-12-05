package com.fitlife.dao;

import com.fitlife.db.DBConnection;
import com.fitlife.model.BaseEntity;
import com.fitlife.util.AppLogger;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Template implementation shared by every DAO.
 *
 * <p>Subclasses supply the SQL fragments and the row mapper; this class owns
 * the boilerplate: obtaining the connection, binding parameters to a
 * {@link PreparedStatement}, iterating the {@link ResultSet} and translating
 * {@link SQLException} into {@link DataAccessException}.</p>
 *
 * <p>Every statement is parameterised, so the application is not vulnerable to
 * SQL injection.</p>
 *
 * @param <T> the entity type
 * @author INFO5100 Final Project
 */
public abstract class AbstractDao<T extends BaseEntity> implements Dao<T> {

    /* ---------------------- subclass responsibilities -------------------- */

    /** @return the physical table name */
    protected abstract String tableName();

    /** @return the primary key column */
    protected abstract String idColumn();

    /** @return a {@code SELECT ... FROM ...} statement including any joins */
    protected abstract String selectSql();

    /**
     * Builds one entity from the current row.
     *
     * @param rs the result set, positioned on a row
     * @return the mapped entity
     * @throws SQLException when a column cannot be read
     */
    protected abstract T mapRow(ResultSet rs) throws SQLException;

    /** @return the default {@code ORDER BY} clause, or an empty string */
    protected String orderBy() {
        return " ORDER BY " + qualifiedId();
    }

    /** @return the id column, qualified with the table name */
    protected String qualifiedId() {
        return tableName() + "." + idColumn();
    }

    /* ------------------------------ plumbing ----------------------------- */

    protected Connection connection() throws SQLException {
        return DBConnection.getInstance().getConnection();
    }

    /**
     * Runs a query and maps every row.
     *
     * @param sql    the statement
     * @param params the bind values
     * @return the mapped rows, never {@code null}
     */
    protected List<T> query(String sql, Object... params) {
        List<T> results = new ArrayList<>();
        AppLogger.sql(sql);
        try (PreparedStatement ps = connection().prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(mapRow(rs));
                }
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Query failed on " + tableName() + ": " + ex.getMessage(), ex);
        }
        return results;
    }

    /**
     * Runs a query that is expected to return at most one row.
     *
     * @param sql    the statement
     * @param params the bind values
     * @return the single row, or {@code null}
     */
    protected T queryOne(String sql, Object... params) {
        List<T> rows = query(sql, params);
        return rows.isEmpty() ? null : rows.get(0);
    }

    /**
     * Runs an {@code INSERT}/{@code UPDATE}/{@code DELETE}.
     *
     * @param sql    the statement
     * @param params the bind values
     * @return the number of affected rows
     */
    protected int executeUpdate(String sql, Object... params) {
        AppLogger.sql(sql);
        try (PreparedStatement ps = connection().prepareStatement(sql)) {
            bind(ps, params);
            return ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Update failed on " + tableName() + ": " + ex.getMessage(), ex);
        }
    }

    /**
     * Runs an {@code INSERT} and returns the generated key.
     *
     * @param sql    the statement
     * @param params the bind values
     * @return the generated primary key, or {@code 0}
     */
    protected int executeInsert(String sql, Object... params) {
        AppLogger.sql(sql);
        try (PreparedStatement ps = connection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, params);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Insert failed on " + tableName() + ": " + ex.getMessage(), ex);
        }
    }

    /**
     * @param sql    a statement whose first column is a number
     * @param params the bind values
     * @return the value of the first column of the first row, or {@code 0}
     */
    protected long scalarLong(String sql, Object... params) {
        AppLogger.sql(sql);
        try (PreparedStatement ps = connection().prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0L;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Query failed on " + tableName() + ": " + ex.getMessage(), ex);
        }
    }

    /**
     * Binds parameters, converting {@code java.time} values, enums and
     * {@code null}s to the types JDBC understands.
     *
     * @param ps     the statement
     * @param params the values, in order
     * @throws SQLException when a value cannot be bound
     */
    protected void bind(PreparedStatement ps, Object... params) throws SQLException {
        if (params == null) {
            return;
        }
        for (int i = 0; i < params.length; i++) {
            Object value = params[i];
            int index = i + 1;
            if (value == null) {
                ps.setObject(index, null);
            } else if (value instanceof LocalDate) {
                ps.setDate(index, java.sql.Date.valueOf((LocalDate) value));
            } else if (value instanceof LocalDateTime) {
                ps.setTimestamp(index, java.sql.Timestamp.valueOf((LocalDateTime) value));
            } else if (value instanceof Enum<?>) {
                ps.setString(index, ((Enum<?>) value).name());
            } else if (value instanceof BigDecimal) {
                ps.setBigDecimal(index, (BigDecimal) value);
            } else if (value instanceof Boolean) {
                ps.setBoolean(index, (Boolean) value);
            } else {
                ps.setObject(index, value);
            }
        }
    }

    /* --------------------------- column helpers -------------------------- */

    protected static Integer nullableInt(ResultSet rs, String column) throws SQLException {
        int value = rs.getInt(column);
        return rs.wasNull() ? null : value;
    }

    protected static LocalDate localDate(ResultSet rs, String column) throws SQLException {
        java.sql.Date date = rs.getDate(column);
        return date == null ? null : date.toLocalDate();
    }

    protected static LocalDateTime localDateTime(ResultSet rs, String column) throws SQLException {
        java.sql.Timestamp timestamp = rs.getTimestamp(column);
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }

    /**
     * Reads a column that may not be present in the current result set
     * (joined display columns are optional in some queries).
     *
     * @param rs     the result set
     * @param column the column label
     * @return the value, or {@code null} when the column is absent
     */
    protected static String optionalString(ResultSet rs, String column) {
        try {
            return rs.getString(column);
        } catch (SQLException ex) {
            return null;
        }
    }

    /* ----------------------------- Dao methods --------------------------- */

    @Override
    public T findById(int id) {
        return queryOne(selectSql() + " WHERE " + qualifiedId() + " = ?", id);
    }

    @Override
    public List<T> findAll() {
        return query(selectSql() + orderBy());
    }

    @Override
    public boolean delete(int id) {
        return executeUpdate("DELETE FROM " + tableName()
                + " WHERE " + idColumn() + " = ?", id) > 0;
    }

    @Override
    public long count() {
        return scalarLong("SELECT COUNT(*) FROM " + tableName());
    }
}
