package com.aracservis.state;

import com.aracservis.exception.GecersizDurumGecisiException;
import com.aracservis.model.IsEmri;
import com.aracservis.strategy.UcretHesabi;

import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/**
 * STATE DESENİ – soyut durum sınıfı
 *
 * Problem: İş emrinin ne yapabileceği bulunduğu duruma bağlıdır. "Bekliyor" iş emri işleme
 * alınabilir ama teslim edilemez; "Tamamlandı" iş emri teslim edilebilir ama iptal edilemez...
 *
 * Desen olmasaydı: IsEmri sınıfının her metodunda
 *   if (durum == BEKLIYOR) ... else if (durum == ISLEME_ALINDI) ... else if ...
 * zincirleri olurdu. Yeni bir durum eklemek (ör. "Parça Bekleniyor") tüm bu zincirleri
 * bulup değiştirmeyi gerektirir, kurallar dağınık olur ve hatalı geçişler kolayca gözden kaçardı.
 *
 * Çözüm: Her durum ayrı bir sınıftır ve yalnızca KENDİSİNDEN mümkün olan geçişleri
 * override eder. Bu soyut sınıftaki varsayılan davranış "bu durumda yapılamaz" hatasıdır.
 * IsEmri (bağlam / context) işlemi o anki durum nesnesine devreder: durum.islemeAl(this).
 *
 * Geçişler:
 *   Bekliyor ──işleme al──► İşleme Alındı ──başlat──► Devam Ediyor ──tamamla──► Tamamlandı ──teslim──► Teslim Edildi
 *      │                        │
 *      └──────iptal─────────────┴──────────► İptal Edildi
 */
public abstract class IsEmriDurumu {

    // ---------- Her durumun kendini tanıttığı soyut metotlar ----------

    /** Veritabanında saklanan kod (ör. "ISLEME_ALINDI"). */
    public abstract String getKod();

    /** Ekranda görünen ad (ör. "İşleme Alındı"). */
    public abstract String getAd();

    /** Tablolarda kullanılan kısa ad; varsayılan olarak tam ad. */
    public String getKisaAd() {
        return getAd();
    }

    /** Durum akışındaki sırası (ilerleme göstergesi için); iptal için 0. */
    public abstract int getSira();

    // ---------- Varsayılan davranış: geçiş yapılamaz ----------

    public void islemeAl(IsEmri isEmri) {
        throw gecersiz("işleme alınamaz");
    }

    public void bakimaBasla(IsEmri isEmri) {
        throw gecersiz("için bakım/onarım başlatılamaz");
    }

    public void tamamla(IsEmri isEmri, UcretHesabi ucret, String ucretTuru) {
        throw gecersiz("tamamlanamaz (önce bakım/onarım başlatılmalıdır)");
    }

    public void teslimEt(IsEmri isEmri) {
        throw gecersiz("teslim edilemez (önce tamamlanmalıdır)");
    }

    public void iptalEt(IsEmri isEmri) {
        throw gecersiz("iptal edilemez");
    }

    /** Bu durumda yapılabilecek işlemler: arayüz butonları buna göre etkinleşir. */
    public Set<IsEmriIslemi> izinliIslemler() {
        return EnumSet.noneOf(IsEmriIslemi.class);
    }

    /** İşlem listesi, personel ve tahmini maliyet bu durumda değiştirilebilir mi? */
    public boolean duzenlenebilir() {
        return false;
    }

    protected GecersizDurumGecisiException gecersiz(String islem) {
        return new GecersizDurumGecisiException("\"" + getAd() + "\" durumundaki iş emri " + islem + ".");
    }

    // ---------- Veritabanı kodundan durum nesnesi ----------

    private static final Map<String, Supplier<IsEmriDurumu>> DURUMLAR = new LinkedHashMap<>();

    static {
        DURUMLAR.put(BekliyorDurumu.KOD, BekliyorDurumu::new);
        DURUMLAR.put(IslemeAlindiDurumu.KOD, IslemeAlindiDurumu::new);
        DURUMLAR.put(DevamEdiyorDurumu.KOD, DevamEdiyorDurumu::new);
        DURUMLAR.put(TamamlandiDurumu.KOD, TamamlandiDurumu::new);
        DURUMLAR.put(TeslimEdildiDurumu.KOD, TeslimEdildiDurumu::new);
        DURUMLAR.put(IptalEdildiDurumu.KOD, IptalEdildiDurumu::new);
    }

    public static IsEmriDurumu koddan(String kod) {
        Supplier<IsEmriDurumu> olusturucu = DURUMLAR.get(kod);
        if (olusturucu == null) {
            throw new IllegalArgumentException("Bilinmeyen iş emri durumu: " + kod);
        }
        return olusturucu.get();
    }

    /** Filtre listeleri için tüm durumlar (akış sırasıyla). */
    public static List<IsEmriDurumu> tumDurumlar() {
        return DURUMLAR.values().stream().map(Supplier::get).toList();
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof IsEmriDurumu d && d.getKod().equals(getKod());
    }

    @Override
    public int hashCode() {
        return getKod().hashCode();
    }

    @Override
    public String toString() {
        return getAd();
    }
}
