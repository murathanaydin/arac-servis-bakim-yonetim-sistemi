package com.aracservis.strategy;

/** Garanti kapsamı: değişen parçalar garanti kapsamında ücretsizdir, yalnızca işçilik alınır. */
public class GarantiKapsamiStratejisi implements UcretHesaplamaStratejisi {

    public static final String KOD = "GARANTI";

    @Override public String getKod() { return KOD; }
    @Override public String getAd() { return "Garanti kapsamı (parça ücretsiz)"; }

    @Override
    public UcretHesabi hesapla(double iscilik, double parca) {
        return UcretHesabi.olustur("garanti", iscilik, parca, parca);
    }

    @Override
    public String toString() { return getAd(); }
}
