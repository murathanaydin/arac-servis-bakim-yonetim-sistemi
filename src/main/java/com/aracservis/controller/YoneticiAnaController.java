package com.aracservis.controller;

import com.aracservis.model.Yetki;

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
}
