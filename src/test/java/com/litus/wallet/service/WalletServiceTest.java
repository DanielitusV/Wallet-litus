package com.litus.wallet.service;

import com.litus.wallet.model.Account;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;

public class WalletServiceTest {
    private Account account;
    private WalletService service;

    @BeforeEach
    public void setUp() {
        account = new Account("Danielitus", new BigDecimal("100"));
        service = new WalletService();
    }

    @Test
    public void shouldRegisterExpense() {
        service.registerExpense(
                account,
                new BigDecimal("30"),
                "Comida"
        );

        assertEquals(new BigDecimal("70"), account.getBalance());
    }

    @Test
    public void shouldRejectExpenseWithoutBalance() {
        assertThrows(IllegalArgumentException.class, () -> {
            service.registerExpense(
                    account,
                    new BigDecimal("200"),
                    "Comida"
            );
        });

        assertEquals(new BigDecimal("100"), account.getBalance());
    }

    @Test
    public void shouldRegisterIncome() {
        service.registerIncome(
                account,
                new BigDecimal("50")
        );

        assertEquals(new BigDecimal("150"), account.getBalance());
    }

    @Test
    public void shouldRejectNegativeIncome() {
        assertThrows(IllegalArgumentException.class, () -> {
            service.registerIncome(account, new BigDecimal("-50"));
        });

        assertEquals(new BigDecimal("100"), account.getBalance());
    }

    @Test
    public void shouldRejectZeroIncome() {
        assertThrows(IllegalArgumentException.class, () -> {
            service.registerIncome(account, BigDecimal.ZERO);
        });

        assertEquals(new BigDecimal("100"), account.getBalance());
    }
}
