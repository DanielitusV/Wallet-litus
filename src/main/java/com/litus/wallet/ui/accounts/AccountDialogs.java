package com.litus.wallet.ui.accounts;

import com.litus.wallet.model.Account;
import com.litus.wallet.service.PersistentWalletService;
import com.litus.wallet.ui.common.DialogManager;
import com.litus.wallet.ui.common.MoneyFormatter;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

record AccountDialogs(PersistentWalletService service, Runnable refresh) {
    private static final Logger LOGGER = Logger.getLogger(AccountDialogs.class.getName());

    void create(Window owner) {
        String title = "Nueva cuenta";
        TextField name = new TextField();
        name.setPromptText("Ej. Banco Unión");
        TextField balance = new TextField("0.00");
        VBox form = DialogManager.form(title, "Registra una cuenta bancaria o de efectivo.");
        form.getChildren().addAll(DialogManager.field("Nombre de la cuenta", name),
            DialogManager.field("Saldo inicial (Bs)", balance));

        if (DialogManager.submit(owner, title, form, "Crear cuenta", name, () ->
            service.createAccount(name.getText().strip(), MoneyFormatter.initialBalance(balance.getText())))) {
            refresh.run();
        }
    }

    void edit(Window owner, Account account) {
        String title = "Editar cuenta";
        TextField name = new TextField(account.getName());
        name.selectAll();
        VBox form = DialogManager.form(title, "Modifica el nombre de tu cuenta.");
        form.getChildren().add(DialogManager.field("Nombre de la cuenta", name));
        if (DialogManager.submit(owner, title, form, "Guardar cambios", name, () ->
            service.renameAccount(account.getId(), name.getText()))) {
            refresh.run();
        }
    }

    void delete(Window owner, Account account) {
        if (!DialogManager.confirmDeletion(owner, "Eliminar cuenta",
                "¿Deseas eliminar la cuenta " + account.getName() + "?",
                "Se eliminarán permanentemente su saldo y sus movimientos, "
                + "incluidas las transferencias asociadas. Los saldos de las otras cuentas no cambiarán.")) {
            return;
        }
        try {
            service.deleteAccount(account.getId());
        } catch (IllegalArgumentException | IllegalStateException e) {
            DialogManager.showError(owner, e.getMessage());
            return;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al eliminar la cuenta", e);
            DialogManager.showError(owner, "No se pudo eliminar la cuenta.");
            return;
        }
        refresh.run();
    }
}
