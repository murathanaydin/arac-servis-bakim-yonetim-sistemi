package com.aracservis.dao;

import com.aracservis.model.Bildirim;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/** bildirimler tablosu için veri erişim sınıfı. */
public class BildirimDao extends BaseDao<Bildirim> {

    @Override
    protected String getTabloAdi() {
        return "bildirimler";
    }

    @Override
    protected Bildirim mapRow(ResultSet rs) throws SQLException {
        Bildirim b = new Bildirim();
        b.setId(rs.getInt("id"));
        b.setKullaniciId(rs.getInt("kullanici_id"));
        b.setMesaj(rs.getString("mesaj"));
        b.setOkundu(rs.getInt("okundu") == 1);
        b.setTarih(tarihOku(rs.getString("tarih")));
        return b;
    }

    @Override
    public int ekle(Bildirim b) {
        LocalDateTime t = b.getTarih() == null ? LocalDateTime.now() : b.getTarih();
        int id = eklemeCalistir("INSERT INTO bildirimler (kullanici_id, mesaj, okundu, tarih) VALUES (?,?,?,?)",
                b.getKullaniciId(), b.getMesaj(), b.isOkundu(), tarihYaz(t));
        b.setId(id);
        return id;
    }

    @Override
    public void guncelle(Bildirim b) {
        guncellemeCalistir("UPDATE bildirimler SET okundu = ? WHERE id = ?", b.isOkundu(), b.getId());
    }

    public void bildirimGonder(int kullaniciId, String mesaj) {
        Bildirim b = new Bildirim();
        b.setKullaniciId(kullaniciId);
        b.setMesaj(mesaj);
        ekle(b);
    }

    public List<Bildirim> kullanicininBildirimleri(int kullaniciId) {
        return sorgula(temelSorgu() + " WHERE t.kullanici_id = ? ORDER BY t.id DESC LIMIT 50", kullaniciId);
    }

    public int okunmamisSayisi(int kullaniciId) {
        return sayiSorgula("SELECT COUNT(*) FROM bildirimler WHERE kullanici_id = ? AND okundu = 0", kullaniciId);
    }

    public void tumunuOkunduYap(int kullaniciId) {
        guncellemeCalistir("UPDATE bildirimler SET okundu = 1 WHERE kullanici_id = ? AND okundu = 0", kullaniciId);
    }
}
