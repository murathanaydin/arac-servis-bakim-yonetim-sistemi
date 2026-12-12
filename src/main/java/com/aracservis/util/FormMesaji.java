package com.aracservis.util;

import javafx.scene.control.Label;

/** Formların altındaki satır içi hata/başarı mesajlarını göstermek için yardımcı sınıf. */
public final class FormMesaji {

    private FormMesaji() { }

    public static void hata(Label label, String mesaj) {
        goster(label, mesaj, "hata-mesaji");
    }

    public static void basari(Label label, String mesaj) {
        goster(label, mesaj, "basari-mesaji");
    }

    public static void gizle(Label label) {
        label.setVisible(false);
        label.setManaged(false);
    }

    private static void goster(Label label, String mesaj, String stil) {
        label.getStyleClass().setAll("label", stil);
        label.setWrapText(true);
        label.setText(mesaj);
        label.setVisible(true);
        label.setManaged(true);
    }
}
