package com.litus.wallet.ui.accounts;

import com.litus.wallet.model.Account;
import com.litus.wallet.service.PersistentWalletService;
import com.litus.wallet.ui.common.MoneyFormatter;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

import java.util.List;

public class AccountsController {
    @FXML private VBox accountsContainer;
    private AccountDialogs dialogs;

    public void configure(PersistentWalletService service, Runnable refresh) {
        dialogs = new AccountDialogs(service, refresh);
    }

    private Window owner() {
        return accountsContainer.getScene().getWindow();
    }

    @FXML
    private void createAccount() {
        dialogs.create(owner());
    }

    public void renderAccounts(List<Account> accounts) {
        accountsContainer.getChildren().clear();
        if (accounts.isEmpty()) {
            Label empty = new Label("Sin cuentas");
            empty.getStyleClass().add("subtitle");
            accountsContainer.getChildren().add(empty);
            return;
        }

        for (Account account : accounts) {
            HBox row = accountRow(account);
            row.getStyleClass().add("account-row");
            Button editButton = new Button("Editar");
            editButton.getStyleClass().add("secondary-button");
            editButton.setOnAction(event -> dialogs.edit(owner(), account));

            Button deleteButton = new Button("Eliminar");
            deleteButton.getStyleClass().add("danger-button");
            deleteButton.setOnAction(event -> dialogs.delete(owner(), account));

            row.getChildren().addAll(editButton, deleteButton);
            accountsContainer.getChildren().add(row);
        }
    }

    public static HBox accountRow(Account account) {
        Label name = new Label(account.getName());
        name.getStyleClass().add("account-name");
        name.setMaxWidth(Double.MAX_VALUE);
        name.setMinWidth(0);
        HBox.setHgrow(name, Priority.ALWAYS);

        Label balance = new Label(
            MoneyFormatter.format(account.getBalance())
        );
        balance.getStyleClass().add("account-balance");
        balance.setMinWidth(Region.USE_PREF_SIZE);
        return new HBox(16, name, balance);
    }
}
