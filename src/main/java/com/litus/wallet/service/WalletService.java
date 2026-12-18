package com.litus.wallet.service;

import com.litus.wallet.model.Account;
import com.litus.wallet.model.Transaction;
import com.litus.wallet.model.TransactionType;

import java.math.BigDecimal;

public class WalletService {
    public void registerExpense(Account account, BigDecimal amount, String category) {
        if (account == null) {
            throw new IllegalArgumentException("La cuenta no puede ser nula");
        }

        new Transaction(TransactionType.EXPENSE, amount, category);
        boolean success = account.withdraw(amount);

        if (!success) {
            throw new IllegalArgumentException("Saldo insuficiente");
        }
    }

    public void registerIncome(Account account, BigDecimal amount) {
        if (account == null) {
            throw new IllegalArgumentException("La cuenta no puede ser nula");
        }

        new Transaction(TransactionType.INCOME, amount, null);
        account.deposit(amount);
    }
}
