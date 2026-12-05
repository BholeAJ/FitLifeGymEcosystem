package com.fitlife.dao;

import com.fitlife.model.Person;
import com.fitlife.model.enums.Gender;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Data access for the {@code person} table.
 *
 * @author INFO5100 Final Project
 */
public class PersonDao extends AbstractDao<Person> {

    @Override
    protected String tableName() {
        return "person";
    }

    @Override
    protected String idColumn() {
        return "person_id";
    }

    @Override
    protected String selectSql() {
        return "SELECT person_id, first_name, last_name, email, phone, "
                + "date_of_birth, gender, address, created_date FROM person";
    }

    @Override
    protected String orderBy() {
        return " ORDER BY last_name, first_name";
    }

    @Override
    protected Person mapRow(ResultSet rs) throws SQLException {
        Person person = new Person();
        person.setId(rs.getInt("person_id"));
        person.setFirstName(rs.getString("first_name"));
        person.setLastName(rs.getString("last_name"));
        person.setEmail(rs.getString("email"));
        person.setPhone(rs.getString("phone"));
        person.setDateOfBirth(localDate(rs, "date_of_birth"));
        person.setGender(Gender.fromDb(rs.getString("gender")));
        person.setAddress(rs.getString("address"));
        person.setCreatedDate(localDateTime(rs, "created_date"));
        return person;
    }

    @Override
    public Person insert(Person person) {
        int id = executeInsert(
                "INSERT INTO person (first_name, last_name, email, phone, "
                        + "date_of_birth, gender, address) VALUES (?,?,?,?,?,?,?)",
                person.getFirstName(), person.getLastName(), person.getEmail(),
                person.getPhone(), person.getDateOfBirth(), person.getGender(),
                person.getAddress());
        person.setId(id);
        return person;
    }

    @Override
    public boolean update(Person person) {
        return executeUpdate(
                "UPDATE person SET first_name = ?, last_name = ?, email = ?, phone = ?, "
                        + "date_of_birth = ?, gender = ?, address = ? WHERE person_id = ?",
                person.getFirstName(), person.getLastName(), person.getEmail(),
                person.getPhone(), person.getDateOfBirth(), person.getGender(),
                person.getAddress(), person.getId()) > 0;
    }

    /**
     * @param email the address to look for
     * @return the matching person, or {@code null}
     */
    public Person findByEmail(String email) {
        return queryOne(selectSql() + " WHERE email = ?", email);
    }

    /**
     * @param text a fragment of the name or e-mail address
     * @return every person whose name or e-mail contains {@code text}
     */
    public List<Person> search(String text) {
        String pattern = "%" + (text == null ? "" : text.trim()) + "%";
        return query(selectSql()
                        + " WHERE first_name LIKE ? OR last_name LIKE ? OR email LIKE ?"
                        + orderBy(),
                pattern, pattern, pattern);
    }
}
