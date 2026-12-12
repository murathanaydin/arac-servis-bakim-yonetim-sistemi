package com.aracservis.dao;

import com.aracservis.model.IsEmri;
import com.aracservis.state.IsEmriDurumu;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** is_emirleri tablosu için veri erişim sınıfı. */
public class IsEmriDao extends BaseDao<IsEmri> {

    @Override
    protected String getTabloAdi() {
        return "is_emirleri";
    }

    @Override
    protected String temelSorgu() {
        return "SELECT t.*, r.tarih_saat AS randevu_tarih_saat, r.arac_id, a.plaka, "
                + "a.marka || ' ' || a.model AS arac_marka_model, a.kilometre AS arac_km, a.musteri_id, "
                + "m.ad || ' ' || m.soyad AS musteri_ad_soyad, p.ad || ' ' || p.soyad AS personel_ad_soyad, "
                + "s.ad AS servis_turu_adi "
                + "FROM is_emirleri t "
                + "JOIN randevular r ON r.id = t.randevu_id "
                + "JOIN araclar a ON a.id = r.arac_id "
                + "JOIN kullanicilar m ON m.id = a.musteri_id "
                + "LEFT JOIN kullanicilar p ON p.id = t.personel_id "
                + "JOIN servis_turleri s ON s.id = r.servis_turu_id";
    }

    @Override
    protected IsEmri mapRow(ResultSet rs) throws SQLException {
        IsEmri ie = new IsEmri();
        ie.setId(rs.getInt("id"));
        ie.setRandevuId(rs.getInt("randevu_id"));
        int personelId = rs.getInt("personel_id");
        ie.setPersonelId(rs.wasNull() ? null : personelId);
        ie.setYapilacakIslemler(IsEmri.islemleriAyir(rs.getString("yapilacak_islemler")));
        ie.setAciklama(rs.getString("aciklama"));
        ie.setTahminiMaliyet(rs.getDouble("tahmini_maliyet"));
        ie.setIscilikUcreti(ondalikOku(rs, "iscilik_ucreti"));
        ie.setParcaTutari(ondalikOku(rs, "parca_tutari"));
        ie.setNihaiUcret(ondalikOku(rs, "nihai_ucret"));
        ie.setUcretTuru(rs.getString("ucret_turu"));
        // STATE: veritabanındaki koddan ilgili durum nesnesi oluşturulur (gözlemci tetiklenmez)
        ie.setDurum(IsEmriDurumu.koddan(rs.getString("durum")));
        ie.setOlusturma(tarihOku(rs.getString("olusturma")));
        ie.setTamamlanma(tarihOku(rs.getString("tamamlanma")));
        ie.setTeslimTarihi(tarihOku(rs.getString("teslim_tarihi")));

        ie.setRandevuTarihSaat(tarihOku(rs.getString("randevu_tarih_saat")));
        ie.setAracId(rs.getInt("arac_id"));
        ie.setPlaka(rs.getString("plaka"));
        ie.setAracMarkaModel(rs.getString("arac_marka_model"));
        ie.setAracKilometre(rs.getInt("arac_km"));
        ie.setMusteriId(rs.getInt("musteri_id"));
        ie.setMusteriAdSoyad(rs.getString("musteri_ad_soyad"));
        ie.setPersonelAdSoyad(rs.getString("personel_ad_soyad"));
        ie.setServisTuruAdi(rs.getString("servis_turu_adi"));
        return ie;
    }

    @Override
    public int ekle(IsEmri ie) {
        int id = eklemeCalistir("INSERT INTO is_emirleri (randevu_id, personel_id, yapilacak_islemler, aciklama, "
                        + "tahmini_maliyet, durum, olusturma) VALUES (?,?,?,?,?,?,?)",
                ie.getRandevuId(), ie.getPersonelId(), ie.getIslemlerMetni(), ie.getAciklama(),
                ie.getTahminiMaliyet(), ie.getDurum().getKod(), tarihYaz(ie.getOlusturma()));
        ie.setId(id);
        return id;
    }

    @Override
    public void guncelle(IsEmri ie) {
        guncellemeCalistir("UPDATE is_emirleri SET personel_id = ?, yapilacak_islemler = ?, aciklama = ?, "
                        + "tahmini_maliyet = ?, iscilik_ucreti = ?, parca_tutari = ?, nihai_ucret = ?, ucret_turu = ?, "
                        + "durum = ?, tamamlanma = ?, teslim_tarihi = ? WHERE id = ?",
                ie.getPersonelId(), ie.getIslemlerMetni(), ie.getAciklama(), ie.getTahminiMaliyet(),
                ie.getIscilikUcreti(), ie.getParcaTutari(), ie.getNihaiUcret(), ie.getUcretTuru(),
                ie.getDurum().getKod(), tarihYaz(ie.getTamamlanma()), tarihYaz(ie.getTeslimTarihi()), ie.getId());
    }

    /**
     * Personel/yönetici listesi.
     * @param durum      null ise tüm durumlar
     * @param metin      müşteri adı veya plaka (boş olabilir)
     * @param personelId null değilse yalnızca o personele atananlar
     */
    public List<IsEmri> filtrele(IsEmriDurumu durum, String metin, Integer personelId) {
        StringBuilder sql = new StringBuilder(temelSorgu()).append(" WHERE 1 = 1");
        List<Object> p = new ArrayList<>();
        if (durum != null) {
            sql.append(" AND t.durum = ?");
            p.add(durum.getKod());
        }
        if (metin != null && !metin.isBlank()) {
            sql.append(" AND ((m.ad || ' ' || m.soyad) LIKE ? OR replace(a.plaka, ' ', '') LIKE ?)");
            p.add("%" + metin.trim() + "%");
            p.add("%" + metin.replaceAll("\\s", "") + "%");
        }
        if (personelId != null) {
            sql.append(" AND t.personel_id = ?");
            p.add(personelId);
        }
        sql.append(" ORDER BY CASE t.durum WHEN 'TESLIM_EDILDI' THEN 2 WHEN 'IPTAL_EDILDI' THEN 2 ELSE 1 END, "
                + "r.tarih_saat");
        return sorgula(sql.toString(), p.toArray());
    }

    public List<IsEmri> musterininIsEmirleri(int musteriId) {
        return sorgula(temelSorgu() + " WHERE a.musteri_id = ? ORDER BY t.id DESC", musteriId);
    }

    public Optional<IsEmri> randevununIsEmri(int randevuId) {
        return tekSorgula(temelSorgu() + " WHERE t.randevu_id = ?", randevuId);
    }

    /** Durumlara göre iş emri sayıları (yönetici özeti için). */
    public int durumdakiSayi(String durumKodu) {
        return sayiSorgula("SELECT COUNT(*) FROM is_emirleri WHERE durum = ?", durumKodu);
    }
}
