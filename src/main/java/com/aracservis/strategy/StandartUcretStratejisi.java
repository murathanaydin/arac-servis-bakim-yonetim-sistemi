package com.aracservis.strategy;

/** Standart ücret: işçilik ve parça tam ücretle alınır. */
public class StandartUcretStratejisi implements UcretHesaplamaStratejisi {

    public static final String KOD = "STANDART";

    @Override public String getKod() { return KOD; }
    @Override public String getAd() { return "Standart ücret"; }

    @Override
    public UcretHesabi hesapla(double iscilik, double parca) {
        return UcretHesabi.olustur(getAd(), iscilik, parca, 0);
    }

    @Override
    public String toString() { return getAd(); }
}
