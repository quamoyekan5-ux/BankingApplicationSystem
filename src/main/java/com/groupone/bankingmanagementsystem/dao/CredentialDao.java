package com.groupone.bankingmanagementsystem.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

/** Data-access contract for salted customer PIN hashes. */
public interface CredentialDao {

    /**
     * Stores a newly generated PIN hash.
     *
     * @param connection transaction connection
     * @param customerId customer primary key
     * @param passwordHash encoded PBKDF2 hash
     */
    void insertCustomerHash(Connection connection, long customerId, String passwordHash) throws SQLException;

    /**
     * Reads the PIN hash for the account used at login.
     *
     * @param accountNumber login account number
     * @return stored hash, if present
     */
    Optional<String> findHashByAccountNumber(String accountNumber) throws SQLException;

    /**
     * Reads the PIN hash by customer id, used while changing a PIN.
     *
     * @param customerId customer primary key
     * @return stored hash, if present
     */
    Optional<String> findHashByCustomerId(long customerId) throws SQLException;

    /**
     * Replaces a PIN hash.
     *
     * @param connection transaction connection
     * @param customerId customer primary key
     * @param passwordHash new encoded hash
     * @return {@code true} when a row was updated
     */
    boolean updateCustomerHash(Connection connection, long customerId, String passwordHash) throws SQLException;
}
