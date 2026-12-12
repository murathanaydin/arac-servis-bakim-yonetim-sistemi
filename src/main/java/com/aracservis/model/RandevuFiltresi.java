package com.aracservis.model;

import java.time.LocalDate;

/**
 * Personel/yönetici randevu listesindeki filtre seçimleri.
 * null olan alanlar filtreye dahil edilmez.
 *
 * @param baslangic  bu tarihten itibaren (dahil)
 * @param bitis      bu tarihe kadar (dahil)
 * @param metin      müşteri adı-soyadı, telefon veya plaka
 * @param servisTuru seçili servis türü
 * @param durum      seçili randevu durumu
 */
public record RandevuFiltresi(LocalDate baslangic, LocalDate bitis, String metin,
                              ServisTuru servisTuru, RandevuDurumu durum) {

    public static RandevuFiltresi bos() {
        return new RandevuFiltresi(null, null, null, null, null);
    }
}
