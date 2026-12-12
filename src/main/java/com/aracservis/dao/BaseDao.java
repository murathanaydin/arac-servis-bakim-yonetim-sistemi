package com.aracservis.dao;

import com.aracservis.exception.VeriErisimException;
import com.aracservis.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * ABSTRACT CLASS 2: BaseDao&lt;T&gt;
 *
 * Tüm DAO sınıflarında ORTAK olan veri erişim davranışını tek yerde toplar:
 * bağlantı alma, PreparedStatement parametrelerini ayarlama, sorgu sonucunu listeye
 * çevirme, id ile bulma, listeleme, silme ve SQL hatalarını yönetme.
 *
 * Tabloya göre DEĞİŞEN kısımlar soyut bırakılmıştır:
 *  - getTabloAdi() : hangi tablo
 *  - mapRow()      : ResultSet satırının hangi nesneye nasıl dönüştüğü
 *  - ekle() / guncelle() : tabloya özel INSERT / UPDATE
 *
 * Bu sınıf olmasaydı her DAO'da aynı try-with-resources, parametre ayarlama ve hata
 * yakalama kodları kopyalanırdı.
 *
 * Alt sınıflar: KullaniciDao (sonraki adımlarda AracDao, RandevuDao, IsEmriDao ...)
 */
public abstract class BaseDao<T> {

    // ---------- Alt sınıfların doldurması gereken soyut metotlar ----------

    protected abstract String getTabloAdi();

    protected abstract T mapRow(ResultSet rs) throws SQLException;

    /** Kaydı ekler ve oluşan id'yi döndürür. */
    public abstract int ekle(T nesne);

    public abstract void guncelle(T nesne);

    /**
     * Kayıt okurken kullanılan temel SELECT. Tablonun takma adı her zaman "t"dir.
     * Başka tablolardan gösterim bilgisi gereken DAO'lar (ör. RandevuDao) bunu JOIN'li
     * bir sorguyla değiştirir; bulById ve tumunuGetir otomatik olarak onu kullanır.
     */
    protected String temelSorgu() {
        return "SELECT t.* FROM " + getTabloAdi() + " t";
    }

    // ---------- Tüm DAO'lar için ortak CRUD işlemleri ----------

    public Optional<T> bulById(int id) {
        return tekSorgula(temelSorgu() + " WHERE t.id = ?", id);
    }

    public List<T> tumunuGetir() {
        return sorgula(temelSorgu() + " ORDER BY t.id");
    }

    public void sil(int id) {
        guncellemeCalistir("DELETE FROM " + getTabloAdi() + " WHERE id = ?", id);
    }

    // ---------- Alt sınıfların kullandığı yardımcı metotlar ----------

    protected Connection baglanti() {
        return DatabaseConnection.getInstance().getConnection();
    }

    protected List<T> sorgula(String sql, Object... parametreler) {
        List<T> liste = new ArrayList<>();
        try (PreparedStatement ps = baglanti().prepareStatement(sql)) {
            parametreleriAyarla(ps, parametreler);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new VeriErisimException("Kayıtlar okunamadı (" + getTabloAdi() + "): " + e.getMessage(), e);
        }
        return liste;
    }

    protected Optional<T> tekSorgula(String sql, Object... parametreler) {
        List<T> sonuc = sorgula(sql, parametreler);
        return sonuc.isEmpty() ? Optional.empty() : Optional.of(sonuc.get(0));
    }

    /** UPDATE / DELETE çalıştırır, etkilenen satır sayısını döndürür. */
    protected int guncellemeCalistir(String sql, Object... parametreler) {
        try (PreparedStatement ps = baglanti().prepareStatement(sql)) {
            parametreleriAyarla(ps, parametreler);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new VeriErisimException("Kayıt güncellenemedi (" + getTabloAdi() + "): " + e.getMessage(), e);
        }
    }

    /** INSERT çalıştırır, oluşan id'yi döndürür. */
    protected int eklemeCalistir(String sql, Object... parametreler) {
        try (PreparedStatement ps = baglanti().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            parametreleriAyarla(ps, parametreler);
            ps.executeUpdate();
            try (ResultSet anahtarlar = ps.getGeneratedKeys()) {
                if (anahtarlar.next()) {
                    return anahtarlar.getInt(1);
                }
            }
            throw new SQLException("Oluşan kayıt numarası alınamadı");
        } catch (SQLException e) {
            throw new VeriErisimException("Kayıt eklenemedi (" + getTabloAdi() + "): " + e.getMessage(), e);
        }
    }

    /** COUNT(*) gibi tek sayı döndüren sorgular için. */
    protected int sayiSorgula(String sql, Object... parametreler) {
        try (PreparedStatement ps = baglanti().prepareStatement(sql)) {
            parametreleriAyarla(ps, parametreler);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new VeriErisimException("Sorgu çalıştırılamadı (" + getTabloAdi() + "): " + e.getMessage(), e);
        }
    }

    private static final java.time.format.DateTimeFormatter DB_TARIH =
            java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /** LocalDateTime → "yyyy-MM-dd HH:mm" (null → null) */
    protected static String tarihYaz(java.time.LocalDateTime t) {
        return t == null ? null : t.format(DB_TARIH);
    }

    /** "yyyy-MM-dd HH:mm[:ss]" → LocalDateTime (null/boş → null) */
    protected static java.time.LocalDateTime tarihOku(String metin) {
        if (metin == null || metin.length() < 16) {
            return null;
        }
        return java.time.LocalDateTime.parse(metin.substring(0, 16), DB_TARIH);
    }

    /** NULL olabilen REAL sütunu okur. */
    protected static Double ondalikOku(ResultSet rs, String sutun) throws SQLException {
        double d = rs.getDouble(sutun);
        return rs.wasNull() ? null : d;
    }

    private void parametreleriAyarla(PreparedStatement ps, Object... parametreler) throws SQLException {
        for (int i = 0; i < parametreler.length; i++) {
            Object p = parametreler[i];
            if (p instanceof Boolean b) {
                ps.setInt(i + 1, b ? 1 : 0); // SQLite'ta boolean değerler 0/1 olarak tutulur
            } else {
                ps.setObject(i + 1, p);
            }
        }
    }
}
