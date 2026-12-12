package com.aracservis;

import com.aracservis.util.DatabaseConnection;
import com.aracservis.util.DatabaseInitializer;
import com.aracservis.util.MesajKutusu;
import com.aracservis.util.SceneManager;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        try {
            DatabaseInitializer.initialize();
        } catch (IllegalStateException e) {
            MesajKutusu.hata(e.getMessage());
            Platform.exit();
            return;
        }

        SceneManager.baslat(stage);
        SceneManager.girisEkraninaGec();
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
