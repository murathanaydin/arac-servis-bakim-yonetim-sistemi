package com.aracservis.util;

import com.aracservis.exception.IsKuraliException;

import java.util.regex.Pattern;

/** Form alanları için ortak doğrulama kuralları. Hata durumunda IsKuraliException fırlatır. */
public final class Dogrulama {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern TELEFON = Pattern.compile("^05\\d{9}$");
    private static final Pattern AD = Pattern.compile("^[\\p{L} .'-]{2,50}$");
    public static final int MIN_SIFRE_UZUNLUGU = 6;

    private Dogrulama() { }

    public static String zorunlu(String deger, String alanAdi) {
        if (deger == null || deger.isBlank()) {
            throw new IsKuraliException(alanAdi + " alanı boş bırakılamaz.");
        }
        return deger.trim();
    }

    public static String adSoyad(String deger, String alanAdi) {
        String temiz = zorunlu(deger, alanAdi);
        if (!AD.matcher(temiz).matches()) {
            throw new IsKuraliException(alanAdi + " yalnızca harflerden oluşmalı ve 2-50 karakter olmalıdır.");
        }
        return temiz;
    }

    public static String email(String deger) {
        String temiz = zorunlu(deger, "E-posta").toLowerCase();
        if (!EMAIL.matcher(temiz).matches()) {
            throw new IsKuraliException("Geçerli bir e-posta adresi giriniz (ör. ad@ornek.com).");
        }
        return temiz;
    }

    /** Boşluk, tire ve parantezleri temizleyip 05XXXXXXXXX biçimine getirir. */
    public static String telefon(String deger) {
        String temiz = zorunlu(deger, "Telefon").replaceAll("[\\s()-]", "");
        if (temiz.startsWith("+90")) {
            temiz = "0" + temiz.substring(3);
        }
        if (!TELEFON.matcher(temiz).matches()) {
            throw new IsKuraliException("Telefon numarası 05XX XXX XX XX biçiminde 11 haneli olmalıdır.");
        }
        return temiz;
    }

    public static void sifre(String sifre, String sifreTekrar) {
        if (sifre == null || sifre.length() < MIN_SIFRE_UZUNLUGU) {
            throw new IsKuraliException("Şifre en az " + MIN_SIFRE_UZUNLUGU + " karakter olmalıdır.");
        }
        if (!sifre.equals(sifreTekrar)) {
            throw new IsKuraliException("Şifreler birbiriyle eşleşmiyor.");
        }
    }
}
