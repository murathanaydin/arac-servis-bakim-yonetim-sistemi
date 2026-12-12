package com.aracservis.controller;

import com.aracservis.model.Yetki;
import com.aracservis.service.BildirimService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;

public class MusteriAnaController extends AnaEkranController {

    @Override
    protected Yetki getGerekliYetki() {
        return Yetki.KENDI_ARACLARINI_YONET;
    }

    @Override
    protected String getKarsilamaMetni() {
        int yeni = new BildirimService().okunmamisSayisi();
        return "Sol menüden araçlarınızı kaydedebilir, servis randevusu oluşturabilir, "
                + "iş emirlerinizin durumunu ve aracınızın bakım geçmişini takip edebilirsiniz."
                + (yeni > 0 ? "\n\n🔔 " + yeni + " yeni bildiriminiz var. \"İş Emri Takibi\" ekranından görebilirsiniz." : "");
    }

    @FXML
    private void araclarimGoster(ActionEvent e) {
        menuIcerigiAc(e, "musteri-araclar.fxml");
    }

    @FXML
    private void randevularimGoster(ActionEvent e) {
        menuIcerigiAc(e, "musteri-randevular.fxml");
    }

    @FXML
    private void servisGecmisiGoster(ActionEvent e) {
        menuIcerigiAc(e, "servis-gecmisi.fxml");
    }

    @FXML
    private void isEmriTakibiGoster(ActionEvent e) {
        menuIcerigiAc(e, "musteri-is-emirleri.fxml");
    }
}
