package com.litus.wallet;

import com.litus.wallet.ui.MainView;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import net.yetihafen.javafx.customcaption.CustomCaption;
import java.util.Objects;

public class WalletApp extends Application{
    @Override
    public void start(Stage stage) {
        stage.setTitle("Wallet-Litus");
        stage.setScene(new Scene(new MainView(), 1100, 700));
        stage.show();

        if(System.getProperty("os.name").startsWith("Windows")) {
            CustomCaption.setImmersiveDarkMode(stage, true);
            CustomCaption.setCaptionColor(stage, Color.web("#000000"));
        }

        stage.getIcons().add(new Image(
           Objects.requireNonNull(
                   getClass().getResourceAsStream("/icons/beluga.jpg")
           )
        ));
    }

    public static void main(String[] args) {
        launch(args);
    }
}
