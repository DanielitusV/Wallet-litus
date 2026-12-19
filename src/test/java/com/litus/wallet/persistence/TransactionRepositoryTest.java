package com.litus.wallet.persistence;

import com.litus.wallet.model.Account;
import com.litus.wallet.model.Transaction;
import com.litus.wallet.model.TransactionType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class TransactionRepositoryTest {
    @TempDir
    Path tempDir;

    @Test
    public void shouldSaveAndRecoverTransactions() throws Exception {
        Database database = new Database(tempDir.resolve("test.db"));
        database.initialize();

        AccountRepository accountRepository = new AccountRepository(database);
        Account cash = new Account("Efectivo", new BigDecimal("500"));
        Account savings = new Account("Ahorro", new BigDecimal("100"));

        accountRepository.save(cash);
        accountRepository.save(savings);

        TransactionRepository repository = new TransactionRepository(database);
        Transaction income = new Transaction(
                TransactionType.INCOME, new BigDecimal("100"), null, null, cash
        );
        Transaction expense = new Transaction(
                TransactionType.EXPENSE, new BigDecimal("30"), "Comida", cash, null
        );
        Transaction transfer = new Transaction(
                TransactionType.TRANSFER, new BigDecimal("50"), null, cash, savings
        );

        repository.save(income);
        repository.save(expense);
        repository.save(transfer);

        List<Transaction> recovered = repository.findAll();
        assertEquals(3, recovered.size());

        Transaction recoveredTransfer = recovered.stream()
                .filter(t -> t.getId().equals(transfer.getId()))
                .findFirst()
                .orElseThrow();

        assertEquals(TransactionType.TRANSFER, recoveredTransfer.getType());
        assertEquals(cash.getId(), recoveredTransfer.getFromAccount().getId());
        assertEquals(savings.getId(), recoveredTransfer.getToAccount().getId());
        assertEquals(transfer.getCreatedAt(), recoveredTransfer.getCreatedAt());
    }
}
