package com.groupone.bankingmanagementsystem.dao;

import com.groupone.bankingmanagementsystem.model.Admin;

/** Combines an admin record with its stored password hash for authentication. */
public final class AdminAuth {

    private final Admin admin;
    private final String passwordHash;

    /**
     * Creates an authentication record.
     *
     * @param admin administrator
     * @param passwordHash encoded password hash
     */
    public AdminAuth(Admin admin, String passwordHash) {
        this.admin = admin;
        this.passwordHash = passwordHash;
    }

    /** @return administrator */
    public Admin getAdmin() {
        return admin;
    }

    /** @return stored password hash */
    public String getPasswordHash() {
        return passwordHash;
    }
}
