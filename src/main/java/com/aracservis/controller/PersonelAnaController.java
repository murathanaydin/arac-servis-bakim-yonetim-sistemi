package com.aracservis.controller;

import com.aracservis.model.Yetki;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;

public class PersonelAnaController extends AnaEkranController {

    @Override
    protected Yetki getGerekliYetki() {
        return Yetki.IS_EMRI_YONET;
    }

    @Override
    protected String getKarsilamaMetni() {
        return "Sol menüden müşteri ve araç kayıtlarını yönetebilir, servis randevularını onaylayabilir, "
                + "iş emri oluşturup bakım/onarım süreçlerini takip edebilirsiniz.";
    }

    @FXML
    private void musterilerGoster(ActionEvent e) {
        menuIcerigiAc(e, "personel-musteriler.fxml");
    }

    @FXML
    private void randevularGoster(ActionEvent e) {
        menuIcerigiAc(e, "randevu-yonetim.fxml");
    }

    @FXML
    private void isEmirleriGoster(ActionEvent e) {
        menuIcerigiAc(e, "is-emri-yonetim.fxml");
    }

    @FXML
    private void servisGecmisiGoster(ActionEvent e) {
        menuIcerigiAc(e, "servis-gecmisi.fxml");
    }
}
