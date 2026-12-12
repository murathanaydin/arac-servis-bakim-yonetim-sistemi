package com.aracservis.controller;

import com.aracservis.model.Yetki;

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
}
