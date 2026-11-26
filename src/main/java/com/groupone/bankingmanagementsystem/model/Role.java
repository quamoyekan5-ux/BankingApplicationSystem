package com.groupone.bankingmanagementsystem.model;

/** Roles used to enforce role-based access control (NFR-02). */
public enum Role {
    /** A bank customer who can manage only their own account. */
    CUSTOMER,
    /** An administrator who can manage customers and view all transactions. */
    ADMIN
}
