package com.litus.wallet.persistence;

import com.litus.wallet.model.Account;
import com.litus.wallet.model.Transaction;
import com.litus.wallet.model.TransactionType;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TransactionRepository {
    private final Database database;

    public TransactionRepository(Database database) {
        this.database = database;
    }

    public void save(Transaction transaction) throws SQLException {
        try (Connection connection = database.connect()) {
            save(connection, transaction);
        }
    }

    public void save(Connection connection, Transaction transaction) throws SQLException {
        String sql = """
                INSERT INTO transactions
                (id, type, amount, category, from_account_id, to_account_id, created_at)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, transaction.getId());
            statement.setString(2, transaction.getType().name());
            statement.setString(3, transaction.getAmount().toPlainString());
            statement.setString(4, transaction.getCategory());

            statement.setString(5, transaction.getFromAccount() == null
                    ? null : transaction.getFromAccount().getId());

            statement.setString(6, transaction.getToAccount() == null
                    ? null : transaction.getToAccount().getId());

            statement.setString(7, transaction.getCreatedAt().toString());
            statement.executeUpdate();
        }
    }

    public List<Transaction> findAll() throws SQLException {
        String sql = """
                SELECT t.*,
                        a.name AS from_name, a.balance AS from_balance,
                        b.name AS to_name, b.balance AS to_balance
                FROM transactions t
                LEFT JOIN accounts a ON t.from_account_id = a.id
                LEFT JOIN accounts b ON t.to_account_id = b.id
                ORDER BY rtrim(t.created_at, 'Z') DESC, t.rowid DESC
                """;
        List<Transaction> transactions = new ArrayList<>();

        try (Connection connection = database.connect();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while(result.next()) {
                transactions.add(readTransaction(result));
            }
        }

        return transactions;
    }

    private Account readAccount(ResultSet result, String prefix) throws SQLException {
        String id = result.getString(prefix + "_account_id");

        if (id == null) {
            return null;
        }

        return new Account(
                id,
                result.getString(prefix + "_name"),
                new BigDecimal(result.getString(prefix + "_balance"))
        );
    }

    public void deleteByAccountId(Connection connection, String accountId) throws SQLException {
        String sql = """
            DELETE FROM transactions
            WHERE from_account_id = ? OR to_account_id = ?
            """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, accountId);
            statement.setString(2, accountId);
            statement.executeUpdate();
        }
    }

    public Optional<Transaction> findById(Connection connection, String id) throws SQLException{
        String sql = """
            SELECT t.*,
                    a.name AS from_name, a.balance AS from_balance,
                    b.name AS to_name, b.balance AS to_balance
            FROM transactions t
            LEFT JOIN accounts a ON t.from_account_id = a.id
            LEFT JOIN accounts b ON t.to_account_id = b.id
            WHERE t.id = ?
            """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return Optional.of(readTransaction(result));
                }
            }
        }
        return Optional.empty();
    }

    public boolean delete(Connection connection, String id) throws SQLException {
        String sql = "DELETE FROM transactions WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id);
            return statement.executeUpdate() == 1;
        }
    }

    public boolean update (Connection connection, Transaction transaction) throws SQLException {
        String sql = """
            UPDATE transactions
            SET amount = ?, category = ?, from_account_id = ?, to_account_id = ?
            WHERE id = ?
            """;
        
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, transaction.getAmount().toPlainString());
                statement.setString(2, transaction.getCategory());

                statement.setString(3, transaction.getFromAccount() == null 
                    ? null : transaction.getFromAccount().getId());

                statement.setString(4, transaction.getToAccount() == null
                    ? null : transaction.getToAccount().getId());

                statement.setString(5, transaction.getId());
                return statement.executeUpdate() == 1;
            }

    }

    private Transaction readTransaction(ResultSet result) throws SQLException {
        return new Transaction(
            result.getString("id"),
            Instant.parse(result.getString("created_at")),
            TransactionType.valueOf(result.getString("type")),
            new BigDecimal(result.getString("amount")),
            result.getString("category"),
            readAccount(result, "from"),
            readAccount(result, "to")
        );
    }
}
