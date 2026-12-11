package com.bootcamp.onlineschool.homework.model;

import java.util.Objects;

/**
 * Abstract base class for every person in the school (Exercise 7).
 */
public abstract class User {

    /** Required e-mail suffix (Exercise 2). */
    public static final String EMAIL_SUFFIX = "@school.edu";

    private String id;
    private String name;
    private String email;

    /**
     * Creates a user.
     *
     * @param id    unique identifier, must not be blank
     * @param name  display name, must not be blank
     * @param email e-mail address ending in {@value #EMAIL_SUFFIX}
     * @throws IllegalArgumentException if any value is invalid
     */
    protected User(String id, String name, String email) {
        setId(id);
        setName(name);
        setEmail(email);
    }

    /**
     * Checks an e-mail address: it must contain "@" and ".", and end with {@value #EMAIL_SUFFIX}.
     *
     * @param email the address to check (may be null)
     * @return true if valid
     */
    public static boolean isValidEmail(String email) {
        return email != null
                && email.contains("@")
                && email.contains(".")
                && email.endsWith(EMAIL_SUFFIX)
                && email.length() > EMAIL_SUFFIX.length();
    }

    /** @return the role of this user, e.g. "Student" or "Teacher" */
    public abstract String getRole();

    public String getId() {
        return id;
    }

    public void setId(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Id must not be blank");
        }
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name must not be blank");
        }
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (!isValidEmail(email)) {
            throw new IllegalArgumentException("Invalid email (must end with " + EMAIL_SUFFIX + "): " + email);
        }
        this.email = email;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return Objects.equals(id, ((User) o).id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), id);
    }

    @Override
    public String toString() {
        return getRole() + "{id='" + id + "', name='" + name + "', email='" + email + "'}";
    }
}
