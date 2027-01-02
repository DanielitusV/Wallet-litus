package com.litus.wallet.ui;

import com.litus.wallet.model.Account;
import com.litus.wallet.model.Transaction;
import com.litus.wallet.persistence.Database;
import com.litus.wallet.service.PersistentWalletService;
import com.litus.wallet.ui.accounts.AccountsController;
import com.litus.wallet.ui.common.DialogManager;
import com.litus.wallet.ui.dashboard.DashboardController;
import com.litus.wallet.ui.movements.MovementsController;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class MainController {
    private static final Logger LOGGER = Logger.getLogger(MainController.class.getName());

    @FXML private Button dashboardButton;
    @FXML private Button accountsButton;
    @FXML private Button movementsButton;
    @FXML private ScrollPane dashboardPage;
    @FXML private ScrollPane accountsPage;
    @FXML private ScrollPane movementsPage;
    @FXML private DashboardController dashboardPageController;
    @FXML private AccountsController accountsPageController;
    @FXML private MovementsController movementsPageController;

    private PersistentWalletService service;

    @FXML
    private void initialize() {
        try {
            Path directory = Path.of(System.getProperty("user.home"), ".wallet-litus");
            Files.createDirectories(directory);
            service = new PersistentWalletService(new Database(directory.resolve("wallet.db")));
            dashboardPageController.configure(this::showAccounts, service, this::refreshAfterChange);
            accountsPageController.configure(service, this::refreshAfterChange);
            movementsPageController.configure(service, this::refreshAfterChange);
            refresh();
            showDashboard();
        } catch (IOException | SQLException e) {
            LOGGER.log(Level.SEVERE, "No se pudo inicializar Wallet-Litus", e);
            throw new IllegalStateException("No se pudo inicializar Wallet-Litus", e);
        }
    }

    private void refresh() throws SQLException {
        List<Account> accounts = service.getAccounts();
        List<Transaction> transactions = service.getTransactions();
        dashboardPageController.render(accounts, transactions);
        accountsPageController.renderAccounts(accounts);
        movementsPageController.renderMovements(transactions);
    }

    private void refreshAfterChange() {
        try {
            refresh();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al actualizar las pantallas", e);
            DialogManager.showError(dashboardPage.getScene().getWindow(),
                "El cambio se guardó, pero no se pudo actualizar la pantalla.");
        }
    }

    @FXML
    private void showDashboard() {
        switchPage(dashboardPage);
    }

    @FXML
    private void showAccounts() {
        switchPage(accountsPage);
    }

    @FXML
    private void showMovements() {
        switchPage(movementsPage);
    }

    private void switchPage(ScrollPane selected) {
        setActive(dashboardPage, dashboardButton, selected == dashboardPage);
        setActive(accountsPage, accountsButton, selected == accountsPage);
        setActive(movementsPage, movementsButton, selected == movementsPage);
    }

    private void setActive(ScrollPane page, Button button, boolean active) {
        page.setVisible(active);
        page.setManaged(active);
        button.getStyleClass().removeAll("nav-active", "nav-button");
        button.getStyleClass().add(active ? "nav-active" : "nav-button");
    }
}
