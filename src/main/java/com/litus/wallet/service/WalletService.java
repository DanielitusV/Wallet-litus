package com.litus.wallet.service;

import com.litus.wallet.model.Account;
import com.litus.wallet.model.Transaction;
import com.litus.wallet.model.TransactionType;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class WalletService {
    private final List<Transaction> transactions = new ArrayList<>();

    public void registerExpense(Account account, BigDecimal amount, String category) {
        if (account == null) {
            throw new IllegalArgumentException("La cuenta no puede ser nula");
        }

        Transaction transaction = new Transaction(
                TransactionType.EXPENSE, amount, category, account, null);

        if (!account.withdraw(amount)) {
            throw new IllegalArgumentException("Saldo insuficiente");
        }

        transactions.add(transaction);
    }

    public void registerIncome(Account account, BigDecimal amount) {
        if (account == null) {
            throw new IllegalArgumentException("La cuenta no puede ser nula");
        }

        Transaction transaction = new Transaction(
                TransactionType.INCOME, amount, null, null, account);

        account.deposit(amount);
        transactions.add(transaction);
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

        Transaction transaction = new Transaction(
                TransactionType.TRANSFER, amount, null, from, to);
        from.withdraw(amount);
        to.deposit(amount);

        transactions.add(transaction);
    }

    public List<Transaction> getTransactions() {
        return List.copyOf(transactions);
    }
}
