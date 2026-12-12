package com.aracservis.model;

/**
 * Rol bazlı yetkilendirmede kullanılan işlem yetkileri.
 * Hangi rolün hangi yetkilere sahip olduğunu Kullanici alt sınıfları belirler.
 */
public enum Yetki {
    // Ortak
    PROFIL_YONET,

    // Müşteri: yalnızca kendi kayıtları
    KENDI_ARACLARINI_YONET,
    KENDI_RANDEVULARINI_YONET,
    KENDI_SERVIS_GECMISINI_GORUNTULE,

    // Servis personeli
    MUSTERI_YONET,
    ARAC_YONET,
    RANDEVU_YONET,
    IS_EMRI_YONET,
    TUM_SERVIS_GECMISINI_GORUNTULE,

    // Yönetici
    PERSONEL_YONET,
    SERVIS_TURU_YONET,
    TUM_RANDEVU_VE_IS_EMIRLERINI_LISTELE,
    OZET_RAPOR_GORUNTULE
}
