package com.aracservis.service;

import com.aracservis.dao.KullaniciDao;
import com.aracservis.exception.IsKuraliException;
import com.aracservis.model.Kullanici;
import com.aracservis.model.Yetki;
import com.aracservis.util.Dogrulama;
import com.aracservis.util.PasswordUtil;
import com.aracservis.util.SessionManager;

/** Oturum açmış kullanıcının kendi profil ve şifre işlemleri (tüm roller). */
public class ProfilService {

    private final KullaniciDao kullaniciDao = new KullaniciDao();

    public Kullanici profilGuncelle(String ad, String soyad, String email, String telefon) {
        Kullanici k = SessionManager.getInstance().yetkiGerektir(Yetki.PROFIL_YONET);

        String temizAd = Dogrulama.adSoyad(ad, "Ad");
        String temizSoyad = Dogrulama.adSoyad(soyad, "Soyad");
        String temizEmail = Dogrulama.email(email);
        String temizTelefon = Dogrulama.telefon(telefon);

        if (kullaniciDao.emailKullaniliyorMu(temizEmail, k.getId())) {
            throw new IsKuraliException("Bu e-posta adresi başka bir hesap tarafından kullanılıyor.");
        }

        k.setAd(temizAd);
        k.setSoyad(temizSoyad);
        k.setEmail(temizEmail);
        k.setTelefon(temizTelefon);
        kullaniciDao.guncelle(k);
        return k;
    }

    public void sifreDegistir(String mevcutSifre, String yeniSifre, String yeniSifreTekrar) {
        Kullanici k = SessionManager.getInstance().yetkiGerektir(Yetki.PROFIL_YONET);

        if (mevcutSifre == null || !PasswordUtil.dogrula(mevcutSifre, k.getSifreHash())) {
            throw new IsKuraliException("Mevcut şifreniz hatalı.");
        }
        Dogrulama.sifre(yeniSifre, yeniSifreTekrar);
        if (yeniSifre.equals(mevcutSifre)) {
            throw new IsKuraliException("Yeni şifre mevcut şifreyle aynı olamaz.");
        }

        String yeniHash = PasswordUtil.hash(yeniSifre);
        kullaniciDao.sifreGuncelle(k.getId(), yeniHash);
        k.setSifreHash(yeniHash);
    }
}
