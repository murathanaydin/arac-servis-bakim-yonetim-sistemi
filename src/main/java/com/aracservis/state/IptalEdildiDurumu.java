package com.aracservis.state;

/** Son durum: iş emri iptal edildi. Hiçbir geçiş yapılamaz (tüm metotlar varsayılan hatayı verir). */
public class IptalEdildiDurumu extends IsEmriDurumu {

    public static final String KOD = "IPTAL_EDILDI";

    @Override public String getKod() { return KOD; }
    @Override public String getAd() { return "İptal Edildi"; }
    @Override public int getSira() { return 0; }
}
