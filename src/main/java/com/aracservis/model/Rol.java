package com.aracservis.model;

/** Sistemdeki kullanıcı rolleri. Veritabanında enum adı (ör. "MUSTERI") olarak saklanır. */
public enum Rol {
    MUSTERI("Müşteri"),
    PERSONEL("Servis Personeli"),
    YONETICI("Yönetici");

    private final String gorunenAd;

    Rol(String gorunenAd) {
        this.gorunenAd = gorunenAd;
    }

    public String getGorunenAd() {
        return gorunenAd;
    }

    @Override
    public String toString() {
        return gorunenAd;
    }
}
