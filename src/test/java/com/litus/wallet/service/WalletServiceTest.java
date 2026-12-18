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

    @Test
    public void shouldTransferMoney() {
        Account savings = new Account ("Ahorro", new BigDecimal("50"));

        service.transfer(account, savings, new BigDecimal("30"));

        assertEquals(new BigDecimal("70"), account.getBalance());
        assertEquals(new BigDecimal("80"), savings.getBalance());
    }

    @Test
    public void shouldRejectTransferWithoutBalance() {
        Account savings = new Account("Ahorro", new BigDecimal("50"));

        assertThrows(IllegalArgumentException.class, () -> {
            service.transfer(account, savings, new BigDecimal("200"));
        });

        assertEquals(new BigDecimal("100"), account.getBalance());
        assertEquals(new BigDecimal("50"), savings.getBalance());
    }

    @Test
    public void shouldRejectSameAccountTransfer() {
        assertThrows(IllegalArgumentException.class, () -> {
           service.transfer(account, account, new BigDecimal("50"));
        });

        assertEquals(new BigDecimal("100"), account.getBalance());
    }

    @Test
    public void shouldRejectZeroTransfer() {
        Account savings = new Account("Ahorro", BigDecimal.ZERO);

        assertThrows(IllegalArgumentException.class, () -> {
            service.transfer(account, savings, BigDecimal.ZERO);
        });

        assertEquals(new BigDecimal("100"), account.getBalance());
        assertEquals(BigDecimal.ZERO, savings.getBalance());
    }
}
