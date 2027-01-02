package com.litus.wallet.service;

import com.litus.wallet.model.Account;
import com.litus.wallet.model.Transaction;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;

public record WalletSummary(BigDecimal balance, BigDecimal income, BigDecimal expenses) {
    public static WalletSummary forMonth(List<Account> accounts, List<Transaction> transactions,
                                         YearMonth month, ZoneId zone) {
        BigDecimal balance = accounts.stream().map(Account::getBalance)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal income = BigDecimal.ZERO;
        BigDecimal expenses = BigDecimal.ZERO;
        var start = month.atDay(1).atStartOfDay(zone).toInstant();
        var end = month.plusMonths(1).atDay(1).atStartOfDay(zone).toInstant();
        for (Transaction transaction : transactions) {
            var date = transaction.getCreatedAt();
            if (date.isBefore(start) || !date.isBefore(end)) {
                continue;
            }
            switch (transaction.getType()) {
                case INCOME -> income = income.add(transaction.getAmount());
                case EXPENSE -> expenses = expenses.add(transaction.getAmount());
                case TRANSFER -> {}
            }
        }
        return new WalletSummary(balance, income, expenses);
    }
}
