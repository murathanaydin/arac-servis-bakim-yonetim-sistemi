package com.aracservis.dao;

import com.aracservis.model.OzetSatiri;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Yönetici özet ekranı için toplama (GROUP BY / COUNT / SUM) sorguları.
 * Tüm sorgular sonuçlarını "etiket, sayi, tutar" sütunlarıyla döndürür; böylece
 * BaseDao'nun ortak sorgu altyapısı (sorgula, sayiSorgula) burada da kullanılır.
 */
public class RaporDao extends BaseDao<OzetSatiri> {

    private static final String ACIK_IS_EMRI = "('BEKLIYOR', 'ISLEME_ALINDI', 'DEVAM_EDIYOR')";
    private static final String BITMIS_IS_EMRI = "('TAMAMLANDI', 'TESLIM_EDILDI')";

    @Override
    protected String getTabloAdi() {
        return "rapor";
    }

    @Override
    protected OzetSatiri mapRow(ResultSet rs) throws SQLException {
        return new OzetSatiri(rs.getString("etiket"), rs.getInt("sayi"), rs.getDouble("tutar"));
    }

    @Override
    public int ekle(OzetSatiri nesne) {
        throw new UnsupportedOperationException("Rapor verisi salt okunurdur.");
    }

    @Override
    public void guncelle(OzetSatiri nesne) {
        throw new UnsupportedOperationException("Rapor verisi salt okunurdur.");
    }

    // ---------- Tek sayılar (özet kutucukları) ----------

    public int gunlukAktifRandevu(LocalDate gun) {
        return sayiSorgula("SELECT COUNT(*) FROM randevular WHERE substr(tarih_saat, 1, 10) = ? "
                + "AND durum IN ('BEKLIYOR', 'ONAYLANDI')", gun.toString());
    }

    public int onayBekleyenRandevu() {
        return sayiSorgula("SELECT COUNT(*) FROM randevular WHERE durum = 'BEKLIYOR'");
    }

    public int acikIsEmri() {
        return sayiSorgula("SELECT COUNT(*) FROM is_emirleri WHERE durum IN " + ACIK_IS_EMRI);
    }

    /** Verilen ayda tamamlanan iş emri sayısı ve cirosu (ay: "yyyy-MM"). */
    public OzetSatiri aylikTamamlanan(String ay) {
        return sorgula("SELECT ? AS etiket, COUNT(*) AS sayi, COALESCE(SUM(nihai_ucret), 0) AS tutar "
                + "FROM is_emirleri WHERE durum IN " + BITMIS_IS_EMRI + " AND substr(tamamlanma, 1, 7) = ?", ay, ay)
                .get(0);
    }

    // ---------- Dağılımlar (grafikler ve tablo) ----------

    /** İş emri sayısı, durum koduna göre. */
    public List<OzetSatiri> isEmriDurumDagilimi() {
        return sorgula("SELECT durum AS etiket, COUNT(*) AS sayi, COALESCE(SUM(nihai_ucret), 0) AS tutar "
                + "FROM is_emirleri GROUP BY durum");
    }

    /** Aktif randevu sayısı, güne göre (yalnızca randevusu olan günler döner). */
    public List<OzetSatiri> gunlukRandevuYogunlugu(LocalDate baslangic, LocalDate bitis) {
        return sorgula("SELECT substr(tarih_saat, 1, 10) AS etiket, COUNT(*) AS sayi, 0 AS tutar FROM randevular "
                + "WHERE substr(tarih_saat, 1, 10) BETWEEN ? AND ? AND durum IN ('BEKLIYOR', 'ONAYLANDI', 'TAMAMLANDI') "
                + "GROUP BY substr(tarih_saat, 1, 10)", baslangic.toString(), bitis.toString());
    }

    /** İptal edilmemiş randevu sayısı, servis türüne göre (çoktan aza). */
    public List<OzetSatiri> servisTuruYogunlugu() {
        return sorgula("SELECT s.ad AS etiket, COUNT(r.id) AS sayi, 0 AS tutar FROM servis_turleri s "
                + "LEFT JOIN randevular r ON r.servis_turu_id = s.id AND r.durum <> 'IPTAL_EDILDI' "
                + "GROUP BY s.id HAVING COUNT(r.id) > 0 ORDER BY sayi DESC, s.ad");
    }

    /** Personel başına tamamlanan iş emri sayısı ve cirosu. */
    public List<OzetSatiri> personelPerformansi() {
        return sorgula("SELECT p.ad || ' ' || p.soyad AS etiket, COUNT(ie.id) AS sayi, "
                + "COALESCE(SUM(ie.nihai_ucret), 0) AS tutar FROM kullanicilar p "
                + "LEFT JOIN is_emirleri ie ON ie.personel_id = p.id AND ie.durum IN " + BITMIS_IS_EMRI + " "
                + "WHERE p.rol = 'PERSONEL' GROUP BY p.id ORDER BY sayi DESC, etiket");
    }
}
