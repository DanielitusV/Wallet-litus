package com.litus.wallet.ui.common;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MoneyFormatterTest {
    @Test
    void acceptsLocalAmountsAndFormatsBolivianos() {
        assertEquals("Bs 12.50", MoneyFormatter.format(MoneyFormatter.positiveAmount(" 12,5 ")));
        assertEquals(new BigDecimal("0.01"), MoneyFormatter.positiveAmount("0.01"));
        assertEquals(new BigDecimal("0.00"), MoneyFormatter.initialBalance("0"));
    }

    @Test
    void rejectsInvalidInputWithoutRounding() {
        for (String value : new String[]{"", "1e4", "1,2.3", "1.001", "1.000", "abc", "-1"}) {
            assertThrows(IllegalArgumentException.class, () -> MoneyFormatter.initialBalance(value));
        }
        assertThrows(IllegalArgumentException.class, () -> MoneyFormatter.positiveAmount("0,00"));
        assertThrows(IllegalArgumentException.class, () -> MoneyFormatter.positiveAmount("-0.01"));
    }
}
