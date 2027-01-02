package com.litus.wallet.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AccountTest {

    private Account account;

    @BeforeEach
    public void setUp() {
        account = new Account("Danielitus", new BigDecimal("100"));

    }

    @Test
    public void shouldDepositMoney() {
        account.deposit(new BigDecimal("50"));

        assertEquals(new BigDecimal("150"), account.getBalance());
    }

    @Test
    public void shouldWithdrawMoney() {
        boolean result = account.withdraw(new BigDecimal("30"));

        assertTrue(result);
        assertEquals(new BigDecimal("70"), account.getBalance());
    }

    @Test
    public void shouldRejectInsufficientBalance() {
        boolean result = account.withdraw(new BigDecimal("200"));

        assertFalse(result);
        assertEquals(new BigDecimal("100"), account.getBalance());
    }

    @Test
    public void shouldRejectNegativeDeposit() {
        account.deposit(new BigDecimal("-50"));

        assertEquals(new BigDecimal("100"), account.getBalance());
    }

    @Test
    public void shouldRejectNegativeInitialBalance() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Account("Danielitus", new BigDecimal("-50"));
                }
        );
    }

    @Test
    public void shouldGenerateUniqueIds() {
        Account first = new Account("Papu", BigDecimal.ZERO);
        Account second = new Account("Lince", BigDecimal.ZERO);

        assertNotNull(first.getId());
        assertNotEquals(first.getId(), second.getId());
    }
}
