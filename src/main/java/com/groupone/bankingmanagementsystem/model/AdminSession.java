package com.groupone.bankingmanagementsystem.model;

import java.time.LocalDateTime;

/** Immutable record of a successfully authenticated administrator session. */
public final class AdminSession {

    private final Admin admin;
    private final LocalDateTime loginAt;

    /**
     * Creates an admin session.
     *
     * @param admin authenticated administrator
     * @param loginAt authentication time
     */
    public AdminSession(Admin admin, LocalDateTime loginAt) {
        this.admin = admin;
        this.loginAt = loginAt;
    }

    /** @return authenticated administrator */
    public Admin getAdmin() {
        return admin;
    }

    /** @return login time */
    public LocalDateTime getLoginAt() {
        return loginAt;
    }

    /** @return administrator user name */
    public String getUsername() {
        return admin.getUsername();
    }
}
