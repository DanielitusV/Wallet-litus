package com.litus.wallet.persistence;

import com.litus.wallet.model.Account;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.Optional;
import java.util.ArrayList;
import java.util.List;

public class AccountRepository {
    private final Database database;

    public AccountRepository(Database database) {
        this.database = database;
    }

    public void save(Account account) throws SQLException {
        try (Connection connection = database.connect()) {
            save(connection, account);
        }
    }

    public void save(Connection connection, Account account) throws SQLException {
        String sql = """
                INSERT INTO accounts (id, name, balance)
                VALUES (?, ?, ?)
                ON CONFLICT(id) DO UPDATE SET
                    name = excluded.name,
                    balance = excluded.balance
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, account.getId());
            statement.setString(2, account.getName());
            statement.setString(3, account.getBalance().toPlainString());

            statement.executeUpdate();
        }
    }

    public Optional<Account> findById(String id) throws SQLException {
        try (Connection connection = database.connect()) {
            return findById(connection, id);
        }
    }

    public Optional<Account> findById(Connection connection, String id) throws SQLException {
        String sql = "SELECT id, name, balance FROM accounts WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return Optional.of(new Account(
                            result.getString("id"),
                            result.getString("name"),
                            new BigDecimal(result.getString("balance"))
                    ));
                }
            }
        }
        return Optional.empty();
    }

    public List<Account> findAll() throws SQLException {
        String sql = "SELECT id, name, balance FROM accounts";
        List<Account> accounts = new ArrayList<>();

        try (Connection connection = database.connect();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                accounts.add(new Account(
                        result.getString("id"),
                        result.getString("name"),
                        new BigDecimal(result.getString("balance"))
                ));
            }
        }
        return accounts;
    }

    public boolean delete(Connection connection, String id) throws SQLException {
        String sql = "DELETE FROM accounts WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id);
            return statement.executeUpdate() == 1;
        }
    }

    public boolean updateName(String id, String name) throws SQLException {
        String sql = "UPDATE accounts SET name = ? WHERE id = ?";

        try (Connection connection = database.connect();
            PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            statement.setString(2, id);

            return statement.executeUpdate() == 1;
        }
        
    }
}
