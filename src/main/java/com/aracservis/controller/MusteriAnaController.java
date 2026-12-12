package com.aracservis.controller;

import com.aracservis.model.Yetki;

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
}
