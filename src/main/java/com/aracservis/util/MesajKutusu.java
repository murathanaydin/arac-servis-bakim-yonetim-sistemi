package com.aracservis.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.util.Optional;

/** Hata, bilgi ve onay mesajlarını tek tip göstermek için yardımcı sınıf. */
public final class MesajKutusu {

    private MesajKutusu() { }

    public static void hata(String mesaj) {
        goster(Alert.AlertType.ERROR, "Hata", mesaj);
    }

    public static void uyari(String mesaj) {
        goster(Alert.AlertType.WARNING, "Uyarı", mesaj);
    }

    public static void bilgi(String mesaj) {
        goster(Alert.AlertType.INFORMATION, "Bilgi", mesaj);
    }

    public static boolean onayla(String mesaj) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, mesaj, ButtonType.YES, ButtonType.NO);
        alert.setTitle("Onay");
        alert.setHeaderText(null);
        Optional<ButtonType> sonuc = alert.showAndWait();
        return sonuc.isPresent() && sonuc.get() == ButtonType.YES;
    }

    private static void goster(Alert.AlertType tur, String baslik, String mesaj) {
        Alert alert = new Alert(tur, mesaj, ButtonType.OK);
        alert.setTitle(baslik);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
