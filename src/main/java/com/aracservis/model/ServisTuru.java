package com.aracservis.model;

/** Servis türü (bakım, yağ değişimi, fren kontrolü, arıza tespiti ...). Fiyat isteğe bağlıdır. */
public class ServisTuru {

    private int id;
    private String ad;
    private String aciklama;
    private Double fiyat;
    private boolean aktif = true;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getAd() { return ad; }
    public void setAd(String ad) { this.ad = ad; }

    public String getAciklama() { return aciklama; }
    public void setAciklama(String aciklama) { this.aciklama = aciklama; }

    public Double getFiyat() { return fiyat; }
    public void setFiyat(Double fiyat) { this.fiyat = fiyat; }

    public boolean isAktif() { return aktif; }
    public void setAktif(boolean aktif) { this.aktif = aktif; }

    public String getFiyatMetni() {
        return fiyat == null ? "-" : String.format(java.util.Locale.forLanguageTag("tr-TR"), "%,.2f ₺", fiyat);
    }

    public String getDurumMetni() {
        return aktif ? "Aktif" : "Pasif";
    }

    @Override
    public String toString() {
        return fiyat == null ? ad : ad + " (" + getFiyatMetni() + ")";
    }
}
