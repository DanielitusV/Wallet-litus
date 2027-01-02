package com.litus.wallet.service;

import com.litus.wallet.model.Account;
import com.litus.wallet.model.Transaction;
import com.litus.wallet.model.TransactionType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WalletSummaryTest {
    @Test
    void usesLocalMonthBoundariesAndExcludesTransfers() {
        Account cash = new Account("Efectivo", BigDecimal.TEN);
        Account bank = new Account("Banco", BigDecimal.ONE);
        var movements = List.of(
            new Transaction("1", Instant.parse("2027-01-01T03:59:59Z"),
                TransactionType.INCOME, BigDecimal.TEN, null, null, cash),
            new Transaction("2", Instant.parse("2027-01-01T04:00:00Z"),
                TransactionType.INCOME, BigDecimal.ONE, null, null, bank),
            new Transaction("3", Instant.parse("2027-01-02T12:00:00Z"),
                TransactionType.TRANSFER, BigDecimal.ONE, null, cash, bank),
            new Transaction("4", Instant.parse("2027-02-01T03:59:59Z"),
                TransactionType.EXPENSE, BigDecimal.TEN, "Comida", cash, null),
            new Transaction("5", Instant.parse("2027-02-01T04:00:00Z"),
                TransactionType.EXPENSE, BigDecimal.ONE, "Otros", bank, null)
        );

        var summary = WalletSummary.forMonth(List.of(cash, bank), movements,
            YearMonth.of(2027, 1), ZoneId.of("America/La_Paz"));
        assertEquals(new WalletSummary(new BigDecimal("11"), BigDecimal.ONE, BigDecimal.TEN), summary);
    }
}
