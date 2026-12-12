package com.aracservis.dao;

import com.aracservis.model.Randevu;
import com.aracservis.model.RandevuDurumu;
import com.aracservis.model.RandevuFiltresi;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** randevular tablosu için veri erişim sınıfı. */
public class RandevuDao extends BaseDao<Randevu> {

    /** Veritabanında tarih-saat "yyyy-MM-dd HH:mm" metni olarak tutulur (sıralanabilir). */
    public static final DateTimeFormatter DB_FORMATI = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /** Kapasite ve çakışma hesaplarına giren durumlar. */
    private static final String AKTIF_DURUMLAR = "('BEKLIYOR', 'ONAYLANDI')";

    @Override
    protected String getTabloAdi() {
        return "randevular";
    }

    @Override
    protected String temelSorgu() {
        return "SELECT t.*, a.plaka, a.marka || ' ' || a.model AS arac_marka_model, a.musteri_id, "
                + "s.ad AS servis_turu_adi, k.ad || ' ' || k.soyad AS musteri_ad_soyad, "
                + "(SELECT COUNT(*) FROM is_emirleri ie WHERE ie.randevu_id = t.id) AS is_emri_sayisi "
                + "FROM randevular t "
                + "JOIN araclar a ON a.id = t.arac_id "
                + "JOIN servis_turleri s ON s.id = t.servis_turu_id "
                + "JOIN kullanicilar k ON k.id = a.musteri_id";
    }

    @Override
    protected Randevu mapRow(ResultSet rs) throws SQLException {
        Randevu r = new Randevu();
        r.setId(rs.getInt("id"));
        r.setAracId(rs.getInt("arac_id"));
        r.setServisTuruId(rs.getInt("servis_turu_id"));
        r.setTarihSaat(LocalDateTime.parse(rs.getString("tarih_saat"), DB_FORMATI));
        r.setAciklama(rs.getString("aciklama"));
        r.setDurum(RandevuDurumu.valueOf(rs.getString("durum")));
        r.setPlaka(rs.getString("plaka"));
        r.setAracMarkaModel(rs.getString("arac_marka_model"));
        r.setMusteriId(rs.getInt("musteri_id"));
        r.setServisTuruAdi(rs.getString("servis_turu_adi"));
        r.setMusteriAdSoyad(rs.getString("musteri_ad_soyad"));
        r.setIsEmriVar(rs.getInt("is_emri_sayisi") > 0);
        return r;
    }

    @Override
    public int ekle(Randevu r) {
        int id = eklemeCalistir(
                "INSERT INTO randevular (arac_id, servis_turu_id, tarih_saat, aciklama, durum) VALUES (?,?,?,?,?)",
                r.getAracId(), r.getServisTuruId(), r.getTarihSaat().format(DB_FORMATI),
                r.getAciklama(), r.getDurum().name());
        r.setId(id);
        return id;
    }

    @Override
    public void guncelle(Randevu r) {
        guncellemeCalistir(
                "UPDATE randevular SET arac_id = ?, servis_turu_id = ?, tarih_saat = ?, aciklama = ?, durum = ? WHERE id = ?",
                r.getAracId(), r.getServisTuruId(), r.getTarihSaat().format(DB_FORMATI),
                r.getAciklama(), r.getDurum().name(), r.getId());
    }

    public void durumGuncelle(int randevuId, RandevuDurumu durum) {
        guncellemeCalistir("UPDATE randevular SET durum = ? WHERE id = ?", durum.name(), randevuId);
    }

    public List<Randevu> musterininRandevulari(int musteriId) {
        return sorgula(temelSorgu() + " WHERE a.musteri_id = ? ORDER BY t.tarih_saat DESC", musteriId);
    }

    /** Personel/yönetici listesi: seçilen filtrelere göre dinamik WHERE oluşturur. */
    public List<Randevu> filtrele(RandevuFiltresi f) {
        StringBuilder sql = new StringBuilder(temelSorgu()).append(" WHERE 1 = 1");
        List<Object> parametreler = new ArrayList<>();

        if (f.baslangic() != null) {
            sql.append(" AND substr(t.tarih_saat, 1, 10) >= ?");
            parametreler.add(f.baslangic().toString());
        }
        if (f.bitis() != null) {
            sql.append(" AND substr(t.tarih_saat, 1, 10) <= ?");
            parametreler.add(f.bitis().toString());
        }
        if (f.metin() != null && !f.metin().isBlank()) {
            String kalip = "%" + f.metin().trim() + "%";
            String bosluksuz = "%" + f.metin().replaceAll("\\s", "") + "%";
            sql.append(" AND ((k.ad || ' ' || k.soyad) LIKE ? OR k.telefon LIKE ? "
                    + "OR replace(a.plaka, ' ', '') LIKE ?)");
            parametreler.add(kalip);
            parametreler.add(bosluksuz);
            parametreler.add(bosluksuz);
        }
        if (f.servisTuru() != null) {
            sql.append(" AND t.servis_turu_id = ?");
            parametreler.add(f.servisTuru().getId());
        }
        if (f.durum() != null) {
            sql.append(" AND t.durum = ?");
            parametreler.add(f.durum().name());
        }
        sql.append(" ORDER BY t.tarih_saat");
        return sorgula(sql.toString(), parametreler.toArray());
    }

    /** Verilen saat dilimindeki aktif randevu sayısı (atölye kapasitesi kontrolü). */
    public int saatDilimiDolulugu(LocalDateTime tarihSaat, int haricRandevuId) {
        return sayiSorgula("SELECT COUNT(*) FROM randevular WHERE tarih_saat = ? AND id <> ? AND durum IN "
                + AKTIF_DURUMLAR, tarihSaat.format(DB_FORMATI), haricRandevuId);
    }

    /** Aracın aynı gün başka bir aktif randevusu var mı? (çakışma kontrolü) */
    public boolean aracinGunlukAktifRandevusuVarMi(int aracId, LocalDate gun, int haricRandevuId) {
        return sayiSorgula("SELECT COUNT(*) FROM randevular WHERE arac_id = ? AND substr(tarih_saat, 1, 10) = ? "
                        + "AND id <> ? AND durum IN " + AKTIF_DURUMLAR,
                aracId, gun.toString(), haricRandevuId) > 0;
    }
}
