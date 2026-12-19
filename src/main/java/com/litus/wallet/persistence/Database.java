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
        return DriverManager.getConnection(url);
    }

    public void initialize() throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS accounts (
                    id TEXT PRIMARY KEY,
                    name TEXT NOT NULL,
                    balance TEXT NOT NULL
                )
                """;

        try (Connection connection = connect();
            Statement statement = connection.createStatement()) {

            statement.executeUpdate(sql);
        }
    }
}
