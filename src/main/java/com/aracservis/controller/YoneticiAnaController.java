package com.aracservis.controller;

import com.aracservis.model.Yetki;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;

public class YoneticiAnaController extends AnaEkranController {

    @Override
    protected Yetki getGerekliYetki() {
        return Yetki.PERSONEL_YONET;
    }

    @Override
    protected String getKarsilamaMetni() {
        return "Sol menüden servis personelini ve servis türlerini yönetebilir, tüm randevu ve "
                + "iş emirlerini listeleyebilir, servis özet bilgilerini görüntüleyebilirsiniz.";
    }

    @FXML
    private void personelGoster(ActionEvent e) {
        menuIcerigiAc(e, "yonetici-personel.fxml");
    }

    @FXML
    private void servisTurleriGoster(ActionEvent e) {
        menuIcerigiAc(e, "yonetici-servis-turleri.fxml");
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

    @FXML
    private void ozetGoster(ActionEvent e) {
        menuIcerigiAc(e, "yonetici-ozet.fxml");
    }
}
