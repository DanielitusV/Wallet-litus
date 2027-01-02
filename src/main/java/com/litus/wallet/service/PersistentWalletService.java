package com.litus.wallet.service;

import com.litus.wallet.model.Account;
import com.litus.wallet.model.Transaction;
import com.litus.wallet.persistence.AccountRepository;
import com.litus.wallet.persistence.Database;
import com.litus.wallet.persistence.TransactionRepository;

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
        Account updated = copy(account);
        WalletService service = new WalletService();
        service.registerIncome(updated, amount);

        Transaction transaction = service.getTransactions().getFirst();
        database.inTransaction(connection -> {
            accounts.save(connection, updated);
            transactions.save(connection, transaction);
        });

        account.deposit(amount);
    }

    public void registerExpense(Account account, BigDecimal amount, String category)
            throws SQLException{
        Account updated = copy(account);
        WalletService service = new WalletService();
        service.registerExpense(updated, amount, category);

        Transaction transaction = service.getTransactions().getFirst();
        database.inTransaction(connection -> {
            accounts.save(connection, updated);
            transactions.save(connection, transaction);
        });

        account.withdraw(amount);
    }

    public void transfer(Account from, Account to, BigDecimal amount) throws SQLException {
        if (from == null || to == null) {
            throw new IllegalArgumentException("Las cuentas son obligatorias");
        }

        if (from.getId().equals(to.getId())) {
            throw new IllegalArgumentException("Las cuentas deben ser diferentes");
        }

        Account updatedFrom = copy(from);
        Account updatedTo = copy(to);

        WalletService service = new WalletService();
        service.transfer(updatedFrom, updatedTo, amount);
        Transaction transaction = service.getTransactions().getFirst();

        database.inTransaction(connection -> {
            accounts.save(connection, updatedFrom);
            accounts.save(connection, updatedTo);
            transactions.save(connection, transaction);
        });

        from.withdraw(amount);
        to.deposit(amount);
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

    private Account copy(Account account) {
        Objects.requireNonNull(account, "Cuenta obligatoria");

        return new Account(
                account.getId(),
                account.getName(),
                account.getBalance()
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
}
