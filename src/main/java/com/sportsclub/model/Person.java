package com.sportsclub.model;

import com.sportsclub.exceptions.InvalidInputException;

/**
 * Abstract base class representing a person in the sports club
 * (such as a {@link Member} or a {@link Coach}).
 */
public abstract class Person implements Comparable<Person> {

    private int id;
    private String name;
    private String email;
    private String phone;

    /**
     * Constructs a new {@code Person} after validating all fields.
     *
     * @param id    unique positive identifier
     * @param name  full name (must not be blank)
     * @param email contact email (must contain '@')
     * @param phone contact phone number (must not be blank)
     * @throws InvalidInputException if any field fails validation
     */
    public Person(int id, String name, String email, String phone) throws InvalidInputException {
        setId(id);
        setName(name);
        setEmail(email);
        setPhone(phone);
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public final void setId(int id) throws InvalidInputException {
        if (id <= 0) {
            throw new InvalidInputException("ID must be greater than 0.");
        }
        this.id = id;
    }

    public final void setName(String name) throws InvalidInputException {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidInputException("Name cannot be empty.");
        }
        this.name = name.trim();
    }

    public final void setEmail(String email) throws InvalidInputException {
        if (email == null || email.trim().isEmpty() || !email.contains("@")) {
            throw new InvalidInputException("Email must contain '@'.");
        }
        this.email = email.trim();
    }

    public final void setPhone(String phone) throws InvalidInputException {
        if (phone == null || phone.trim().isEmpty()) {
            throw new InvalidInputException("Phone cannot be empty.");
        }
        this.phone = phone.trim();
    }

    /**
     * Returns the role label of this person (e.g., "Member" or "Coach").
     *
     * @return the person's role
     */
    public abstract String getRole();

    /**
     * Returns a formatted single-line summary of this person's details.
     *
     * @return formatted summary string
     */
    public abstract String getSummary();

    @Override
    public int compareTo(Person other) {
        if (other == null) {
            return 1;
        }
        int nameCompare = this.name.compareToIgnoreCase(other.name);
        return (nameCompare != 0) ? nameCompare : Integer.compare(this.id, other.id);
    }

    @Override
    public String toString() {
        return getSummary();
    }
}