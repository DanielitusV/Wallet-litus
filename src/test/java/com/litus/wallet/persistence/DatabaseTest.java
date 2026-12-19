package com.litus.wallet.persistence;

import com.litus.wallet.model.Account;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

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

    @Test
    public void shouldCommitTransaction() throws Exception {
        Database database = new Database(tempDir.resolve("commit.db"));
        database.initialize();

        AccountRepository repository = new AccountRepository(database);
        Account account = new Account("Efectivo", new BigDecimal("500"));

        database.inTransaction(connection -> {
            repository.save(connection, account);
        });

        assertTrue(repository.findById(account.getId()).isPresent());
    }

    @Test
    public void shouldRollbackTransactionOnFailure() throws Exception {
        Database database = new Database(tempDir.resolve("rollback.db"));
        database.initialize();

        AccountRepository repository = new AccountRepository(database);
        Account account = new Account("Ahorro", new BigDecimal("1000"));

        assertThrows(SQLException.class, () -> {
           database.inTransaction(connection -> {
               repository.save(connection,account);
               throw new SQLException("Error simulado");
           });
        });

        assertTrue(repository.findById(account.getId()).isEmpty());
    }
}
