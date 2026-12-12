package com.aracservis.model;

/** Servis randevusunun durumları. */
public enum RandevuDurumu {
    BEKLIYOR("Onay Bekliyor", true),
    ONAYLANDI("Onaylandı", true),
    IPTAL_EDILDI("İptal Edildi", false),
    TAMAMLANDI("Tamamlandı", false);

    private final String gorunenAd;
    /** Aktif randevular kapasite ve çakışma hesabına dahil edilir. */
    private final boolean aktif;

    RandevuDurumu(String gorunenAd, boolean aktif) {
        this.gorunenAd = gorunenAd;
        this.aktif = aktif;
    }

    public String getGorunenAd() { return gorunenAd; }

    public boolean isAktif() { return aktif; }

    @Override
    public String toString() { return gorunenAd; }
}
