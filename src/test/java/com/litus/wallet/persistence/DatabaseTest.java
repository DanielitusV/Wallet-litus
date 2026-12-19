package com.litus.wallet.persistence;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

public class DatabaseTest {
    @TempDir
    Path tempDir;

    @Test
    public void shouldConnectToDatabase() throws Exception {
        Database database = new Database(tempDir.resolve("test.db"));

        try (Connection connection = database.connect()) {
            assertFalse(connection.isClosed());
        }
    }

    @Test
    public void shouldCreateAccountsTable() throws Exception {
        Database database = new Database(tempDir.resolve("test.db"));

        database.initialize();

        try (Connection connection = database.connect();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(
                     "SELECT name FROM sqlite_master WHERE type = 'table' AND name = 'accounts'"
             )) {
            assertTrue(result.next());
            assertEquals("accounts", result.getString("name"));
        }
    }

    @Test
    public void shouldAllowMultipleInitializations() throws Exception {
        Database database = new Database(tempDir.resolve("test.db"));

        assertDoesNotThrow(() -> {
            database.initialize();
            database.initialize();
        });
    }
}
