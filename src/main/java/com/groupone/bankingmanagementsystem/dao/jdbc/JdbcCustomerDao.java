package com.groupone.bankingmanagementsystem.dao.jdbc;

import com.groupone.bankingmanagementsystem.dao.CustomerDao;
import com.groupone.bankingmanagementsystem.model.Customer;
import com.groupone.bankingmanagementsystem.util.DBConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** JDBC implementation of {@link CustomerDao}; every query is parameterised. */
public final class JdbcCustomerDao implements CustomerDao {

    /** Explicit columns avoid ambiguity when customers are joined to accounts. */
    private static final String COLUMNS =
            "c.customer_id, c.first_name, c.last_name, c.phone, c.email, c.address, "
            + "c.date_of_birth, c.gender, c.occupation, c.created_at";

    /** {@inheritDoc} */
    @Override
    public long insert(Connection connection, Customer customer) throws SQLException {
        String sql = "INSERT INTO customers "
                + "(first_name, last_name, phone, email, address, date_of_birth, gender, occupation) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, customer.getFirstName());
            statement.setString(2, customer.getLastName());
            statement.setString(3, customer.getPhone());
            statement.setString(4, customer.getEmail());
            statement.setString(5, customer.getAddress());
            statement.setDate(6, customer.getDateOfBirth() == null
                    ? null : Date.valueOf(customer.getDateOfBirth()));
            statement.setString(7, customer.getGender());
            statement.setString(8, customer.getOccupation());
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
        }
        throw new SQLException("Customer insert did not return an id.");
    }

    /** {@inheritDoc} */
    @Override
    public Optional<Customer> findById(long customerId) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM customers c WHERE c.customer_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, customerId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.empty();
            }
        }
    }

    /** {@inheritDoc} */
    @Override
    public Optional<Customer> findByAccountNumber(String accountNumber) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM customers c "
                + "JOIN accounts a ON a.customer_id = c.customer_id "
                + "WHERE a.account_number = ? LIMIT 1";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, accountNumber);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.empty();
            }
        }
    }

    /** {@inheritDoc} */
    @Override
    public Optional<Customer> findByEmail(String email) throws SQLException {
        return findByColumn("c.email", email);
    }

    /** {@inheritDoc} */
    @Override
    public Optional<Customer> findByPhone(String phone) throws SQLException {
        return findByColumn("c.phone", phone);
    }

    /** {@inheritDoc} */
    @Override
    public List<Customer> findAll() throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM customers c ORDER BY c.customer_id DESC";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            return readAll(result);
        }
    }

    /** {@inheritDoc} */
    @Override
    public List<Customer> search(String term) throws SQLException {
        if (term == null || term.isBlank()) {
            return findAll();
        }

        String sql = "SELECT DISTINCT " + COLUMNS + " FROM customers c "
                + "LEFT JOIN accounts a ON a.customer_id = c.customer_id "
                + "WHERE c.first_name LIKE ? OR c.last_name LIKE ? OR c.email LIKE ? "
                + "OR c.phone LIKE ? OR a.account_number LIKE ? "
                + "ORDER BY c.customer_id DESC";
        String pattern = "%" + term.trim() + "%";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int index = 1; index <= 5; index++) {
                statement.setString(index, pattern);
            }
            try (ResultSet result = statement.executeQuery()) {
                return readAll(result);
            }
        }
    }

    /** {@inheritDoc} */
    @Override
    public boolean updateProfile(Connection connection, Customer customer) throws SQLException {
        String sql = "UPDATE customers SET phone = ?, email = ?, address = ?, occupation = ? "
                + "WHERE customer_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, customer.getPhone());
            statement.setString(2, customer.getEmail());
            statement.setString(3, customer.getAddress());
            statement.setString(4, customer.getOccupation());
            statement.setLong(5, customer.getId());
            return statement.executeUpdate() == 1;
        }
    }

    /**
     * Shared lookup for a single indexed column.
     *
     * @param columnName trusted column name chosen inside this class
     * @param value user-supplied value bound as a parameter
     * @return matching customer, if present
     */
    private Optional<Customer> findByColumn(String columnName, String value) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM customers c WHERE " + columnName + " = ? LIMIT 1";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, value);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.empty();
            }
        }
    }

    /**
     * Converts every row in a result set into customer objects.
     *
     * @param result current result set
     * @return list of customers
     */
    private List<Customer> readAll(ResultSet result) throws SQLException {
        List<Customer> customers = new ArrayList<>();
        while (result.next()) {
            customers.add(map(result));
        }
        return customers;
    }

    /**
     * Maps one result row to a customer model object.
     *
     * @param result current result set
     * @return mapped customer
     */
    private Customer map(ResultSet result) throws SQLException {
        Date birthDate = result.getDate("date_of_birth");
        Timestamp created = result.getTimestamp("created_at");
        return new Customer(
                result.getLong("customer_id"),
                result.getString("first_name"),
                result.getString("last_name"),
                result.getString("phone"),
                result.getString("email"),
                result.getString("address"),
                birthDate == null ? null : birthDate.toLocalDate(),
                result.getString("gender"),
                result.getString("occupation"),
                created == null ? null : created.toLocalDateTime());
    }
}
