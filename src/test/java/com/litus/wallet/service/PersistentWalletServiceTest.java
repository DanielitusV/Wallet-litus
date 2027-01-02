package com.litus.wallet.service;

import com.litus.wallet.model.Account;
import com.litus.wallet.persistence.Database;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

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

    @Test
    public void shouldDeleteAccountWithBalanceAndTransactions() throws Exception {
        Path path = tempDir.resolve("wallet.db");

        PersistentWalletService service =
            new PersistentWalletService(new Database(path));

        Account cash = service.createAccount("Efectivo", new BigDecimal("100"));
        Account bank = service.createAccount("BNB", BigDecimal.ZERO);

        service.transfer(cash, bank, new BigDecimal("25"));
        service.registerIncome(bank, new BigDecimal("10"));

        service.deleteAccount(cash.getId());

        PersistentWalletService reopened =
            new PersistentWalletService(new Database(path));

        assertEquals(1, reopened.getAccounts().size());
        assertEquals(bank.getId(), reopened.getAccounts().getFirst().getId());
        assertEquals(new BigDecimal("35"),
            reopened.getAccounts().getFirst().getBalance());

        assertEquals(1, reopened.getTransactions().size());
    }

    @Test
    public void shouldRejectDeletionOfNonexistentAccount() throws Exception {
        PersistentWalletService service = new PersistentWalletService(
            new Database(tempDir.resolve("wallet.db"))
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> service.deleteAccount("invalid-id")
        );
    }

    @Test
    public void shouldRenameAccount() throws Exception {
        Path path = tempDir.resolve("wallet.db");
        PersistentWalletService service = new PersistentWalletService(new Database(path));

        Account account = service.createAccount("Efectivo", BigDecimal.TEN);
        service.registerIncome(account, BigDecimal.TEN);

        service.renameAccount(account.getId(), "Billerera");
        PersistentWalletService reopened = new PersistentWalletService(new Database(path));

        Account recovered = reopened.getAccounts().getFirst();

        assertEquals(account.getId(), recovered.getId());
        assertEquals("Billerera", recovered.getName());
        assertEquals(new BigDecimal("20"), recovered.getBalance());
        assertEquals(1, reopened.getTransactions().size());
    }

    @Test
    public void shouldRejectBlankAccountName() throws Exception {
        PersistentWalletService service = new PersistentWalletService(
            new Database(tempDir.resolve("wallet.db"))
        );

        Account account = service.createAccount("Efectivo", BigDecimal.ZERO);
        assertThrows(
            IllegalArgumentException.class,
            () -> service.renameAccount(account.getId(), " ")
        );

        assertEquals("Efectivo", service.getAccounts().getFirst().getName());
    }

    @Test
    public void shouldRejectRenameOfNonexistentAccount() throws Exception {
        PersistentWalletService service = new PersistentWalletService(
            new Database(tempDir.resolve("wallet.db"))
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> service.renameAccount("invalid-id", "BNB")
        );
    }
    
    @Test
    public void shouldUseCurrentBalanceForIncome() throws Exception {
        PersistentWalletService service = new PersistentWalletService(
            new Database(tempDir.resolve("wallet.db"))
        );

        Account account = service.createAccount("Efectivo", new BigDecimal("100"));

        service.registerIncome(account, new BigDecimal("50"));
        service.registerIncome(account, new BigDecimal("20"));

        assertEquals(
            new BigDecimal("170"),
            service.getAccounts().getFirst().getBalance()
        );
    }

    @Test
    public void shouldRejectExpenseUsingOutdatedBalance() throws Exception {
        PersistentWalletService service = new PersistentWalletService(
            new Database(tempDir.resolve("wallet.db"))
        );

        Account account = service.createAccount("Efectivo", new BigDecimal("100"));

        service.registerExpense(account, new BigDecimal("80"), "Comida");

        assertThrows(
            IllegalArgumentException.class,
            () -> service.registerExpense(account, new BigDecimal("50"), "Otros")
        );

        assertEquals(
            new BigDecimal("20"),
            service.getAccounts().getFirst().getBalance()
        );

        assertEquals(1, service.getTransactions().size());
    }

    @Test
    public void shouldTransferUsingCurrentBalances() throws Exception {
        PersistentWalletService service = new PersistentWalletService(
            new Database(tempDir.resolve("wallet.db"))
        );

        Account cash = service.createAccount("Efectivo", new BigDecimal("100"));
        Account bank = service.createAccount("BNB", BigDecimal.ZERO);

        service.transfer(cash, bank, new BigDecimal("30"));
        service.transfer(cash, bank, new BigDecimal("20"));

        BigDecimal cashBalance = service.getAccounts().stream()
            .filter(account -> account.getId().equals(cash.getId()))
            .findFirst().orElseThrow().getBalance();

        BigDecimal bankBalance = service.getAccounts().stream()
            .filter(account -> account.getId().equals(bank.getId()))
            .findFirst().orElseThrow().getBalance();

        assertEquals(new BigDecimal("50"), cashBalance);
        assertEquals(new BigDecimal("50"), bankBalance);
    }

    @Test
    public void shouldRejectOperationsOnDeletedAccount() throws Exception {
        PersistentWalletService service = new PersistentWalletService(
            new Database(tempDir.resolve("wallet.db"))
        );

        Account account = service.createAccount("Efectivo", BigDecimal.ZERO);
        service.deleteAccount(account.getId());

        assertThrows(
            IllegalArgumentException.class,
            () -> service.registerIncome(account, BigDecimal.TEN)
        );

        assertEquals(0, service.getAccounts().size());
        assertEquals(0, service.getTransactions().size());
    }
}
