package com.aracservis.dao;

import com.aracservis.model.Arac;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/** araclar tablosu için veri erişim sınıfı. */
public class AracDao extends BaseDao<Arac> {

    @Override
    protected String getTabloAdi() {
        return "araclar";
    }

    @Override
    protected String temelSorgu() {
        return "SELECT t.*, k.ad || ' ' || k.soyad AS musteri_ad_soyad "
                + "FROM araclar t JOIN kullanicilar k ON k.id = t.musteri_id";
    }

    @Override
    protected Arac mapRow(ResultSet rs) throws SQLException {
        Arac a = new Arac();
        a.setId(rs.getInt("id"));
        a.setMusteriId(rs.getInt("musteri_id"));
        a.setPlaka(rs.getString("plaka"));
        a.setMarka(rs.getString("marka"));
        a.setModel(rs.getString("model"));
        a.setModelYili(rs.getInt("model_yili"));
        a.setKilometre(rs.getInt("kilometre"));
        a.setMusteriAdSoyad(rs.getString("musteri_ad_soyad"));
        return a;
    }

    @Override
    public int ekle(Arac a) {
        int id = eklemeCalistir(
                "INSERT INTO araclar (musteri_id, plaka, marka, model, model_yili, kilometre) VALUES (?,?,?,?,?,?)",
                a.getMusteriId(), a.getPlaka(), a.getMarka(), a.getModel(), a.getModelYili(), a.getKilometre());
        a.setId(id);
        return id;
    }

    @Override
    public void guncelle(Arac a) {
        guncellemeCalistir(
                "UPDATE araclar SET plaka = ?, marka = ?, model = ?, model_yili = ?, kilometre = ? WHERE id = ?",
                a.getPlaka(), a.getMarka(), a.getModel(), a.getModelYili(), a.getKilometre(), a.getId());
    }

    public List<Arac> musterininAraclari(int musteriId) {
        return sorgula(temelSorgu() + " WHERE t.musteri_id = ? ORDER BY t.plaka", musteriId);
    }

    /** Güncellemede aracın kendisini saymamak için haricId verilir (yeni kayıtta 0). */
    public boolean plakaKullaniliyorMu(String plaka, int haricId) {
        return sayiSorgula("SELECT COUNT(*) FROM araclar WHERE plaka = ? AND id <> ?", plaka, haricId) > 0;
    }

    /** Araca ait randevu sayısı (silme kontrolü için). */
    public int randevuSayisi(int aracId) {
        return sayiSorgula("SELECT COUNT(*) FROM randevular WHERE arac_id = ?", aracId);
    }

    /** Plaka, marka, model veya müşteri adına göre arama (personel ekranları için). */
    public List<Arac> ara(String aranan) {
        String kalip = "%" + aranan.trim() + "%";
        return sorgula(temelSorgu() + " WHERE t.plaka LIKE ? OR replace(t.plaka, ' ', '') LIKE ? "
                        + "OR t.marka LIKE ? OR t.model LIKE ? OR (k.ad || ' ' || k.soyad) LIKE ? ORDER BY t.plaka",
                kalip, kalip.replace(" ", ""), kalip, kalip, kalip);
    }
}
