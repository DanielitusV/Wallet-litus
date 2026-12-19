package com.litus.wallet.model;

import java.math.BigDecimal;
import java.util.UUID;

public class Account {
    private final String name;
    private BigDecimal balance;
    private final String id;

    public Account(String name, BigDecimal initial) {
        this(UUID.randomUUID().toString(), name, initial);
    }

    public Account(String id, String name, BigDecimal initial) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Nombre inválido");
        }

        if (initial == null || initial.signum() < 0) {
            throw new IllegalArgumentException("Saldo inicial inválido");
        }

        this.id = id;
        this.name = name;
        this.balance = initial;
    }

    public void deposit(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) > 0) {
            balance = balance.add(amount);
        }
    }

    public boolean withdraw(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        if (balance.compareTo(amount) >= 0) {
            balance = balance.subtract(amount);
            return true;
        }

        return false;
    }

    public String getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public BigDecimal getBalance() {
        return this.balance;
    }
}
