package com.litus.wallet.service;

import com.litus.wallet.model.Account;
import com.litus.wallet.model.Transaction;
import com.litus.wallet.persistence.AccountRepository;
import com.litus.wallet.persistence.Database;
import com.litus.wallet.persistence.TransactionRepository;

import java.sql.Connection;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

public class PersistentWalletService {
    private final Database database;
    private final AccountRepository accounts;
    private final TransactionRepository transactions;

    public PersistentWalletService(Database database) throws SQLException {
        this.database = Objects.requireNonNull(database);
        this.accounts = new AccountRepository(database);
        this.transactions = new TransactionRepository(database);

        database.initialize();
    }

    public Account createAccount(String name, BigDecimal balance) throws SQLException {
        Account account = new Account(name, balance);
        accounts.save(account);
        return account;
    }

    public List<Account> getAccounts() throws SQLException {
        return accounts.findAll();
    }

    public List<Transaction> getTransactions() throws SQLException {
        return transactions.findAll();
    }

    public void registerIncome(Account account, BigDecimal amount) throws SQLException {
        database.inTransaction(connection -> {
            Account current = requireAccount(connection, account);

            WalletService service = new WalletService();
            service.registerIncome(current, amount);

            accounts.save(connection, current);
            transactions.save(connection, service.getTransactions().getFirst());
        });
    }

    public void registerExpense(Account account, BigDecimal amount, String category) throws SQLException{
        database.inTransaction(connection -> {
            Account current = requireAccount(connection, account);

            WalletService service = new WalletService();
            service.registerExpense(current, amount, category);

            accounts.save(connection, current);
            transactions.save(connection, service.getTransactions().getFirst());
        });
    }

    public void transfer(Account from, Account to, BigDecimal amount) throws SQLException {
        database.inTransaction(connection -> {
            Account currentFrom = requireAccount(connection, from);
            Account currentTo = requireAccount(connection, to);

            if(currentFrom.getId().equals(currentTo.getId())) {
                throw new IllegalArgumentException("Las cuentas deben ser diferentes");
            }

            WalletService service = new WalletService();
            service.transfer(currentFrom, currentTo, amount);

            accounts.save(connection, currentFrom);
            accounts.save(connection, currentTo);
            transactions.save(connection, service.getTransactions().getFirst());
        });
    }

    public void deleteAccount(String id) throws SQLException {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Identificador inválido");
        }

        database.inTransaction(connection -> {
            accounts.findById(connection, id)
                .orElseThrow(() ->
                    new IllegalArgumentException("Cuenta no encontrada")
                );

            transactions.deleteByAccountId(connection, id);

            if (!accounts.delete(connection, id)) {
                throw new IllegalStateException(
                    "No se pudo eliminar la cuenta"
                );
            }
        });
    }

    private Account requireAccount(Connection connection, Account account) throws SQLException {
        if (account == null) {
            throw new IllegalArgumentException("Cuenta inválida");
        }

        return accounts.findById(connection, account.getId()).orElseThrow(() ->
            new IllegalArgumentException("Cuenta no encontrada")
        );
    }

    public void renameAccount(String id, String name) throws SQLException {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Identificador inválido");
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Nombre inválido");
        }

        if (!accounts.updateName(id, name.strip())) {
            throw new IllegalArgumentException("Cuenta no encontrada");
        }
    }

    public void deleteTransaction(String id) throws SQLException {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Identificador inválido");
        }

        database.inTransaction(connection -> {
            Transaction transaction = transactions.findById(connection, id)
                .orElseThrow(() ->
                    new IllegalArgumentException("Movimiento no encontrado")
                );

            reverseTransaction(connection, transaction);

            if (!transactions.delete(connection, id)) {
                throw new IllegalStateException(
                    "No se pudo eliminar el movimiento"
                );
            }
        });
    }

    private void reverseTransaction(Connection connection, Transaction transaction)
            throws SQLException {
        BigDecimal amount = transaction.getAmount();

        switch (transaction.getType()) {
            case INCOME -> withdrawForReversal(
                connection, transaction.getToAccount(), amount
            );

            case EXPENSE -> {
                Account account = requireAccount(
                    connection, transaction.getFromAccount()
                );

                account.deposit(amount);
                accounts.save(connection, account);
            }

            case TRANSFER -> {
                withdrawForReversal(
                    connection, transaction.getToAccount(), amount
                );

                Account origin = requireAccount(
                    connection, transaction.getFromAccount()
                );

                origin.deposit(amount);
                accounts.save(connection, origin);
            }
        }
    }

    private void withdrawForReversal(Connection connection, Account account, BigDecimal amount) throws SQLException {
        Account current = requireAccount(connection, account);

        if (!current.withdraw(amount)) {
            throw new IllegalArgumentException(
            "Saldo insuficiente para revertir el movimiento."
            );
        }

        accounts.save(connection, current);
    }

    public void editTransaction(String id, BigDecimal amount, String category, String fromId, String toId) throws SQLException {
        database.inTransaction(connection -> {
            TransactionEditor editor = new TransactionEditor(accounts, transactions);
            editor.edit(connection, id, amount, category, fromId, toId);
        });
    }
}
