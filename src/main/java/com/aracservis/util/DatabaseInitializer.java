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

    private static String removeComments(String sql) {
        StringBuilder sb = new StringBuilder();
        for (String satir : sql.split("\n")) {
            int idx = satir.indexOf("--");
            sb.append(idx >= 0 ? satir.substring(0, idx) : satir).append('\n');
        }
        return sb.toString();
    }

    private static void seedData(Connection conn) throws SQLException {
        // Hiç yönetici yoksa varsayılan yönetici hesabı oluştur
        if (count(conn, "SELECT COUNT(*) FROM kullanicilar WHERE rol = 'YONETICI'") == 0) {
            String sql = "INSERT INTO kullanicilar (ad, soyad, email, telefon, sifre_hash, rol) VALUES (?,?,?,?,?,?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, "Sistem");
                ps.setString(2, "Yöneticisi");
                ps.setString(3, "admin@aracservis.com");
                ps.setString(4, "05000000000");
                ps.setString(5, PasswordUtil.hash("admin123"));
                ps.setString(6, "YONETICI");
                ps.executeUpdate();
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

    private static int count(Connection conn, String sql) throws SQLException {
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
