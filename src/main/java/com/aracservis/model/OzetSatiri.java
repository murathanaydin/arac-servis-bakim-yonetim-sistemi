package com.aracservis.model;

import com.aracservis.util.ParaBicimi;

/** Özet/rapor sorgularının tek satırı: bir etiket, bir sayı ve (varsa) bir tutar. */
public record OzetSatiri(String etiket, int sayi, double tutar) {

    // TableView için getter'lar
    public String getEtiket() { return etiket; }
    public int getSayi() { return sayi; }
    public String getTutarMetni() { return ParaBicimi.bicimle(tutar); }
}
