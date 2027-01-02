package com.litus.wallet.ui.movements;

import com.litus.wallet.model.Transaction;
import com.litus.wallet.service.PersistentWalletService;
import com.litus.wallet.ui.common.MoneyFormatter;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.control.Button;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;
import java.util.List;

public class MovementsController {
    private static final DateTimeFormatter DATE_FORMAT =
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
            .withZone(ZoneId.systemDefault());

    @FXML private VBox movementsContainer;
    @FXML private MovementDialogs movementActionsController;

    public void configure(PersistentWalletService service, Runnable refresh) {
        movementActionsController.configure(service, refresh);
    }

    public void renderMovements(List<Transaction> transactions) {
        renderRows(movementsContainer, transactions, transaction ->
            movementActionsController.delete(
                movementsContainer.getScene().getWindow(),
                transaction
            )
        );
    }

    public static void renderRows(VBox container, List<Transaction> transactions) {
        renderRows(container, transactions, null);
    }

    private static void renderRows(VBox container, List<Transaction> transactions, Consumer<Transaction> onDelete) {
        container.getChildren().clear();
        

        if (transactions.isEmpty()) {
            Label empty = new Label("No existen movimientos");
            empty.getStyleClass().add("subtitle");
            container.getChildren().add(empty);
            return;
        }

        for (Transaction transaction : transactions) {
            String title;
            String details;
            String prefix;
            String amountStyle;

            switch (transaction.getType()) {
                case INCOME -> {
                    title = "Ingreso";
                    details = transaction.getToAccount().getName();
                    prefix = "+ ";
                    amountStyle = "movement-income";
                }
                case EXPENSE -> {
                    title = transaction.getCategory();
                    details = transaction.getFromAccount().getName();
                    prefix = "- ";
                    amountStyle = "movement-expense";
                }
                case TRANSFER -> {
                    title = "Transferencia";
                    details = transaction.getFromAccount().getName()
                        + " → " + transaction.getToAccount().getName();
                    prefix = "";
                    amountStyle = "movement-transfer";
                }
                default -> throw new IllegalStateException(
                    "Tipo de movimiento desconocido"
                );
            }

            Label name = new Label(title);
            name.getStyleClass().add("movement-title");

            Label account = new Label(details);
            account.getStyleClass().add("subtitle");

            Label date = new Label(
                DATE_FORMAT.format(transaction.getCreatedAt())
            );
            date.getStyleClass().add("movement-date");

            VBox information = new VBox(5, name, account, date);
            information.setMinWidth(0);
            HBox.setHgrow(information, Priority.ALWAYS);

            Label amount = new Label(
                prefix + MoneyFormatter.format(transaction.getAmount())
            );
            amount.setMinWidth(Label.USE_PREF_SIZE);
            amount.getStyleClass().add(amountStyle);

            HBox row = new HBox(16, information, amount);
            row.getStyleClass().add("movement-row");

            if (onDelete != null) {
                Button deleteButton = new Button("Eliminar");
                deleteButton.getStyleClass().add("danger-button");
                deleteButton.setOnAction(event -> onDelete.accept(transaction));
                row.getChildren().add(deleteButton);
            }

            container.getChildren().add(row);
        }
    }
}
