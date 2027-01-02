package com.litus.wallet.ui.dashboard;

import com.litus.wallet.model.Account;
import com.litus.wallet.model.Transaction;
import com.litus.wallet.service.PersistentWalletService;
import com.litus.wallet.service.WalletSummary;
import com.litus.wallet.ui.accounts.AccountsController;
import com.litus.wallet.ui.common.MoneyFormatter;
import com.litus.wallet.ui.movements.MovementDialogs;
import com.litus.wallet.ui.movements.MovementsController;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;

public class DashboardController {
    private static final int ACCOUNT_LIMIT = 3;
    private static final int MOVEMENT_LIMIT = 5;

    @FXML private Label totalBalanceLabel;
    @FXML private Label monthlyIncomeLabel;
    @FXML private Label monthlyExpensesLabel;
    @FXML private VBox dashboardAccountsSummary;
    @FXML private VBox recentMovements;
    @FXML private MovementDialogs movementActionsController;

    private Runnable onShowAccounts;

    public void configure(Runnable onShowAccounts, PersistentWalletService service, Runnable refresh) {
        this.onShowAccounts = onShowAccounts;
        movementActionsController.configure(service, refresh);
    }

    @FXML
    private void showAccounts() {
        onShowAccounts.run();
    }

    public void render(List<Account> accounts, List<Transaction> transactions) {
        ZoneId zone = ZoneId.systemDefault();
        WalletSummary summary = WalletSummary.forMonth(accounts, transactions, YearMonth.now(zone), zone);
        totalBalanceLabel.setText(MoneyFormatter.format(summary.balance()));
        monthlyIncomeLabel.setText(MoneyFormatter.format(summary.income()));
        monthlyExpensesLabel.setText(MoneyFormatter.format(summary.expenses()));

        dashboardAccountsSummary.getChildren().clear();
        for (Account account : accounts.stream().limit(ACCOUNT_LIMIT).toList()) {
            HBox row = AccountsController.accountRow(account);
            row.getStyleClass().add("account-summary-row");
            dashboardAccountsSummary.getChildren().add(row);
        }
        if (accounts.isEmpty() || accounts.size() > ACCOUNT_LIMIT) {
            Label note = new Label(accounts.isEmpty() ? "Todavía no tienes cuentas"
                : "Mostrando " + ACCOUNT_LIMIT + " de " + accounts.size() + " cuentas");
            note.getStyleClass().add("subtitle");
            dashboardAccountsSummary.getChildren().add(note);
        }
        MovementsController.renderRows(recentMovements, transactions.stream().limit(MOVEMENT_LIMIT).toList());
    }
}
