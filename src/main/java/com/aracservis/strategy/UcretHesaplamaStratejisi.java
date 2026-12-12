package com.aracservis.strategy;

/**
 * STRATEGY DESENİ – ücret hesaplama stratejisi arayüzü
 *
 * Problem: Tamamlanan işin ücreti duruma göre farklı hesaplanır: normal müşteri tam ücret öder,
 * garanti kapsamındaki araçta parça ücretsizdir, sadık müşteriye indirim yapılır. İleride
 * kampanya gibi yeni hesaplama biçimleri eklenebilir.
 *
 * Desen olmasaydı: IsEmriService içinde
 *   if (tur.equals("GARANTI")) ... else if (tur.equals("SADIK")) ... else ...
 * zinciri olurdu; her yeni kampanyada bu metot değiştirilmek zorunda kalırdı (açık/kapalı ilkesine aykırı).
 *
 * Çözüm: Her hesaplama biçimi bu arayüzü uygulayan ayrı bir sınıftır. Personel iş emrini tamamlarken
 * stratejiyi seçer; iş emri yalnızca "hesapla" der, hangi formülün kullanıldığını bilmez.
 * Yeni bir kampanya için yalnızca yeni bir sınıf eklenir.
 */
public interface UcretHesaplamaStratejisi {

    /** Veritabanında saklanan kod. */
    String getKod();

    /** Ekranda görünen ad. */
    String getAd();

    UcretHesabi hesapla(double iscilik, double parca);
}
