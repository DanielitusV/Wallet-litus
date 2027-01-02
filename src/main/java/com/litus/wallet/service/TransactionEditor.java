package com.litus.wallet.service;

import com.litus.wallet.model.Account;
import com.litus.wallet.model.Transaction;
import com.litus.wallet.model.TransactionType;
import com.litus.wallet.persistence.AccountRepository;
import com.litus.wallet.persistence.TransactionRepository;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public final class TransactionEditor {
    private final AccountRepository accounts;
    private final TransactionRepository transactions;

    public TransactionEditor(AccountRepository accounts, TransactionRepository transactions) {
        this.accounts = accounts;
        this.transactions = transactions;
    }

    public void edit(Connection connection, String id, BigDecimal amount,
            String category, String fromId, String toId) throws SQLException {
        
        Transaction original = transactions.findById(connection, id)
            .orElseThrow(() -> new IllegalArgumentException("Movimiento no encontrado"));

        TransactionType type = original.getType();
        Account from = type == TransactionType.INCOME ? null : requireAccount(connection, fromId);
        Account to = type == TransactionType.EXPENSE ? null : requireAccount(connection, toId);

        if(from != null && to != null && from.getId().equals(to.getId())) {
            throw new IllegalArgumentException("La cuenta de origen y destino no pueden ser la misma");
        }

        Transaction updated = new Transaction(original.getId(), original.getCreatedAt(), type, amount,
                type == TransactionType.EXPENSE ? category : null, from, to);

        Map<String, BigDecimal> changes = new HashMap<>();
        accumulate(changes, original, true);
        accumulate(changes, updated, false);

        for (var entry : changes.entrySet()) {
            Account current = requireAccount(connection, entry.getKey());
            BigDecimal balance = current.getBalance().add(entry.getValue());

            if(balance.signum() < 0) {
                throw new IllegalArgumentException("Saldo insuficiente en la cuenta " + current.getName());
            }

            accounts.save(connection, new Account(current.getId(), current.getName(), balance));
            
            if(!transactions.update(connection, updated)) {
                throw new IllegalStateException("No se pudo actualizar el movimiento");
            }
        }
    }

    private void accumulate(Map<String, BigDecimal> changes, Transaction transaction, boolean reverse) {
        BigDecimal amount = reverse ? transaction.getAmount().negate() : transaction.getAmount();

        if (transaction.getFromAccount() != null) {
            changes.merge(transaction.getFromAccount().getId(), amount.negate(), BigDecimal::add);
        }

        if (transaction.getToAccount() != null) {
            changes.merge(transaction.getToAccount().getId(), amount, BigDecimal::add);
        }
    }

    private Account requireAccount(Connection connection, String id) throws SQLException {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Cuenta no válida");
        }
        
        return accounts.findById(connection, id)
            .orElseThrow(() -> new IllegalArgumentException("Cuenta no encontrada"));
    }
}
