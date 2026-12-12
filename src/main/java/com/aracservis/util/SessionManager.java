package com.aracservis.util;

import com.aracservis.exception.YetkisizErisimException;
import com.aracservis.model.Kullanici;
import com.aracservis.model.Yetki;

/**
 * SINGLETON DESENİ (ikinci kullanım)
 *
 * Giriş yapan kullanıcının bilgisi uygulamanın her ekranında gereklidir.
 * Tek bir oturum nesnesi olduğundan, tüm controller ve servisler aynı kullanıcıyı görür;
 * kullanıcı nesnesini ekrandan ekrana parametre olarak taşımak gerekmez.
 *
 * Rol bazlı yetkilendirmenin merkezi kontrol noktası da burasıdır (yetkiGerektir).
 */
public final class SessionManager {

    private static SessionManager instance;
    private Kullanici aktifKullanici;

    private SessionManager() { }

    public static synchronized SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public void oturumAc(Kullanici kullanici) {
        this.aktifKullanici = kullanici;
    }

    public void oturumKapat() {
        this.aktifKullanici = null;
    }

    public boolean girisYapildiMi() {
        return aktifKullanici != null;
    }

    public Kullanici getAktifKullanici() {
        return aktifKullanici;
    }

    /**
     * Oturum yoksa veya aktif kullanıcının rolü verilen yetkiye sahip değilse
     * YetkisizErisimException fırlatır. Ekranlar ve servis metotları bunu çağırır.
     */
    public Kullanici yetkiGerektir(Yetki yetki) {
        if (aktifKullanici == null) {
            throw new YetkisizErisimException("Bu işlem için önce giriş yapmalısınız.");
        }
        if (!aktifKullanici.yetkiliMi(yetki)) {
            throw new YetkisizErisimException(aktifKullanici.getRolAdi()
                    + " rolünün bu işlem için yetkisi bulunmamaktadır.");
        }
        return aktifKullanici;
    }

    /** Verilen yetkilerden en az birine sahip olmayı gerektirir (ör. personel VEYA yönetici ekranı). */
    public Kullanici herhangiYetkiGerektir(Yetki... yetkiler) {
        if (aktifKullanici == null) {
            throw new YetkisizErisimException("Bu işlem için önce giriş yapmalısınız.");
        }
        for (Yetki y : yetkiler) {
            if (aktifKullanici.yetkiliMi(y)) {
                return aktifKullanici;
            }
        }
        throw new YetkisizErisimException(aktifKullanici.getRolAdi()
                + " rolünün bu işlem için yetkisi bulunmamaktadır.");
    }

    /**
     * Bir müşteriye ait kayıt (araç, randevu...) üzerinde işlem yapılabilir mi?
     *  - Müşteri: kendiYetkisi varsa ve kayıt kendisine aitse
     *  - Personel/Yönetici: yonetimYetkisi varsa tüm müşterilerin kayıtları
     * Böylece müşteriler yalnızca kendi kayıtlarına erişebilir.
     */
    public Kullanici kayitErisimKontrol(int kayitSahibiMusteriId, Yetki kendiYetkisi, Yetki yonetimYetkisi) {
        if (aktifKullanici == null) {
            throw new YetkisizErisimException("Bu işlem için önce giriş yapmalısınız.");
        }
        if (yonetimYetkisi != null && aktifKullanici.yetkiliMi(yonetimYetkisi)) {
            return aktifKullanici;
        }
        if (aktifKullanici.yetkiliMi(kendiYetkisi) && aktifKullanici.getId() == kayitSahibiMusteriId) {
            return aktifKullanici;
        }
        throw new YetkisizErisimException("Bu kayıt üzerinde işlem yapma yetkiniz bulunmamaktadır.");
    }
}
