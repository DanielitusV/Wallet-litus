package com.litus.wallet.model;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class TransactionTest {

    @Test
    public void shouldCreateIncome() {
        Transaction transaction = new Transaction(
                TransactionType.INCOME,
                new BigDecimal("100"),
                null
        );

        assertEquals(TransactionType.INCOME, transaction.getType());
        assertEquals(new BigDecimal("100"), transaction.getAmount());
    }

    @Test
    public void shouldRejectExpenseWithoutCategory() {
        assertThrows(IllegalArgumentException.class, () -> {
           new Transaction(
                TransactionType.EXPENSE,
                new BigDecimal("50"),
                null
           );
        });
    }
}
