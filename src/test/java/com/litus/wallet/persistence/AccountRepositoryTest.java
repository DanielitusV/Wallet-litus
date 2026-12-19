package com.litus.wallet.persistence;

import com.litus.wallet.model.Account;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AccountRepositoryTest {
    @TempDir
    Path tempDir;

    @Test
    public void shouldSaveAndRecoverAccount() throws Exception {
        Database database = new Database(tempDir.resolve("test.db"));
        database.initialize();

        AccountRepository repository = new AccountRepository(database);
        Account account = new Account("Efectivo", new BigDecimal("500"));

        repository.save(account);
        Account recovered = repository.findById(account.getId()).orElseThrow();

        assertEquals(account.getId(), recovered.getId());
        assertEquals("Efectivo", recovered.getName());
        assertEquals(new BigDecimal("500"), recovered.getBalance());
    }

    @Test
    public void shouldUpdateExistingAccount() throws Exception {
        Database database = new Database(tempDir.resolve("test.db"));
        database.initialize();

        AccountRepository repository = new AccountRepository(database);
        Account account = new Account("Efectivo", new BigDecimal("500"));

        repository.save(account);
        account.deposit(new BigDecimal("100"));
        repository.save(account);

        Account recovered = repository.findById(account.getId()).orElseThrow();
        assertEquals(new BigDecimal("600"), recovered.getBalance());
    }

    @Test
    public void shouldFindAllAccounts() throws Exception {
        Database database = new Database(tempDir.resolve("test.db"));
        database.initialize();

        AccountRepository repository = new AccountRepository(database);
        Account first = new Account("Efectivo", new BigDecimal("500"));
        Account second = new Account("Ahorro", new BigDecimal("1000"));

        repository.save(first);
        repository.save(second);

        var accounts = repository.findAll();

        assertEquals(2, accounts.size());
        assertTrue(accounts.stream().anyMatch(a -> a.getId().equals(first.getId())));
        assertTrue(accounts.stream().anyMatch(a -> a.getId().equals(second.getId())));
    }
}
