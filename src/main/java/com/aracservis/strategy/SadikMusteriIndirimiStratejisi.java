package com.aracservis.strategy;

/** Sadık müşteri indirimi: işçilik ve parça toplamına %10 indirim uygulanır. */
public class SadikMusteriIndirimiStratejisi implements UcretHesaplamaStratejisi {

    public static final String KOD = "SADIK_MUSTERI";
    private static final double INDIRIM_ORANI = 0.10;

    @Override public String getKod() { return KOD; }
    @Override public String getAd() { return "Sadık müşteri indirimi (%10)"; }

    @Override
    public UcretHesabi hesapla(double iscilik, double parca) {
        return UcretHesabi.olustur("sadık müşteri %10", iscilik, parca, (iscilik + parca) * INDIRIM_ORANI);
    }

    @Override
    public String toString() { return getAd(); }
}
