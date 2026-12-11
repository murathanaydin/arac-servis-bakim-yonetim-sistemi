package com.aracservis;

import com.aracservis.util.DatabaseConnection;
import com.aracservis.util.DatabaseInitializer;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        try {
            DatabaseInitializer.initialize();
        } catch (IllegalStateException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR, e.getMessage());
            alert.setHeaderText("Veritabanı hatası");
            alert.showAndWait();
            return;
        }

        // ADIM 1 geçici ekranı: ADIM 2'de giriş (login) ekranı ile değiştirilecek.
        Label baslik = new Label("Araç Servis ve Bakım Yönetim Sistemi");
        baslik.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        Label durum = new Label("Veritabanı hazır ✔  (aracservis.db)");
        VBox root = new VBox(12, baslik, durum);
        root.setAlignment(Pos.CENTER);

        stage.setTitle("Araç Servis Sistemi");
        stage.setScene(new Scene(root, 480, 240));
        stage.show();
    }

    @Override
    public void stop() {
        DatabaseConnection.getInstance().close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
