package com.aracservis.strategy;

import com.aracservis.util.ParaBicimi;

/**
 * Bir ücret stratejisinin hesapladığı sonuç.
 * araToplam = işçilik + parça − indirim;  KDV = araToplam × %20;  toplam = araToplam + KDV
 */
public record UcretHesabi(double iscilik, double parca, double indirim, double kdv, double toplam,
                          String stratejiAdi) {

    public static final double KDV_ORANI = 0.20;

    public static UcretHesabi olustur(String stratejiAdi, double iscilik, double parca, double indirim) {
        double araToplam = yuvarla(iscilik + parca - indirim);
        double kdv = yuvarla(araToplam * KDV_ORANI);
        return new UcretHesabi(yuvarla(iscilik), yuvarla(parca), yuvarla(indirim), kdv,
                yuvarla(araToplam + kdv), stratejiAdi);
    }

    private static double yuvarla(double d) {
        return Math.round(d * 100) / 100.0;
    }

    /** Ekranda ve detayda gösterilecek döküm. */
    public String dokum() {
        return "İşçilik: " + ParaBicimi.bicimle(iscilik)
                + "\nParça/malzeme: " + ParaBicimi.bicimle(parca)
                + (indirim > 0 ? "\nİndirim (" + stratejiAdi + "): −" + ParaBicimi.bicimle(indirim) : "")
                + "\nKDV (%20): " + ParaBicimi.bicimle(kdv)
                + "\nTOPLAM: " + ParaBicimi.bicimle(toplam);
    }
}
