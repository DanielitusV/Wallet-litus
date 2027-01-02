package com.litus.wallet.ui.common;

import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.StageStyle;
import javafx.stage.Window;

import java.sql.SQLException;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class DialogManager {
    private static final Logger LOGGER = Logger.getLogger(DialogManager.class.getName());

    private DialogManager() {}

    @FunctionalInterface
    public interface Operation {
        void execute() throws SQLException;
    }

    private static Dialog<ButtonType> dialog(Window owner, String title) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.initStyle(StageStyle.UNDECORATED);
        dialog.initOwner(owner);
        DialogPane pane = dialog.getDialogPane();
        pane.getStyleClass().add("wallet-dialog");
        pane.getStylesheets().add(Objects.requireNonNull(
            DialogManager.class.getResource("Dialogs.css")
        ).toExternalForm());
        return dialog;
    }

    public static Label label(String text, String style) {
        Label label = new Label(text);
        label.getStyleClass().add(style);
        label.setWrapText(true);
        return label;
    }

    public static VBox form(String title, String description) {
        return new VBox(18, new VBox(6,
            label(title, "dialog-title"), label(description, "dialog-description")));
    }

    public static VBox field(String title, Node input) {
        Label label = label(title, "field-label");
        label.setLabelFor(input);
        return new VBox(7, label, input);
    }

    public static boolean submit(Window owner, String title, VBox content, String action,
                                 Node focus, Operation operation) {
        Dialog<ButtonType> dialog = dialog(owner, title);
        DialogPane pane = dialog.getDialogPane();
        pane.setContent(content);
        ButtonType save = new ButtonType(action, ButtonBar.ButtonData.OK_DONE);
        ButtonType cancel = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        pane.getButtonTypes().addAll(save, cancel);
        pane.lookupButton(save).addEventFilter(ActionEvent.ACTION, event -> {
            try {
                operation.execute();
            } catch (IllegalArgumentException | IllegalStateException e) {
                event.consume();
                showError(pane.getScene().getWindow(), e.getMessage());
            } catch (SQLException e) {
                event.consume();
                LOGGER.log(Level.SEVERE, title, e);
                showError(pane.getScene().getWindow(), "No se pudo guardar la operación.");
            }
        });
        dialog.setOnShown(event -> focus.requestFocus());
        return dialog.showAndWait().orElse(cancel) == save;
    }

    public static boolean confirmDeletion(Window owner, String title, String question, String warning) {
        Dialog<ButtonType> dialog = dialog(owner, title);
        DialogPane pane = dialog.getDialogPane();
        pane.setContent(new VBox(12, label(title, "error-title"),
            label(question, "error-message"), label(warning, "dialog-description")));
        ButtonType remove = new ButtonType("Eliminar", ButtonBar.ButtonData.OTHER);
        ButtonType cancel = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        pane.getButtonTypes().addAll(remove, cancel);
        pane.lookupButton(remove).getStyleClass().add("danger-confirm");
        Button cancelButton = (Button) pane.lookupButton(cancel);
        cancelButton.setDefaultButton(true);
        dialog.setOnShown(event -> cancelButton.requestFocus());
        return dialog.showAndWait().orElse(cancel) == remove;
    }

    public static void showError(Window owner, String message) {
        Dialog<ButtonType> dialog = dialog(owner, "Wallet-Litus");
        DialogPane pane = dialog.getDialogPane();
        pane.getStyleClass().add("wallet-error");
        Label description = label(message, "error-message");
        description.setMaxWidth(270);
        pane.setContent(new VBox(12, label("Atención", "error-title"), description));
        pane.getButtonTypes().add(ButtonType.OK);
        pane.lookupButton(ButtonType.OK).getStyleClass().add("error-confirm");
        dialog.showAndWait();
    }
}
