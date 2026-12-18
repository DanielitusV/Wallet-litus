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

    public void transfer(Account from, Account to, BigDecimal amount) {
        if (from == null || to == null) {
            throw new IllegalArgumentException("Cuenta(s) inválida(s)");
        }

        if (from.equals(to)) {
            throw new IllegalArgumentException("La cuenta no puede ser igual");
        }

        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Monto inválido");
        }

        if (from.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Saldo insuficiente");
        }

        from.withdraw(amount);
        to.deposit(amount);
    }
}
