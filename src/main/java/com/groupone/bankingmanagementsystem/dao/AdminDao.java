package com.groupone.bankingmanagementsystem.dao;

import com.groupone.bankingmanagementsystem.model.Admin;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

/** Data-access contract for administrator records. */
public interface AdminDao {

    /**
     * Reads an administrator and password hash by user name.
     *
     * @param username login name
     * @return authentication record, if present
     */
    Optional<AdminAuth> findAuthByUsername(String username) throws SQLException;

    /**
     * Inserts an administrator.
     *
     * @param connection transaction connection
     * @param admin administrator to save
     * @return generated admin id
     */
    long insert(Connection connection, Admin admin) throws SQLException;
}
