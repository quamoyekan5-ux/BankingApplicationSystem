package com.groupone.bankingmanagementsystem.model;

/**
 * Base class for all people who can authenticate with the application.
 *
 * <p>Encapsulation: fields are private and exposed through controlled getters. Inheritance:
 * {@link Customer} and {@link Admin} extend this class.</p>
 */
public abstract class User {

    private final long id;
    private final String fullName;
    private final Role role;

    /**
     * Creates a user.
     *
     * @param id database primary key
     * @param fullName display name
     * @param role security role
     */
    protected User(long id, String fullName, Role role) {
        this.id = id;
        this.fullName = fullName;
        this.role = role;
    }

    /** @return database primary key */
    public long getId() {
        return id;
    }

    /** @return display name */
    public String getFullName() {
        return fullName;
    }

    /** @return security role */
    public Role getRole() {
        return role;
    }
}
