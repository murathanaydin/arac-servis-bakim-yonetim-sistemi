package com.aracservis.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Uygulama açılırken tabloları oluşturur ve ilk çalıştırmada başlangıç verilerini ekler.
 * Tablolar zaten varsa dokunmaz; böylece kayıtlar uygulama kapatılıp açıldığında korunur.
 */
public final class DatabaseInitializer {

    private DatabaseInitializer() { }

    public static void initialize() {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try {
            createTables(conn);
            sutunlariGuncelle(conn);
            seedData(conn);
        } catch (SQLException | IOException e) {
            throw new IllegalStateException("Veritabanı hazırlanamadı: " + e.getMessage(), e);
        }
    }

    private static void createTables(Connection conn) throws IOException, SQLException {
        String sql;
        try (InputStream in = DatabaseInitializer.class.getResourceAsStream("/com/aracservis/db/schema.sql")) {
            if (in == null) {
                throw new IOException("schema.sql bulunamadı");
            }
            sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        try (Statement st = conn.createStatement()) {
            // Önce yorumlar temizlenir, sonra komutlar ';' ile ayrılır
            for (String komut : removeComments(sql).split(";")) {
                String temiz = komut.trim();
                if (!temiz.isEmpty()) {
                    st.execute(temiz);
                }
            }
        }
    }

    /**
     * Önceki adımlarda oluşturulmuş veritabanlarında olmayan sütunları ekler
     * (CREATE TABLE IF NOT EXISTS var olan tabloyu değiştirmez). Böylece eski veriler korunur.
     */
    private static void sutunlariGuncelle(Connection conn) throws SQLException {
        sutunYoksaEkle(conn, "is_emirleri", "iscilik_ucreti", "REAL");
        sutunYoksaEkle(conn, "is_emirleri", "parca_tutari", "REAL");
        sutunYoksaEkle(conn, "is_emirleri", "ucret_turu", "TEXT");
        sutunYoksaEkle(conn, "is_emirleri", "teslim_tarihi", "TEXT");
    }

    private static void sutunYoksaEkle(Connection conn, String tablo, String sutun, String tur) throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("PRAGMA table_info(" + tablo + ")")) {
            while (rs.next()) {
                if (sutun.equalsIgnoreCase(rs.getString("name"))) {
                    return;
                }
            }
        }
        try (Statement st = conn.createStatement()) {
            st.execute("ALTER TABLE " + tablo + " ADD COLUMN " + sutun + " " + tur);
        }
    }

    private static String removeComments(String sql) {
        StringBuilder sb = new StringBuilder();
        for (String satir : sql.split("\n")) {
            int idx = satir.indexOf("--");
            sb.append(idx >= 0 ? satir.substring(0, idx) : satir).append('\n');
        }
        return sb.toString();
    }

    private static void seedData(Connection conn) throws SQLException {
        // Her rol için hiç kullanıcı yoksa bir demo hesap oluştur (test ve sunum için)
        if (count(conn, "SELECT COUNT(*) FROM kullanicilar WHERE rol = 'YONETICI'") == 0) {
            demoKullaniciEkle(conn, "Sistem", "Yöneticisi", "admin@aracservis.com",
                    "05000000000", "admin123", "YONETICI");
        }
        if (count(conn, "SELECT COUNT(*) FROM kullanicilar WHERE rol = 'PERSONEL'") == 0) {
            demoKullaniciEkle(conn, "Ahmet", "Usta", "personel@aracservis.com",
                    "05001112233", "personel123", "PERSONEL");
        }
        if (count(conn, "SELECT COUNT(*) FROM kullanicilar WHERE rol = 'MUSTERI'") == 0) {
            demoKullaniciEkle(conn, "Ayşe", "Yılmaz", "musteri@aracservis.com",
                    "05004445566", "musteri123", "MUSTERI");
        }

        // Hiç araç yoksa demo müşteriye örnek bir araç ekle
        if (count(conn, "SELECT COUNT(*) FROM araclar") == 0) {
            String sql = "INSERT INTO araclar (musteri_id, plaka, marka, model, model_yili, kilometre) "
                    + "SELECT id, '34 ABC 123', 'Toyota', 'Corolla', 2019, 85000 FROM kullanicilar "
                    + "WHERE email = 'musteri@aracservis.com'";
            try (Statement st = conn.createStatement()) {
                st.executeUpdate(sql);
            }
        }

        // Servis türleri boşsa örnek türleri ekle
        if (count(conn, "SELECT COUNT(*) FROM servis_turleri") == 0) {
            String sql = "INSERT INTO servis_turleri (ad, aciklama, fiyat) VALUES (?,?,?)";
            Object[][] turler = {
                    {"Periyodik Bakım", "Kilometreye bağlı genel bakım", 2500.0},
                    {"Yağ Değişimi", "Motor yağı ve yağ filtresi değişimi", 1200.0},
                    {"Fren Kontrolü", "Balata, disk ve fren hidroliği kontrolü", 800.0},
                    {"Arıza Tespiti", "Bilgisayarlı arıza tespiti", 600.0},
                    {"Lastik Değişimi", "Mevsimsel lastik değişimi ve balans", 500.0}
            };
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (Object[] t : turler) {
                    ps.setString(1, (String) t[0]);
                    ps.setString(2, (String) t[1]);
                    ps.setDouble(3, (Double) t[2]);
                    ps.addBatch();
                }
                ps.executeBatch();
            }
        }
    }

    private static void demoKullaniciEkle(Connection conn, String ad, String soyad, String email,
                                          String telefon, String sifre, String rol) throws SQLException {
        String sql = "INSERT INTO kullanicilar (ad, soyad, email, telefon, sifre_hash, rol) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ad);
            ps.setString(2, soyad);
            ps.setString(3, email);
            ps.setString(4, telefon);
            ps.setString(5, PasswordUtil.hash(sifre));
            ps.setString(6, rol);
            ps.executeUpdate();
        }
    }

    private static int count(Connection conn, String sql) throws SQLException {
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
