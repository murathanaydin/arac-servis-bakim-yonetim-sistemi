package com.aracservis.util;

import com.aracservis.exception.VeriErisimException;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Birden fazla tabloyu değiştiren işlemleri tek bir veritabanı işlemi (transaction) olarak çalıştırır.
 * Örn. iş emri tamamlanırken: iş emri güncellenir + servis geçmişi eklenir + randevu güncellenir
 * + bildirim gönderilir. Herhangi biri hata verirse hiçbiri kaydedilmez (tutarlılık).
 */
public final class VeritabaniIslemi {

    private VeritabaniIslemi() { }

    public static void calistir(Runnable islem) {
        Connection c = DatabaseConnection.getInstance().getConnection();
        try {
            c.setAutoCommit(false);
            try {
                islem.run();
                c.commit();
            } catch (RuntimeException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new VeriErisimException("Veritabanı işlemi tamamlanamadı: " + e.getMessage(), e);
        }
    }
}
