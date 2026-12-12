package com.aracservis.service;

import com.aracservis.dao.KullaniciDao;
import com.aracservis.exception.IsKuraliException;
import com.aracservis.factory.KullaniciFactory;
import com.aracservis.model.Kullanici;
import com.aracservis.model.Rol;
import com.aracservis.util.Dogrulama;
import com.aracservis.util.PasswordUtil;
import com.aracservis.util.SessionManager;

import java.util.Optional;

/** Giriş, müşteri kaydı ve çıkış işlemlerinin iş kuralları. */
public class AuthService {

    private final KullaniciDao kullaniciDao = new KullaniciDao();

    /**
     * E-posta ve şifreyi doğrular, başarılıysa oturumu açar.
     * Güvenlik için "e-posta yok" ve "şifre yanlış" durumlarında aynı mesaj verilir.
     */
    public Kullanici girisYap(String email, String sifre) {
        String temizEmail = Dogrulama.zorunlu(email, "E-posta");
        if (sifre == null || sifre.isEmpty()) {
            throw new IsKuraliException("Şifre alanı boş bırakılamaz.");
        }

        Optional<Kullanici> bulunan = kullaniciDao.emailIleBul(temizEmail);
        if (bulunan.isEmpty() || !PasswordUtil.dogrula(sifre, bulunan.get().getSifreHash())) {
            throw new IsKuraliException("E-posta veya şifre hatalı.");
        }

        Kullanici kullanici = bulunan.get();
        if (!kullanici.isAktif()) {
            throw new IsKuraliException("Hesabınız pasif durumdadır. Lütfen servis yönetimiyle iletişime geçiniz.");
        }

        SessionManager.getInstance().oturumAc(kullanici);
        return kullanici;
    }

    /** Kayıt ekranından yalnızca MÜŞTERİ hesabı oluşturulabilir; personeli yönetici ekler. */
    public Kullanici musteriKaydet(String ad, String soyad, String email, String telefon,
                                   String sifre, String sifreTekrar) {
        String temizAd = Dogrulama.adSoyad(ad, "Ad");
        String temizSoyad = Dogrulama.adSoyad(soyad, "Soyad");
        String temizEmail = Dogrulama.email(email);
        String temizTelefon = Dogrulama.telefon(telefon);
        Dogrulama.sifre(sifre, sifreTekrar);

        if (kullaniciDao.emailKullaniliyorMu(temizEmail, 0)) {
            throw new IsKuraliException("Bu e-posta adresiyle kayıtlı bir hesap zaten var.");
        }

        Kullanici musteri = KullaniciFactory.olustur(Rol.MUSTERI, temizAd, temizSoyad,
                temizEmail, temizTelefon, PasswordUtil.hash(sifre));
        kullaniciDao.ekle(musteri);
        return musteri;
    }

    public void cikisYap() {
        SessionManager.getInstance().oturumKapat();
    }
}
