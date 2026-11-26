package com.groupone.bankingmanagementsystem.model;

import java.time.LocalDateTime;

/** An authenticated bank administrator with system-wide management privileges. */
public final class Admin extends User {

    private final String username;
    private final LocalDateTime createdAt;

    /**
     * Creates an administrator.
     *
     * @param id admin primary key
     * @param username login name
     * @param fullName display name
     * @param createdAt creation time
     */
    public Admin(long id, String username, String fullName, LocalDateTime createdAt) {
        super(id, fullName, Role.ADMIN);
        this.username = username;
        this.createdAt = createdAt;
    }

    /** @return login name */
    public String getUsername() {
        return username;
    }

    /** @return creation time */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
