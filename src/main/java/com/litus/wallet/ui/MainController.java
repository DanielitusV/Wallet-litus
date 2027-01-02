package com.litus.wallet.ui;

import com.litus.wallet.model.Account;
import com.litus.wallet.persistence.Database;
import com.litus.wallet.service.PersistentWalletService;
import com.litus.wallet.ui.accounts.AccountsController;
import javafx.scene.control.ScrollPane;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.StageStyle;
import javafx.stage.Window;
import javafx.scene.layout.Region;
import javafx.scene.control.Button;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

public class MainController {
    private static final Logger LOGGER =
        Logger.getLogger(MainController.class.getName());

    @FXML
    private Label totalBalanceLabel;

    @FXML
    private VBox dashboardAccountsSummary;

    @FXML
    private AccountsController accountsPageListController;

    @FXML
    private ScrollPane dashboardPage;

    @FXML
    private ScrollPane accountsPage;

    @FXML
    private Button dashboardButton;

    @FXML
    private Button accountsButton;

    private PersistentWalletService walletService;

    @FXML
    private void initialize() {
        try {
            Path directory = Path.of(
                System.getProperty("user.home"),
                ".wallet-litus"
            );

            Files.createDirectories(directory);

            Database database = new Database(
                directory.resolve("wallet.db")
            );

            walletService = new PersistentWalletService(database);

            accountsPageListController.configure(
                this::createAccount,
                this::editAccount,
                this::deleteAccount
            );

            refreshAccounts();

        } catch (IOException | SQLException e) {
            throw new IllegalStateException(
                "No se pudo inicializar Wallet-Litus", e
            );
        }
    }

    @FXML
    private void createAccount() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Nueva cuenta");

        styleDialog(
            dialog,
            totalBalanceLabel.getScene().getWindow()
        );

        Label title = new Label("Nueva cuenta");
        title.getStyleClass().add("dialog-title");

        Label description = new Label(
            "Registra una cuenta bancaria o de efectivo."
        );
        description.getStyleClass().add("dialog-description");
        description.setWrapText(true);

        Label nameLabel = new Label("Nombre de la cuenta");
        nameLabel.getStyleClass().add("field-label");

        TextField nameField = new TextField();
        nameField.setPromptText("Ej. Banco Unión");

        Label balanceLabel = new Label("Saldo inicial (Bs)");
        balanceLabel.getStyleClass().add("field-label");

        TextField balanceField = new TextField("0.00");

        VBox header = new VBox(6, title, description);
        VBox nameGroup = new VBox(7, nameLabel, nameField);
        VBox balanceGroup = new VBox(7, balanceLabel, balanceField);

        VBox form = new VBox(
            18,
            header,
            nameGroup,
            balanceGroup
        );

        ButtonType saveButton = new ButtonType(
            "Crear cuenta",
            ButtonBar.ButtonData.OK_DONE
        );

        ButtonType cancelButton = new ButtonType(
            "Cancelar",
            ButtonBar.ButtonData.CANCEL_CLOSE
        );

        DialogPane pane = dialog.getDialogPane();
        pane.setContent(form);
        pane.getButtonTypes().addAll(saveButton, cancelButton);

        pane.lookupButton(saveButton)
            .addEventFilter(ActionEvent.ACTION, event -> {
                String name = nameField.getText().strip();
                Window owner = pane.getScene().getWindow();

                if (name.isBlank()) {
                    event.consume();
                    showError(
                        owner,
                        "El nombre de la cuenta es obligatorio."
                    );
                    nameField.requestFocus();
                    return;
                }

                try {
                    BigDecimal balance = new BigDecimal(
                        balanceField.getText().strip().replace(',', '.')
                    ).setScale(2, RoundingMode.UNNECESSARY);

                    if (balance.signum() < 0) {
                        event.consume();
                        showError(
                            owner,
                            "El saldo inicial no puede ser negativo."
                        );
                        balanceField.requestFocus();
                        return;
                    }

                    walletService.createAccount(name, balance);

                } catch (NumberFormatException | ArithmeticException e) {
                    event.consume();
                    showError(
                        owner,
                        "Introduce un saldo válido con hasta dos decimales."
                    );
                    balanceField.requestFocus();

                } catch (IllegalArgumentException e) {
                    event.consume();
                    showError(owner, e.getMessage());

                } catch (SQLException e) {
                    event.consume();
                    LOGGER.log(Level.SEVERE, "Error al crear la cuenta", e);

                    showError(
                        owner,
                        "No se pudo guardar la cuenta."
                    );
                }
            });

