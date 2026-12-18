package com.litus.wallet.model;

import java.math.BigDecimal;

public class Transaction {
    private final TransactionType type;
    private final BigDecimal amount;
    private final String category;
    private final Account fromAccount;
    private final Account toAccount;

    public Transaction(TransactionType type, BigDecimal amount, String category) {
        this(type, amount, category, null, null);
    }

    public Transaction(TransactionType type, BigDecimal amount, String category,
                       Account fromAccount, Account toAccount) {

        if (type == null) {
            throw new IllegalArgumentException("Tipo Inválido");
        }

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Monto inválido");
        }

        if (type == TransactionType.EXPENSE &&
                (category == null || category.isBlank())) {
            throw new IllegalArgumentException("El gasto necesita una categoría");
        }

        if (type == TransactionType.TRANSFER &&
                (fromAccount == null || toAccount == null || fromAccount == toAccount)) {
            throw new IllegalArgumentException("Cuentas de transferencia inválidas");
        }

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
}
