package com.aracservis.observer;

import com.aracservis.model.IsEmri;
import com.aracservis.state.IsEmriDurumu;

/**
 * OBSERVER DESENİ – gözlemci arayüzü
 *
 * Problem: Bir iş emrinin durumu değiştiğinde sistemde birden fazla şeyin olması gerekir:
 *  - müşteriye bildirim gitmeli,
 *  - iş "Tamamlandı" olunca aracın servis geçmişine kayıt eklenmeli,
 *  - ilgili randevunun durumu güncellenmeli (Tamamlandı / İptal Edildi).
 *
 * Desen olmasaydı: IsEmri veya IsEmriService bu sınıfların hepsini doğrudan çağırırdı
 * (sıkı bağlılık). Yeni bir tepki eklemek (ör. SMS, e-posta, rapor) her seferinde bu kodu
 * değiştirmeyi gerektirirdi.
 *
 * Çözüm: IsEmri (konu / subject) yalnızca "durumum değişti" diye kayıtlı gözlemcilerini
 * bilgilendirir; hangi gözlemcilerin ne yaptığını bilmez. Yeni bir tepki için bu arayüzü
 * uygulayan yeni bir sınıf yazıp iş emrine eklemek yeterlidir.
 *
 * Uygulayan sınıflar: MusteriBildirimGozlemcisi, ServisGecmisiGozlemcisi, RandevuDurumGozlemcisi
 */
public interface IsEmriGozlemcisi {

    /**
     * @param isEmri    durumu değişen iş emri
     * @param eskiDurum önceki durum (iş emri yeni oluşturulduysa null)
     * @param yeniDurum yeni durum
     */
    void durumDegisti(IsEmri isEmri, IsEmriDurumu eskiDurum, IsEmriDurumu yeniDurum);
}
