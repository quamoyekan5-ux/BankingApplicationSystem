package com.groupone.bankingmanagementsystem.dao;

import com.groupone.bankingmanagementsystem.model.Customer;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** Data-access contract for customer records. */
public interface CustomerDao {

    /**
     * Inserts a customer using the supplied connection.
     *
     * @param connection active JDBC connection
     * @param customer customer to save
     * @return generated customer id
     * @throws SQLException on database failure
     */
    long insert(Connection connection, Customer customer) throws SQLException;

    /** @return customer with the given id, if present */
    Optional<Customer> findById(long customerId) throws SQLException;

    /** @return customer that owns the given account number, if present */
    Optional<Customer> findByAccountNumber(String accountNumber) throws SQLException;

    /** @return customer with the given e-mail, if present */
    Optional<Customer> findByEmail(String email) throws SQLException;

    /** @return customer with the given phone, if present */
    Optional<Customer> findByPhone(String phone) throws SQLException;

    /** @return all customers, newest first */
    List<Customer> findAll() throws SQLException;

    /**
     * Searches by name, e-mail, phone or account number.
     *
     * @param term search text; a blank term returns all customers
     * @return matching customers
     */
    List<Customer> search(String term) throws SQLException;

    /**
     * Updates the editable profile fields.
     *
     * @param connection active JDBC connection
     * @param customer customer containing the new values
     * @return {@code true} when a row was updated
     */
    boolean updateProfile(Connection connection, Customer customer) throws SQLException;
}
