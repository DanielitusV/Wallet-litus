package com.litus.wallet;

import com.litus.wallet.model.Account;

import java.math.BigDecimal;

public class Main {
    public static void main(String[] args) {
        Account litus = new Account("litus", new BigDecimal(100));

        litus.deposit(new BigDecimal(50));
        litus.withdraw(new BigDecimal(30));
        litus.withdraw(new BigDecimal(200));
        System.out.println(litus.getBalance());
    }
}
