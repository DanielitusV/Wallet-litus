package com.litus.wallet.ui.movements;

import com.litus.wallet.model.Account;
import com.litus.wallet.model.TransactionType;
import com.litus.wallet.service.PersistentWalletService;
import com.litus.wallet.ui.common.DialogManager;
import com.litus.wallet.ui.common.MoneyFormatter;
import com.litus.wallet.model.Transaction;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class MovementDialogs {
    private static final Logger LOGGER = Logger.getLogger(MovementDialogs.class.getName());

    private PersistentWalletService service;
    private Runnable refresh;

    @FXML private HBox actions;

    public void configure(PersistentWalletService service, Runnable refresh) {
        this.service = service;
        this.refresh = refresh;
    }

    @FXML
    private void registerIncome() {
        open(TransactionType.INCOME);
    }

    @FXML
    private void registerExpense() {
        open(TransactionType.EXPENSE);
    }

    @FXML
    private void registerTransfer() {
        open(TransactionType.TRANSFER);
    }

    private void open(TransactionType type) {
        Window owner = actions.getScene().getWindow();
        List<Account> accounts;
        try {
            accounts = service.getAccounts();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al consultar cuentas", e);
            DialogManager.showError(owner, "No se pudieron cargar las cuentas.");
            return;
        }

        boolean transfer = type == TransactionType.TRANSFER;
        if (accounts.size() < (transfer ? 2 : 1)) {
            DialogManager.showError(owner, transfer
                ? "Necesitas dos cuentas para realizar una transferencia."
                : "Crea una cuenta antes de registrar movimientos.");
            return;
        }

        String title = switch (type) {
            case INCOME -> "Registrar ingreso";
            case EXPENSE -> "Registrar gasto";
            case TRANSFER -> "Registrar transferencia";
        };
        VBox form = DialogManager.form(title, "Selecciona la cuenta e introduce el monto.");
        ComboBox<Account> account = selector(accounts, 0);
        form.getChildren().add(DialogManager.field(transfer ? "Cuenta de origen" : "Cuenta", account));
        ComboBox<Account> destination = transfer ? selector(accounts, 1) : null;
        if (transfer) {
            form.getChildren().add(DialogManager.field("Cuenta de destino", destination));
        }
        TextField amount = new TextField();
        amount.setPromptText("0.00");
        form.getChildren().add(DialogManager.field("Monto (Bs)", amount));
        TextField category = new TextField();
        if (type == TransactionType.EXPENSE) {
            category.setPromptText("Ej. Alimentación");
            form.getChildren().add(DialogManager.field("Categoría", category));
        }

        if (DialogManager.submit(owner, title, form, "Registrar", amount, () -> {
            BigDecimal value = MoneyFormatter.positiveAmount(amount.getText());
            Account selected = account.getValue();
            switch (type) {
                case INCOME -> service.registerIncome(selected, value);
                case EXPENSE -> service.registerExpense(selected, value, category.getText().strip());
                case TRANSFER -> service.transfer(selected, destination.getValue(), value);
            }
        })) {
            refresh.run();
        }
    }

    public void delete(Window owner, Transaction transaction) {
        boolean confirmed = DialogManager.confirmDeletion(owner,
            "Eliminar movimiento",
            "¿Deseas eliminar el movimiento de "
                + MoneyFormatter.format(transaction.getAmount()) + "?",
            "Se revertirá su efecto sobre los saldos. "
                + "Esta acción no se puede deshacer." 
        );

        if (!confirmed) {
            return;
        }

        try {
            service.deleteTransaction(transaction.getId());
        } catch (IllegalArgumentException | IllegalStateException e) {
            DialogManager.showError(owner, e.getMessage());
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al eliminar movimiento", e);
            DialogManager.showError(owner, "No se pudo eliminar el movimiento.");
            return;
        }

        refresh.run();
    }

    private static ComboBox<Account> selector(List<Account> accounts, int index) {
        ComboBox<Account> selector = new ComboBox<>();
        selector.getItems().setAll(accounts);
        selector.setMaxWidth(Double.MAX_VALUE);
        selector.setConverter(new StringConverter<>() {
            @Override
            public String toString(Account account) {
                return account == null ? "" : account.getName() + " · " + MoneyFormatter.format(account.getBalance());
            }

            @Override
            public Account fromString(String text) {
                throw new UnsupportedOperationException();
            }
        });
        selector.getSelectionModel().select(index);
        return selector;
    }
}