        dialog.setOnShown(event -> nameField.requestFocus());

        if (dialog.showAndWait().orElse(cancelButton) == saveButton) {
            try {
                refreshAccounts();

            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "Error al actualizar cuentas", e);

                showError(
                    totalBalanceLabel.getScene().getWindow(),
                    "La cuenta se guardó, pero no se pudo actualizar el panel."
                );
            }
        }
    }

    private void refreshAccounts() throws SQLException {
        List<Account> accounts = walletService.getAccounts();

        BigDecimal total = accounts.stream()
            .map(Account::getBalance)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        totalBalanceLabel.setText(formatMoney(total));

        renderAccountSummary(accounts);

        accountsPageListController.renderAccounts(
            accounts, this::formatMoney
        );
    }

    private String formatMoney(BigDecimal amount) {
        return "Bs " + amount.setScale(
            2,
            RoundingMode.HALF_UP
        ).toPlainString();
    }

    private void styleDialog(Dialog<?> dialog, Window owner) {
        dialog.initStyle(StageStyle.UNDECORATED);
        dialog.initOwner(owner);
        dialog.setResizable(false);

        DialogPane pane = dialog.getDialogPane();

        pane.getStylesheets().add(
            Objects.requireNonNull(
                getClass().getResource("MainView.css")
            ).toExternalForm()
        );

        pane.getStyleClass().add("wallet-dialog");
    }

    private void showError(Window owner, String message) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Wallet-Litus");
        styleDialog(dialog, owner);

        Label title = new Label("Atención");
        title.getStyleClass().add("error-title");

        Label description = new Label(message);
        description.getStyleClass().add("error-message");
        description.setWrapText(true);
        description.setMaxWidth(270);

        DialogPane pane = dialog.getDialogPane();
        pane.getStyleClass().add("wallet-error");
        pane.setContent(new VBox(12, title, description));
        pane.getButtonTypes().add(ButtonType.OK);

        pane.lookupButton(ButtonType.OK)
            .getStyleClass().add("error-confirm");

        dialog.showAndWait();
    }

    private void deleteAccount(Account account) {
        Window owner = totalBalanceLabel.getScene().getWindow();

        Dialog<ButtonType> dialog = new Dialog<>();
        styleDialog(dialog, owner);

        Label title = new Label("Eliminar cuenta");
        title.getStyleClass().add("error-title");

        Label description = new Label(
            "¿Deseas eliminar la cuenta " + account.getName() + "?"
        );
        description.setWrapText(true);

        Label warning = new Label(
            "Se eliminarán permanentemente su saldo y sus movimientos, "
            + "incluidas las transferencias asociadas. Los saldos de las "
            + "otras cuentas no cambiarán."
        );
        warning.setWrapText(true);
        warning.getStyleClass().add("dialog-description");

        ButtonType confirmType = new ButtonType(
            "Eliminar",
            ButtonBar.ButtonData.OK_DONE
        );

        ButtonType cancelType = new ButtonType(
            "Cancelar",
            ButtonBar.ButtonData.CANCEL_CLOSE
        );

        DialogPane pane = dialog.getDialogPane();
        pane.setContent(new VBox(12, title, description, warning));
        pane.getButtonTypes().addAll(confirmType, cancelType);

        Button confirm = (Button) pane.lookupButton(confirmType);
        Button cancel = (Button) pane.lookupButton(cancelType);

        confirm.getStyleClass().add("danger-confirm");
        confirm.setDefaultButton(false);
        cancel.setDefaultButton(true);

        dialog.setOnShown(event -> cancel.requestFocus());

        if (dialog.showAndWait().orElse(cancelType) != confirmType) {
            return;
        }

        try {
            walletService.deleteAccount(account.getId());
        } catch (IllegalArgumentException | IllegalStateException e) {
            showError(owner,e.getMessage());
            return;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al eliminar la cuenta", e);
            showError(owner, "No se pudo eliminar la cuenta.");
            return;
        }

        try {
            refreshAccounts();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al actualizar cuentas", e);
            showError(owner, "La cuenta se eliminó, pero no se pudo actualizar el panel.");
        }
    }

    @FXML
    private void showDashboard() {
        switchPage(true);
    }

    @FXML
    private void showAccounts() {
        switchPage(false);
    }

    private void switchPage(boolean dashboard) {
        dashboardPage.setVisible(dashboard);
        dashboardPage.setManaged(dashboard);

        accountsPage.setVisible(!dashboard);
        accountsPage.setManaged(!dashboard);

        updateNavButton(dashboardButton, dashboard);
        updateNavButton(accountsButton, !dashboard);
    }

    private void updateNavButton(Button button, boolean active) {
        button.getStyleClass().removeAll("nav-active", "nav-button");
        button.getStyleClass().add(active ? "nav-active" : "nav-button");
    }

    private void renderAccountSummary(List<Account> accounts) {
        dashboardAccountsSummary.getChildren().clear();

        if (accounts.isEmpty()) {
            Label empty = new Label("Todavía no tienes cuentas");
            empty.getStyleClass().add("subtitle");
            dashboardAccountsSummary.getChildren().add(empty);
            return;
        }

        for (Account account : accounts.stream().limit(3).toList()) {
            Label name = new Label(account.getName());
            name.getStyleClass().add("account-name");
            name.setMaxWidth(Double.MAX_VALUE);
            name.setMinWidth(0);

            HBox.setHgrow(name, Priority.ALWAYS);

            Label balance = new Label(formatMoney(account.getBalance()));
            balance.getStyleClass().add("account-balance");
            balance.setMinWidth(Region.USE_PREF_SIZE);

            HBox row = new HBox(12, name, balance);
            row.getStyleClass().add("account-summary-row");

            dashboardAccountsSummary.getChildren().add(row);
        }

        if (accounts.size() > 3) {
            Label remaining = new Label(
                "Mostrando 3 de " + accounts.size() + " cuentas"
            );
            remaining.getStyleClass().add("subtitle");
            dashboardAccountsSummary.getChildren().add(remaining);
        }
    }

    private void editAccount(Account account) {
        Window owner = accountsPage.getScene().getWindow();

        Dialog<ButtonType> dialog = new Dialog<>();
        styleDialog(dialog, owner);

        Label title = new Label("Editar cuenta");
        title.getStyleClass().add("dialog-title");

        Label description = new Label(
            "Modifica el nombre de tu cuenta."
        );
        description.getStyleClass().add("dialog-description");

        Label nameLabel = new Label("Nombre de la cuenta");
        nameLabel.getStyleClass().add("field-label");

        TextField nameField = new TextField(account.getName());

        VBox form = new VBox(
            18,
            new VBox(6, title, description),
            new VBox(7, nameLabel, nameField)
        );

        ButtonType saveType = new ButtonType(
            "Guardar cambios",
            ButtonBar.ButtonData.OK_DONE
        );

        ButtonType cancelType = new ButtonType(
            "Cancelar",
            ButtonBar.ButtonData.CANCEL_CLOSE
        );

        DialogPane pane = dialog.getDialogPane();
        pane.setContent(form);
        pane.getButtonTypes().addAll(saveType, cancelType);

        pane.lookupButton(saveType)
            .addEventFilter(ActionEvent.ACTION, event -> {
                Window dialogOwner = pane.getScene().getWindow();

                try {
                    walletService.renameAccount(
                        account.getId(),
                        nameField.getText()
                    );
                } catch (IllegalArgumentException e) {
                    event.consume();
                    showError(dialogOwner, e.getMessage());
                    nameField.requestFocus();
                } catch (SQLException e) {
                    event.consume();
                    LOGGER.log(Level.SEVERE, "Error al editar cuenta", e);
                    showError(dialogOwner, "No se pudo editar la cuenta.");
                }
            });

        dialog.setOnShown(event -> {
            nameField.requestFocus();
            nameField.selectAll();
        });

        if (dialog.showAndWait().orElse(cancelType) != saveType) {
            return;
        }

        try {
            refreshAccounts();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al actualizar cuentas", e);
            showError(owner, "La cuenta se editó, pero no se pudo actualizar el panel.");
        }
    }

}
