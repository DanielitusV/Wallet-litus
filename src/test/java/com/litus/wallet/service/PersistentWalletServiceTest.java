package com.litus.wallet.service;

import com.litus.wallet.model.Account;
import com.litus.wallet.persistence.Database;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class PersistentWalletServiceTest {
    @TempDir
    Path tempDir;

    @Test
    public void shouldPersistFinancialOperations() throws Exception {
        Path path = tempDir.resolve("wallet.db");

        PersistentWalletService service = new PersistentWalletService(new Database(path));
        Account cash = service.createAccount("Efectivo", new BigDecimal("500"));
        Account savings = service.createAccount("Ahorro", new BigDecimal("100"));

        service.registerIncome(cash, new BigDecimal("100"));
        service.registerExpense(cash, new BigDecimal("30"), "Comida");
        service.transfer(cash, savings, new BigDecimal("50"));

        PersistentWalletService reopened = new PersistentWalletService(new Database(path));
        assertEquals(3, reopened.getTransactions().size());

        Account recoveredCash = reopened.getAccounts().stream()
                .filter(a -> a.getId().equals(cash.getId()))
                .findFirst()
                .orElseThrow();

        assertEquals(new BigDecimal("520"), recoveredCash.getBalance());
    }
}
