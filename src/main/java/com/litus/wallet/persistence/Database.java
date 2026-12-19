package com.litus.wallet.persistence;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {
    private final String url;

    public Database(Path path) {
        this.url = "jdbc:sqlite:" + path.toAbsolutePath();
    }

    public Connection connect() throws SQLException {
        Connection connection = DriverManager.getConnection(url);

        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        } catch (SQLException e) {
            connection.close();
            throw e;
        }

        return connection;
    }

    public void initialize() throws SQLException {
        String sqlAccounts = """
                CREATE TABLE IF NOT EXISTS accounts (
                    id TEXT PRIMARY KEY,
                    name TEXT NOT NULL,
                    balance TEXT NOT NULL
                )
                """;

        String sqlTransactions= """
                CREATE TABLE IF NOT EXISTS transactions (
                    id TEXT PRIMARY KEY,
                    type TEXT NOT NULL,
                    amount TEXT NOT NULL,
                    category TEXT,
                    from_account_id TEXT,
                    to_account_id TEXT,
                    created_at TEXT NOT NULL,
                    FOREIGN KEY (from_account_id) REFERENCES accounts(id),
                    FOREIGN KEY (to_account_id) REFERENCES accounts(id)
                )
                """;

        try (Connection connection = connect();
            Statement statement = connection.createStatement()) {

            statement.executeUpdate(sqlAccounts);
            statement.executeUpdate(sqlTransactions);
        }
    }

    public void inTransaction(SqlAction action) throws SQLException {
        try (Connection connection = connect()) {
            connection.setAutoCommit(false);

            try {
                action.execute(connection);
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            }
        }
    }

    @FunctionalInterface
    public interface SqlAction {
        void execute(Connection connection) throws SQLException;
    }
}
