package com.aracservis.dao;

import com.aracservis.model.ServisTuru;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/** servis_turleri tablosu için veri erişim sınıfı. */
public class ServisTuruDao extends BaseDao<ServisTuru> {

    @Override
    protected String getTabloAdi() {
        return "servis_turleri";
    }

    @Override
    protected ServisTuru mapRow(ResultSet rs) throws SQLException {
        ServisTuru s = new ServisTuru();
        s.setId(rs.getInt("id"));
        s.setAd(rs.getString("ad"));
        s.setAciklama(rs.getString("aciklama"));
        double fiyat = rs.getDouble("fiyat");
        s.setFiyat(rs.wasNull() ? null : fiyat);
        s.setAktif(rs.getInt("aktif") == 1);
        return s;
    }

    @Override
    public int ekle(ServisTuru s) {
        int id = eklemeCalistir("INSERT INTO servis_turleri (ad, aciklama, fiyat, aktif) VALUES (?,?,?,?)",
                s.getAd(), s.getAciklama(), s.getFiyat(), s.isAktif());
        s.setId(id);
        return id;
    }

    @Override
    public void guncelle(ServisTuru s) {
        guncellemeCalistir("UPDATE servis_turleri SET ad = ?, aciklama = ?, fiyat = ?, aktif = ? WHERE id = ?",
                s.getAd(), s.getAciklama(), s.getFiyat(), s.isAktif(), s.getId());
    }

    /** Müşterinin randevu oluştururken seçebileceği türler. */
    public List<ServisTuru> aktifTurler() {
        return sorgula(temelSorgu() + " WHERE t.aktif = 1 ORDER BY t.ad");
    }

    public List<ServisTuru> adaGoreTumu() {
        return sorgula(temelSorgu() + " ORDER BY t.aktif DESC, t.ad");
    }

    /** Bu türün kaç randevuda kullanıldığı (silme kontrolü). */
    public int kullanimSayisi(int servisTuruId) {
        return sayiSorgula("SELECT COUNT(*) FROM randevular WHERE servis_turu_id = ?", servisTuruId);
    }
}
