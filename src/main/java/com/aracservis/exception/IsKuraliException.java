package com.aracservis.exception;

/**
 * Doğrulama ve iş kuralı ihlallerinde fırlatılır (ör. geçersiz e-posta, kayıtlı plaka).
 * Mesajı doğrudan kullanıcıya gösterilecek şekilde yazılır.
 */
public class IsKuraliException extends RuntimeException {
    public IsKuraliException(String mesaj) {
        super(mesaj);
    }
}
