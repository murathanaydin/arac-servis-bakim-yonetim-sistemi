package com.aracservis.controller;

import com.aracservis.model.Yetki;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;

public class MusteriAnaController extends AnaEkranController {

    @Override
    protected Yetki getGerekliYetki() {
        return Yetki.KENDI_ARACLARINI_YONET;
    }

    @Override
    protected String getKarsilamaMetni() {
        return "Sol menüden araçlarınızı kaydedebilir, servis randevusu oluşturabilir, "
                + "iş emirlerinizin durumunu ve aracınızın bakım geçmişini takip edebilirsiniz.";
    }

    @FXML
    private void araclarimGoster(ActionEvent e) {
        menuIcerigiAc(e, "musteri-araclar.fxml");
    }

    @FXML
    private void randevularimGoster(ActionEvent e) {
        menuIcerigiAc(e, "musteri-randevular.fxml");
    }
}
