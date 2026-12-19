package com.litus.wallet.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class Transaction {
    private final TransactionType type;
    private final BigDecimal amount;
    private final String category;
    private final Account fromAccount;
    private final Account toAccount;
    private final String id;
    private final Instant createdAt;

    public Transaction(TransactionType type, BigDecimal amount,String category) {
        this(type, amount, category, null, null);
    }

    public Transaction(TransactionType type, BigDecimal amount, String category,
                       Account fromAccount, Account toAccount) {
        this(UUID.randomUUID().toString(), Instant.now(),
                type, amount, category, fromAccount, toAccount);
    }

    public Transaction(String id, Instant createdAt, TransactionType type, BigDecimal amount,
                       String category, Account fromAccount, Account toAccount) {

        if (id == null || id.isBlank() || createdAt == null) {
            throw new IllegalArgumentException("Identificación inválida");
        }

        if (type == null || amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Transacción inválida");
        }

        if (type == TransactionType.EXPENSE &&
                (category == null || category.isBlank())) {
            throw new IllegalArgumentException("Categoría obligatoria");
        }

        if (type == TransactionType.TRANSFER &&
                (fromAccount == null || toAccount == null || fromAccount == toAccount)) {
            throw new IllegalArgumentException("Cuenta(s) inválida(s)");
        }

        this.id = id;
        this.createdAt = createdAt;
        this.type = type;
        this.amount = amount;
        this.category = category;
        this.fromAccount = fromAccount;
        this.toAccount = toAccount;
    }

    public TransactionType getType() {
        return this.type;
    }

    public BigDecimal getAmount() {
        return this.amount;
    }

    public String getCategory() {
        return this.category;
    }

    public Account getFromAccount() {
        return this.fromAccount;
    }

    public Account getToAccount() {
        return this.toAccount;
    }

    public String getId() {
        return id;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
