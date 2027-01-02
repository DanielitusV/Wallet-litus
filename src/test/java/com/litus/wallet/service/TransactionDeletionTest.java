package com.litus.wallet.service;

import com.litus.wallet.model.Account;
import com.litus.wallet.persistence.Database;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class TransactionDeletionTest {
    @TempDir
    public Path tempDir;

    private PersistentWalletService service;

    @BeforeEach
    public void setUp() throws Exception {
        service = new PersistentWalletService(
            new Database(tempDir.resolve("wallet.db"))
        );
    }

    @Test
    public void shouldReverseIncome() throws Exception {
        Account account= service.createAccount("Efectivo", BigDecimal.TEN);
        service.registerIncome(account, BigDecimal.TEN);
        deleteLatestTransaction();

        assertEquals(BigDecimal.TEN, balanceOf(account));
        assertEquals(0, service.getTransactions().size());
    }

    @Test
    public void shouldReverseExpense() throws Exception {
        Account account= service.createAccount("Efectivo", BigDecimal.TEN);
        service.registerExpense(account, BigDecimal.ONE, "Comida");
        deleteLatestTransaction();

        assertEquals(BigDecimal.TEN, balanceOf(account));
        assertEquals(0, service.getTransactions().size());
    }

    @Test
    public void shouldReverseTransfer() throws Exception {
        Account cash = service.createAccount("Efectivo", BigDecimal.TEN);
        Account bank = service.createAccount("BNB", BigDecimal.ZERO);

        service.transfer(cash, bank, BigDecimal.ONE);
        deleteLatestTransaction();

        assertEquals(BigDecimal.TEN, balanceOf(cash));
        assertEquals(BigDecimal.ZERO, balanceOf(bank));
        assertEquals(0, service.getTransactions().size());
    }

    @Test
    public void shouldRejectReversalWithInsufficientBalance() throws Exception {
        Account account = service.createAccount("Efectivo", BigDecimal.ZERO);

        service.registerIncome(account, BigDecimal.TEN);
        String incomeId = service.getTransactions().getFirst().getId();

        service.registerExpense(account, BigDecimal.TEN, "Comida");

        assertThrows(IllegalArgumentException.class, () -> {
            service.deleteTransaction(incomeId);
        });

        assertEquals(BigDecimal.ZERO, balanceOf(account));
        assertEquals(2, service.getTransactions().size());
    }

    @Test
    public void shouldRejectNonexistentTransaction() {
        assertThrows(IllegalArgumentException.class, () -> {
            service.deleteTransaction("invalid-id");
        });
    }

    private void deleteLatestTransaction() throws Exception {
        service.deleteTransaction(
            service.getTransactions().getFirst().getId()
        );
    }

    private BigDecimal balanceOf(Account account) throws Exception {
        return service.getAccounts().stream()
            .filter(a -> a.getId().equals(account.getId()))
            .findFirst()
            .orElseThrow()
            .getBalance();
    }
}