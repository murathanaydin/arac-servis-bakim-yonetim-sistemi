package com.aracservis.model;

import java.util.Set;

/**
 * ABSTRACT CLASS 1: Kullanici
 *
 * Müşteri, servis personeli ve yöneticinin ORTAK ÖZELLİKLERİNİ (id, ad, soyad, e-posta,
 * telefon, şifre, aktiflik) ve ORTAK DAVRANIŞINI (yetki kontrolü, ad-soyad gösterimi) tanımlar.
 *
 * Role göre DEĞİŞEN kısımlar soyut bırakılmıştır; her alt sınıf kendisi doldurur:
 *  - getRol()          : kullanıcının rolü
 *  - getYetkiler()     : rolün sahip olduğu yetkiler (rol bazlı yetkilendirme)
 *  - getAnaEkranFxml() : girişten sonra açılacak ana ekran
 *
 * Bu sayede "if (rol == MUSTERI) ... else if (rol == PERSONEL) ..." kontrolleri yazmak
 * yerine çok biçimlilik (polymorphism) kullanılır: kullanici.yetkiliMi(...) çağrısı
 * nesnenin gerçek türüne göre doğru sonucu verir.
 *
 * Alt sınıflar: Musteri, ServisPersoneli, Yonetici
 */
public abstract class Kullanici {

    private int id;
    private String ad;
    private String soyad;
    private String email;
    private String telefon;
    private String sifreHash;
    private boolean aktif = true;

    // ---------- Alt sınıfların doldurması gereken soyut metotlar ----------

    public abstract Rol getRol();

    protected abstract Set<Yetki> getYetkiler();

    public abstract String getAnaEkranFxml();

    // ---------- Tüm kullanıcılar için ortak davranış ----------

    /** Pasif hesaplar hiçbir yetkiye sahip değildir. */
    public final boolean yetkiliMi(Yetki yetki) {
        return aktif && getYetkiler().contains(yetki);
    }

    public String getAdSoyad() {
        return ad + " " + soyad;
    }

    // ---------- Getter / Setter ----------

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getAd() { return ad; }
    public void setAd(String ad) { this.ad = ad; }

    public String getSoyad() { return soyad; }
    public void setSoyad(String soyad) { this.soyad = soyad; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTelefon() { return telefon; }
    public void setTelefon(String telefon) { this.telefon = telefon; }

    public String getSifreHash() { return sifreHash; }
    public void setSifreHash(String sifreHash) { this.sifreHash = sifreHash; }

    public boolean isAktif() { return aktif; }
    public void setAktif(boolean aktif) { this.aktif = aktif; }

    /** TableView'de hesap durumunu göstermek için. */
    public String getDurumMetni() {
        return aktif ? "Aktif" : "Pasif";
    }

    /** TableView'de rol sütunu göstermek için. */
    public String getRolAdi() {
        return getRol().getGorunenAd();
    }

    @Override
    public String toString() {
        return getAdSoyad() + " (" + getRolAdi() + ")";
    }
}
