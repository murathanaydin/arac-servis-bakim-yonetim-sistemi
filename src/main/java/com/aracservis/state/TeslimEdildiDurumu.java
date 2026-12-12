package com.aracservis.state;

/** Son durum: araç müşteriye teslim edildi. Hiçbir geçiş yapılamaz (tüm metotlar varsayılan hatayı verir). */
public class TeslimEdildiDurumu extends IsEmriDurumu {

    public static final String KOD = "TESLIM_EDILDI";

    @Override public String getKod() { return KOD; }
    @Override public String getAd() { return "Teslim Edildi"; }
    @Override public int getSira() { return 5; }
}
