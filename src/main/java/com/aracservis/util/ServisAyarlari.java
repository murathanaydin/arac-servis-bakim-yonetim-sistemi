package com.aracservis.util;

import java.time.DayOfWeek;

/** Servisin çalışma düzeni ve randevu kuralları ile ilgili sabitler. */
public final class ServisAyarlari {

    private ServisAyarlari() { }

    /** İlk randevu saati (dahil). */
    public static final int ACILIS_SAATI = 9;
    /** Kapanış saati (hariç): son randevu 16:00. */
    public static final int KAPANIS_SAATI = 17;
    /** Aynı saat diliminde kabul edilebilecek en fazla araç (servis bölmesi sayısı). */
    public static final int SAAT_BASI_KAPASITE = 3;
    /** Kaç gün sonrasına kadar randevu alınabilir. */
    public static final int EN_FAZLA_GUN_ILERI = 60;
    /** Servisin kapalı olduğu gün. */
    public static final DayOfWeek KAPALI_GUN = DayOfWeek.SUNDAY;
    /** Müşteri randevusunu en geç kaç saat öncesine kadar iptal edebilir. */
    public static final int IPTAL_ICIN_EN_AZ_SAAT = 2;
    /** Kabul edilen en eski model yılı. */
    public static final int EN_ESKI_MODEL_YILI = 1950;
    public static final int EN_FAZLA_KILOMETRE = 2_000_000;
}
