package com.litus.wallet.ui.accounts;

import com.litus.wallet.model.Account;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

public class AccountsController {
    @FXML
    private VBox accountsContainer;

    private Runnable onCreate;
    private Consumer<Account> onDelete;
    private Consumer<Account> onEdit;

    public void configure(Runnable onCreate, Consumer<Account> onDelete, Consumer<Account> onEdit) {
        this.onCreate = onCreate;
        this.onEdit = onEdit;
        this.onDelete = onDelete;
    }

    @FXML
    private void createAccount() {
        onCreate.run();
    }

    public void renderAccounts (List<Account> accounts, Function<BigDecimal, String> formatter) {
        accountsContainer.getChildren().clear();

        if (accounts.isEmpty()) {
            Label empty = new Label ("Sin cuentas");
            empty.getStyleClass().add("subtitle");
            accountsContainer.getChildren().add(empty);
            return;
        }

        for (Account account : accounts) {
            Label name = new Label(account.getName());
            name.getStyleClass().add("account-name");
            name.setMaxWidth(Double.MAX_VALUE);
            name.setMinWidth(0);
            HBox.setHgrow(name, Priority.ALWAYS);
            
            Label balance = new Label(
                formatter.apply(account.getBalance())
            );
            balance.getStyleClass().add("account-balance");
            balance.setMinWidth(Region.USE_PREF_SIZE);

            Button editButton = new Button("Editar");
            editButton.getStyleClass().add("secondary-button");
            editButton.setOnAction(event -> onEdit.accept(account));

            Button deleteButton = new Button("Eliminar");
            deleteButton.getStyleClass().add("danger-button");
            deleteButton.setOnAction(event -> onDelete.accept(account));

            HBox row = new HBox(16, name, balance, editButton, deleteButton);
            row.getStyleClass().add("account-row");

            accountsContainer.getChildren().add(row);
        }
    }
}
