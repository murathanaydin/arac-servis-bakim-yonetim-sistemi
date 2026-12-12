package com.aracservis.service;

import com.aracservis.dao.KullaniciDao;
import com.aracservis.exception.IsKuraliException;
import com.aracservis.factory.KullaniciFactory;
import com.aracservis.model.Kullanici;
import com.aracservis.model.Rol;
import com.aracservis.model.Yetki;
import com.aracservis.util.Dogrulama;
import com.aracservis.util.PasswordUtil;
import com.aracservis.util.SessionManager;

import java.util.List;

/**
 * Personelin müşteri kayıtlarını, yöneticinin servis personeli kayıtlarını yönettiği işlemler.
 *
 * Yeni kullanıcı nesnesi her zaman KullaniciFactory ile üretilir: müşteri de personel de
 * aynı "yeniKullaniciKaydet" metodundan geçer, hangi alt sınıfın oluşacağına rol karar verir.
 */
public class KullaniciYonetimService {

    private final KullaniciDao kullaniciDao = new KullaniciDao();

    // ---------- Müşteri işlemleri (servis personeli) ----------

    /** Ad, soyad, telefon, e-posta veya araç plakasına göre arama; boşsa tüm müşteriler. */
    public List<Kullanici> musteriAra(String aranan) {
        SessionManager.getInstance().yetkiGerektir(Yetki.MUSTERI_YONET);
        if (aranan == null || aranan.isBlank()) {
            return kullaniciDao.roleGoreListele(Rol.MUSTERI);
        }
        return kullaniciDao.musteriAra(aranan);
    }

    /** Personel, servise gelen müşteri için hesap açar; müşteri geçici şifreyle girip şifresini değiştirir. */
    public Kullanici musteriEkle(String ad, String soyad, String email, String telefon, String geciciSifre) {
        SessionManager.getInstance().yetkiGerektir(Yetki.MUSTERI_YONET);
        return yeniKullaniciKaydet(Rol.MUSTERI, ad, soyad, email, telefon, geciciSifre, true);
    }

    public Kullanici musteriGuncelle(int musteriId, String ad, String soyad, String email, String telefon) {
        SessionManager.getInstance().yetkiGerektir(Yetki.MUSTERI_YONET);
        Kullanici k = roldekiKullaniciyiGetir(musteriId, Rol.MUSTERI);
        bilgileriGuncelle(k, ad, soyad, email, telefon, k.isAktif(), null);
        return k;
    }

    // ---------- Servis personeli işlemleri (yönetici) ----------

    public List<Kullanici> personelListele() {
        SessionManager.getInstance().yetkiGerektir(Yetki.PERSONEL_YONET);
        return kullaniciDao.roleGoreListele(Rol.PERSONEL);
    }

    public Kullanici personelEkle(String ad, String soyad, String email, String telefon,
                                  String sifre, boolean aktif) {
        SessionManager.getInstance().yetkiGerektir(Yetki.PERSONEL_YONET);
        return yeniKullaniciKaydet(Rol.PERSONEL, ad, soyad, email, telefon, sifre, aktif);
    }

    /**
     * Personel bilgilerini günceller. Personel silinmez (geçmiş iş emirlerinde adı kalmalı);
     * işten ayrılan personel "pasif" yapılır ve sisteme giriş yapamaz.
     * yeniSifre boş bırakılırsa şifre değişmez.
     */
    public Kullanici personelGuncelle(int personelId, String ad, String soyad, String email, String telefon,
                                      boolean aktif, String yeniSifre) {
        SessionManager.getInstance().yetkiGerektir(Yetki.PERSONEL_YONET);
        Kullanici k = roldekiKullaniciyiGetir(personelId, Rol.PERSONEL);
        bilgileriGuncelle(k, ad, soyad, email, telefon, aktif, yeniSifre);
        return k;
    }

    // ---------- Ortak yardımcılar ----------

    private Kullanici yeniKullaniciKaydet(Rol rol, String ad, String soyad, String email,
                                          String telefon, String sifre, boolean aktif) {
        String temizAd = Dogrulama.adSoyad(ad, "Ad");
        String temizSoyad = Dogrulama.adSoyad(soyad, "Soyad");
        String temizEmail = Dogrulama.email(email);
        String temizTelefon = Dogrulama.telefon(telefon);
        Dogrulama.sifre(sifre, sifre);
        if (kullaniciDao.emailKullaniliyorMu(temizEmail, 0)) {
            throw new IsKuraliException("Bu e-posta adresiyle kayıtlı bir hesap zaten var.");
        }

        // FACTORY: rol bilgisine göre Musteri veya ServisPersoneli nesnesi üretilir
        Kullanici k = KullaniciFactory.olustur(rol, temizAd, temizSoyad, temizEmail,
                temizTelefon, PasswordUtil.hash(sifre));
        k.setAktif(aktif);
        kullaniciDao.ekle(k);
        return k;
    }

    private void bilgileriGuncelle(Kullanici k, String ad, String soyad, String email, String telefon,
                                   boolean aktif, String yeniSifre) {
        String temizAd = Dogrulama.adSoyad(ad, "Ad");
        String temizSoyad = Dogrulama.adSoyad(soyad, "Soyad");
        String temizEmail = Dogrulama.email(email);
        String temizTelefon = Dogrulama.telefon(telefon);
        boolean sifreDegisecek = yeniSifre != null && !yeniSifre.isBlank();
        if (sifreDegisecek) {
            Dogrulama.sifre(yeniSifre, yeniSifre);
        }
        if (kullaniciDao.emailKullaniliyorMu(temizEmail, k.getId())) {
            throw new IsKuraliException("Bu e-posta adresi başka bir hesap tarafından kullanılıyor.");
        }

        k.setAd(temizAd);
        k.setSoyad(temizSoyad);
        k.setEmail(temizEmail);
        k.setTelefon(temizTelefon);
        k.setAktif(aktif);
        kullaniciDao.guncelle(k);
        if (sifreDegisecek) {
            String hash = PasswordUtil.hash(yeniSifre);
            kullaniciDao.sifreGuncelle(k.getId(), hash);
            k.setSifreHash(hash);
        }
    }

    private Kullanici roldekiKullaniciyiGetir(int id, Rol rol) {
        Kullanici k = kullaniciDao.bulById(id)
                .orElseThrow(() -> new IsKuraliException("Kullanıcı kaydı bulunamadı."));
        if (k.getRol() != rol) {
            throw new IsKuraliException("Seçilen kayıt bir " + rol.getGorunenAd().toLowerCase(java.util.Locale.forLanguageTag("tr-TR")) + " kaydı değil.");
        }
        return k;
    }
}
