package com.aracservis.util;

import com.aracservis.exception.IsKuraliException;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Form alanları için ortak doğrulama kuralları. Hata durumunda IsKuraliException fırlatır. */
public final class Dogrulama {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    /** 05XX XXX XX XX biçiminde 11 haneli cep telefonu */
    private static final Pattern TELEFON = Pattern.compile("^05\\d{9}$");
    private static final Pattern AD = Pattern.compile("^[\\p{L} .'-]{2,50}$");
    private static final Pattern PLAKA = Pattern.compile("^(\\d{2})([A-Z]{1,3})(\\d{2,5})$");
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
        String temiz = zorunlu(deger, "E-posta").toLowerCase(Locale.ROOT); // Türkçe "I" → "ı" sorununu önler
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

    /**
     * Türk plaka kurallarına göre doğrular ve "34 ABC 123" biçimine getirir.
     * İl kodu 01-81; 1 harf → 4-5 rakam, 2 harf → 3-4 rakam, 3 harf → 2-3 rakam.
     */
    public static String plaka(String deger) {
        String sikistirilmis = zorunlu(deger, "Plaka").replaceAll("[\\s-]", "").toUpperCase(Locale.ROOT);
        Matcher m = PLAKA.matcher(sikistirilmis);
        if (!m.matches()) {
            throw new IsKuraliException("Plaka geçerli biçimde değil (ör. 34 ABC 123, 06 A 1234).");
        }
        int ilKodu = Integer.parseInt(m.group(1));
        String harfler = m.group(2);
        String rakamlar = m.group(3);
        if (ilKodu < 1 || ilKodu > 81) {
            throw new IsKuraliException("Plakadaki il kodu 01 ile 81 arasında olmalıdır.");
        }
        int r = rakamlar.length();
        boolean gecerli = switch (harfler.length()) {
            case 1 -> r == 4 || r == 5;
            case 2 -> r == 3 || r == 4;
            default -> r == 2 || r == 3;
        };
        if (!gecerli) {
            throw new IsKuraliException("Plakadaki harf ve rakam sayısı uyumsuz (ör. 34 A 1234, 34 AB 123, 34 ABC 12).");
        }
        return m.group(1) + " " + harfler + " " + rakamlar;
    }

    /** Metni tam sayıya çevirir ve aralık kontrolü yapar. */
    public static int tamSayi(String deger, String alanAdi, int min, int max) {
        String temiz = zorunlu(deger, alanAdi).replace(".", "").replace(" ", "");
        try {
            int sayi = Integer.parseInt(temiz);
            if (sayi < min || sayi > max) {
                throw new IsKuraliException(alanAdi + " " + min + " ile " + max + " arasında olmalıdır.");
            }
            return sayi;
        } catch (NumberFormatException e) {
            throw new IsKuraliException(alanAdi + " alanına yalnızca rakam giriniz.");
        }
    }

    /** Uzunluk sınırı olan serbest metin (marka, model, açıklama...). */
    public static String metin(String deger, String alanAdi, int minUzunluk, int maxUzunluk) {
        String temiz = zorunlu(deger, alanAdi);
        if (temiz.length() < minUzunluk || temiz.length() > maxUzunluk) {
            throw new IsKuraliException(alanAdi + " " + minUzunluk + "-" + maxUzunluk + " karakter olmalıdır.");
        }
        return temiz;
    }

    /** Boş bırakılabilen metin; boşsa null döner. */
    public static String metinOpsiyonel(String deger, String alanAdi, int maxUzunluk) {
        if (deger == null || deger.isBlank()) {
            return null;
        }
        String temiz = deger.trim();
        if (temiz.length() > maxUzunluk) {
            throw new IsKuraliException(alanAdi + " en fazla " + maxUzunluk + " karakter olabilir.");
        }
        return temiz;
    }

    /**
     * Boş bırakılabilen tutar alanı (ör. fiyat). "1250", "1.250,50" ve "1250.5" biçimlerini kabul eder.
     * Boşsa null döner.
     */
    public static Double tutarOpsiyonel(String deger, String alanAdi) {
        if (deger == null || deger.isBlank()) {
            return null;
        }
        String temiz = deger.trim().replace("₺", "").replace("TL", "").replace(" ", "");
        if (temiz.contains(",")) {
            temiz = temiz.replace(".", "").replace(",", ".");   // Türkçe biçim: 1.250,50
        } else if (temiz.chars().filter(c -> c == '.').count() > 1
                || temiz.matches("\\d{1,3}\\.\\d{3}")) {
            temiz = temiz.replace(".", "");                       // 1.250 veya 1.250.000
        }
        try {
            double tutar = Double.parseDouble(temiz);
            if (tutar < 0 || tutar > 10_000_000) {
                throw new IsKuraliException(alanAdi + " 0 ile 10.000.000 arasında olmalıdır.");
            }
            return Math.round(tutar * 100) / 100.0;
        } catch (NumberFormatException e) {
            throw new IsKuraliException(alanAdi + " geçerli bir tutar olmalıdır (ör. 1250 veya 1.250,50).");
        }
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
