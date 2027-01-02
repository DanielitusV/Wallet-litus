package com.litus.wallet.service;

import com.litus.wallet.model.Account;
import com.litus.wallet.model.Transaction;
import com.litus.wallet.persistence.Database;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TransactionEditingTest {
    @TempDir
    Path tempDir;

    private PersistentWalletService service;

    @BeforeEach
    void setup() throws Exception {
        service = new PersistentWalletService(
            new Database(tempDir.resolve("wallet.db"))
        );
    }

    @Test
    void shouldCorrectExpense() throws Exception {
        Account account = service.createAccount(
            "Efectivo", new BigDecimal("100")
        );

        service.registerExpense(
            account, new BigDecimal("50"), "Comida"
        );

        Transaction original = service.getTransactions().getFirst();

        service.editTransaction(
            original.getId(),
            new BigDecimal("20"),
            "Transporte",
            account.getId(),
            null
        );

        Transaction updated = service.getTransactions().getFirst();

        assertEquals(original.getId(), updated.getId());
        assertEquals(original.getCreatedAt(), updated.getCreatedAt());
        assertEquals("Transporte", updated.getCategory());
        assertEquals(new BigDecimal("20"), updated.getAmount());
        assertEquals(new BigDecimal("80"), balance());
    }

    @Test
    void shouldRejectInvalidCorrection() throws Exception {
        Account account = service.createAccount(
            "Efectivo", new BigDecimal("100")
        );

        service.registerExpense(
            account, new BigDecimal("50"), "Comida"
        );

        Transaction original = service.getTransactions().getFirst();

        assertThrows(
            IllegalArgumentException.class,
            () -> service.editTransaction(
                original.getId(),
                new BigDecimal("200"),
                "Comida",
                account.getId(),
                null
            )
        );

        assertEquals(new BigDecimal("50"), balance());
        assertEquals(
            original.getAmount(),
            service.getTransactions().getFirst().getAmount()
        );
    }

    private BigDecimal balance() throws Exception {
        return service.getAccounts().getFirst().getBalance();
    }
}
