package com.groupone.bankingmanagementsystem.dao;

import com.groupone.bankingmanagementsystem.model.Transfer;
import java.sql.Connection;
import java.sql.SQLException;

/** Data-access contract for grouping the two sides of a transfer. */
public interface TransferDao {

    /**
     * Inserts a transfer header using the supplied connection.
     *
     * @param connection transaction connection
     * @param transfer transfer to save
     */
    void insert(Connection connection, Transfer transfer) throws SQLException;
}
