package com.aracservis.dao;

import com.aracservis.model.ServisGecmisi;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/** servis_gecmisi tablosu için veri erişim sınıfı. */
public class ServisGecmisiDao extends BaseDao<ServisGecmisi> {

    @Override
    protected String getTabloAdi() {
        return "servis_gecmisi";
    }

    @Override
    protected String temelSorgu() {
        return "SELECT t.*, a.plaka, a.marka || ' ' || a.model AS arac_marka_model, "
                + "m.ad || ' ' || m.soyad AS musteri_ad_soyad, s.ad AS servis_turu_adi "
                + "FROM servis_gecmisi t "
                + "JOIN araclar a ON a.id = t.arac_id "
                + "JOIN kullanicilar m ON m.id = a.musteri_id "
                + "LEFT JOIN is_emirleri ie ON ie.id = t.is_emri_id "
                + "LEFT JOIN randevular r ON r.id = ie.randevu_id "
                + "LEFT JOIN servis_turleri s ON s.id = r.servis_turu_id";
    }

    @Override
    protected ServisGecmisi mapRow(ResultSet rs) throws SQLException {
        ServisGecmisi g = new ServisGecmisi();
        g.setId(rs.getInt("id"));
        g.setAracId(rs.getInt("arac_id"));
        g.setIsEmriId(rs.getInt("is_emri_id"));
        g.setTarih(tarihOku(rs.getString("tarih")));
        g.setKilometre(rs.getInt("kilometre"));
        g.setYapilanIslemler(rs.getString("yapilan_islemler"));
        g.setUcret(rs.getDouble("ucret"));
        g.setPlaka(rs.getString("plaka"));
        g.setAracMarkaModel(rs.getString("arac_marka_model"));
        g.setMusteriAdSoyad(rs.getString("musteri_ad_soyad"));
        g.setServisTuruAdi(rs.getString("servis_turu_adi"));
        return g;
    }

    @Override
    public int ekle(ServisGecmisi g) {
        int id = eklemeCalistir("INSERT INTO servis_gecmisi (arac_id, is_emri_id, tarih, kilometre, "
                        + "yapilan_islemler, ucret) VALUES (?,?,?,?,?,?)",
                g.getAracId(), g.getIsEmriId(), tarihYaz(g.getTarih()), g.getKilometre(),
                g.getYapilanIslemler(), g.getUcret());
        g.setId(id);
        return id;
    }

    @Override
    public void guncelle(ServisGecmisi g) {
        guncellemeCalistir("UPDATE servis_gecmisi SET kilometre = ?, yapilan_islemler = ?, ucret = ? WHERE id = ?",
                g.getKilometre(), g.getYapilanIslemler(), g.getUcret(), g.getId());
    }

    public boolean isEmriIcinVarMi(int isEmriId) {
        return sayiSorgula("SELECT COUNT(*) FROM servis_gecmisi WHERE is_emri_id = ?", isEmriId) > 0;
    }

    public List<ServisGecmisi> aracGecmisi(int aracId) {
        return sorgula(temelSorgu() + " WHERE t.arac_id = ? ORDER BY t.tarih DESC", aracId);
    }

    public List<ServisGecmisi> musteriGecmisi(int musteriId) {
        return sorgula(temelSorgu() + " WHERE a.musteri_id = ? ORDER BY t.tarih DESC", musteriId);
    }

    /** Personel/yönetici: plaka veya müşteri adına göre arama (boşsa tümü). */
    public List<ServisGecmisi> ara(String metin) {
        if (metin == null || metin.isBlank()) {
            return sorgula(temelSorgu() + " ORDER BY t.tarih DESC");
        }
        return sorgula(temelSorgu() + " WHERE replace(a.plaka, ' ', '') LIKE ? OR (m.ad || ' ' || m.soyad) LIKE ? "
                + "ORDER BY t.tarih DESC", "%" + metin.replaceAll("\\s", "") + "%", "%" + metin.trim() + "%");
    }
}
