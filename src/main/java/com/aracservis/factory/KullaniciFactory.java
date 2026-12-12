package com.aracservis.factory;

import com.aracservis.model.Kullanici;
import com.aracservis.model.Musteri;
import com.aracservis.model.Rol;
import com.aracservis.model.ServisPersoneli;
import com.aracservis.model.Yonetici;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * FACTORY DESENİ
 *
 * Problem: Veritabanından okunan her kullanıcı satırında yalnızca "rol" metni vardır
 * ("MUSTERI", "PERSONEL", "YONETICI"). Bu satırdan doğru alt sınıfın (Musteri,
 * ServisPersoneli, Yonetici) nesnesi oluşturulmalıdır.
 *
 * Desen olmasaydı: DAO'da, kayıt serviste, personel ekleme ekranında... her yerde
 * "if (rol.equals("MUSTERI")) new Musteri() else if ..." kodu tekrarlanırdı. Yeni bir rol
 * eklendiğinde bu kodların hepsinin bulunup değiştirilmesi gerekirdi.
 *
 * Çözüm: Nesne oluşturma işi bu sınıfta kapsüllenir. İstemci kodlar somut sınıfları
 * bilmez, yalnızca "bana şu role uygun bir Kullanici ver" der. Rol → oluşturucu eşleşmesi
 * bir kayıt tablosunda (EnumMap) tutulduğu için if-else/switch zinciri yoktur; yeni rol
 * eklemek tek satırlık bir kayıttır.
 */
public final class KullaniciFactory {

    private static final Map<Rol, Supplier<? extends Kullanici>> OLUSTURUCULAR;

    static {
        Map<Rol, Supplier<? extends Kullanici>> harita = new EnumMap<>(Rol.class);
        harita.put(Rol.MUSTERI, Musteri::new);
        harita.put(Rol.PERSONEL, ServisPersoneli::new);
        harita.put(Rol.YONETICI, Yonetici::new);
        OLUSTURUCULAR = Collections.unmodifiableMap(harita);
    }

    private KullaniciFactory() { }

    /** Verilen role uygun boş bir kullanıcı nesnesi üretir. */
    public static Kullanici olustur(Rol rol) {
        Supplier<? extends Kullanici> olusturucu = OLUSTURUCULAR.get(rol);
        if (olusturucu == null) {
            throw new IllegalArgumentException("Tanımsız rol: " + rol);
        }
        return olusturucu.get();
    }

    /** Veritabanındaki rol metninden (ör. "PERSONEL") kullanıcı üretir. */
    public static Kullanici olustur(String rolMetni) {
        return olustur(Rol.valueOf(rolMetni));
    }

    /** Yeni kayıt için alanları doldurulmuş kullanıcı üretir. */
    public static Kullanici olustur(Rol rol, String ad, String soyad, String email,
                                    String telefon, String sifreHash) {
        Kullanici k = olustur(rol);
        k.setAd(ad);
        k.setSoyad(soyad);
        k.setEmail(email);
        k.setTelefon(telefon);
        k.setSifreHash(sifreHash);
        k.setAktif(true);
        return k;
    }
}
