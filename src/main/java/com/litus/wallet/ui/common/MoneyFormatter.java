package com.litus.wallet.ui.common;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class MoneyFormatter {
    private MoneyFormatter() {}

    public static String format(BigDecimal amount) {
        return "Bs " + amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    public static BigDecimal parse(String value) {
        String amount = value.strip().replace(',', '.');
        if (!amount.matches("[+-]?(?:[0-9]+(?:\\.[0-9]{0,2})?|\\.[0-9]{1,2})")) {
            throw new IllegalArgumentException("Introduce un monto válido con hasta dos decimales.");
        }
        return new BigDecimal(amount).setScale(2);
    }

    public static BigDecimal initialBalance(String value) {
        BigDecimal balance = parse(value);
        if (balance.signum() < 0) {
            throw new IllegalArgumentException("El saldo inicial no puede ser negativo.");
        }
        return balance;
    }

    public static BigDecimal positiveAmount(String value) {
        BigDecimal amount = parse(value);
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor que cero.");
        }
        return amount;
    }
}
