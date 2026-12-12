package com.aracservis.dao;

import com.aracservis.factory.KullaniciFactory;
import com.aracservis.model.Kullanici;
import com.aracservis.model.Rol;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** kullanicilar tablosu için veri erişim sınıfı. */
public class KullaniciDao extends BaseDao<Kullanici> {

    @Override
    protected String getTabloAdi() {
        return "kullanicilar";
    }

    /** Satırdaki rol bilgisine göre doğru alt sınıfı FACTORY üretir. */
    @Override
    protected Kullanici mapRow(ResultSet rs) throws SQLException {
        Kullanici k = KullaniciFactory.olustur(rs.getString("rol"));
        k.setId(rs.getInt("id"));
        k.setAd(rs.getString("ad"));
        k.setSoyad(rs.getString("soyad"));
        k.setEmail(rs.getString("email"));
        k.setTelefon(rs.getString("telefon"));
        k.setSifreHash(rs.getString("sifre_hash"));
        k.setAktif(rs.getInt("aktif") == 1);
        return k;
    }

    @Override
    public int ekle(Kullanici k) {
        int id = eklemeCalistir(
                "INSERT INTO kullanicilar (ad, soyad, email, telefon, sifre_hash, rol, aktif) VALUES (?,?,?,?,?,?,?)",
                k.getAd(), k.getSoyad(), k.getEmail(), k.getTelefon(), k.getSifreHash(),
                k.getRol().name(), k.isAktif());
        k.setId(id);
        return id;
    }

    /** Profil bilgilerini günceller (şifre ve rol hariç). */
    @Override
    public void guncelle(Kullanici k) {
        guncellemeCalistir(
                "UPDATE kullanicilar SET ad = ?, soyad = ?, email = ?, telefon = ?, aktif = ? WHERE id = ?",
                k.getAd(), k.getSoyad(), k.getEmail(), k.getTelefon(), k.isAktif(), k.getId());
    }

    public void sifreGuncelle(int kullaniciId, String yeniSifreHash) {
        guncellemeCalistir("UPDATE kullanicilar SET sifre_hash = ? WHERE id = ?", yeniSifreHash, kullaniciId);
    }

    public Optional<Kullanici> emailIleBul(String email) {
        return tekSorgula("SELECT * FROM kullanicilar WHERE lower(email) = lower(?)", email);
    }

    /** Güncellemede kişinin kendi kaydını saymamak için haricId verilir (yeni kayıtta 0). */
    public boolean emailKullaniliyorMu(String email, int haricId) {
        return sayiSorgula("SELECT COUNT(*) FROM kullanicilar WHERE lower(email) = lower(?) AND id <> ?",
                email, haricId) > 0;
    }

    public List<Kullanici> roleGoreListele(Rol rol) {
        return sorgula("SELECT * FROM kullanicilar WHERE rol = ? ORDER BY ad, soyad", rol.name());
    }

    /** Ad, soyad, e-posta veya telefona göre arama (personel ekranları için). */
    public List<Kullanici> ara(Rol rol, String aranan) {
        String kalip = "%" + aranan.trim() + "%";
        return sorgula("SELECT * FROM kullanicilar WHERE rol = ? AND "
                        + "(ad LIKE ? OR soyad LIKE ? OR (ad || ' ' || soyad) LIKE ? OR email LIKE ? OR telefon LIKE ?) "
                        + "ORDER BY ad, soyad",
                rol.name(), kalip, kalip, kalip, kalip, kalip);
    }

    /**
     * Personel ekranı için müşteri arama: ad, soyad, telefon, e-posta veya
     * müşteriye ait herhangi bir aracın plakası ile eşleşen müşteriler.
     */
    public List<Kullanici> musteriAra(String aranan) {
        String kalip = "%" + aranan.trim() + "%";
        String plakaKalip = "%" + aranan.replaceAll("\\s", "") + "%";
        return sorgula("SELECT * FROM kullanicilar k WHERE k.rol = 'MUSTERI' AND ("
                        + "k.ad LIKE ? OR k.soyad LIKE ? OR (k.ad || ' ' || k.soyad) LIKE ? "
                        + "OR k.telefon LIKE ? OR k.email LIKE ? "
                        + "OR EXISTS (SELECT 1 FROM araclar a WHERE a.musteri_id = k.id "
                        + "AND replace(a.plaka, ' ', '') LIKE ?)) ORDER BY k.ad, k.soyad",
                kalip, kalip, kalip, kalip.replaceAll("\\s", ""), kalip, plakaKalip);
    }
}
