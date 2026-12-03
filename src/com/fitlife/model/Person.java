package com.fitlife.model;

import com.fitlife.model.enums.Gender;
import com.fitlife.util.DateUtil;

import java.time.LocalDate;

/**
 * Demographic identity of a human being in the ecosystem.
 *
 * <p>A person is deliberately separate from {@link UserAccount}: the same
 * individual could, in a later iteration, hold more than one account (for
 * example a trainer who is also a member).</p>
 *
 * @author INFO5100 Final Project
 */
public class Person extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private LocalDate dateOfBirth;
    private Gender gender = Gender.UNDISCLOSED;
    private String address;

    public Person() {
    }

    public Person(String firstName, String lastName, String email) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
    }

    /**
     * @return first and last name separated by a space
     */
    public String getFullName() {
        String first = firstName == null ? "" : firstName.trim();
        String last = lastName == null ? "" : lastName.trim();
        return (first + " " + last).trim();
    }

    /**
     * @return the person's age in whole years, or 0 when the date of birth is unknown
     */
    public int getAge() {
        return DateUtil.age(dateOfBirth);
    }

    @Override
    public String getDisplayName() {
        return getFullName();
    }

    @Override
    public String getAuditSummary() {
        return "Person " + getFullName() + " (#" + getId() + ")";
    }

    /* ------------------------------ accessors ---------------------------- */

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public Gender getGender() {
        return gender;
    }

    public void setGender(Gender gender) {
        this.gender = gender == null ? Gender.UNDISCLOSED : gender;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
