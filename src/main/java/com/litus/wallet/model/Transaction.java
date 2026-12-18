package com.litus.wallet.model;

import java.math.BigDecimal;

public class Transaction {
    private TransactionType type;
    private BigDecimal amount;
    private String category;

    public Transaction(TransactionType type, BigDecimal amount, String category) {

        if (type == null) {
            throw new IllegalArgumentException("El tipo es obligatorio");
        }

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor que cero");
        }

        if (type == TransactionType.EXPENSE &&
                (category == null || category.isBlank())) {
            throw new IllegalArgumentException("Los gastos necesitan una categoría");
        }

        this.type = type;
        this.amount = amount;
        this.category = category;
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
}
