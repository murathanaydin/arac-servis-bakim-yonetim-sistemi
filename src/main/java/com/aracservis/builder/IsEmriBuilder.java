package com.aracservis.builder;

import com.aracservis.exception.IsKuraliException;
import com.aracservis.model.IsEmri;
import com.aracservis.model.Kullanici;
import com.aracservis.model.Randevu;
import com.aracservis.model.Rol;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * BUILDER DESENİ
 *
 * Problem: Bir iş emri çok sayıda parçadan oluşur: bağlı randevu (ve oradan araç, müşteri,
 * servis türü), atanan personel, bir veya daha çok yapılacak işlem, açıklama, tahmini maliyet...
 * Bazıları zorunlu, bazıları isteğe bağlıdır ve birlikte geçerli olmaları gerekir.
 *
 * Desen olmasaydı: 8-10 parametreli bir kurucu (new IsEmri(randevu, personel, islemler, null, 0, ...))
 * ya da çok sayıda set çağrısı gerekirdi. Hangi parametrenin ne olduğu okunamaz, zorunlu bir alan
 * unutulursa yarım/geçersiz bir iş emri oluşabilirdi.
 *
 * Çözüm: Nesne adım adım ve okunabilir şekilde kurulur; tüm kontroller build() içinde tek yerde
 * yapılır ve yalnızca geçerli bir iş emri döner:
 *
 *   IsEmri ie = new IsEmriBuilder(randevu)
 *           .personel(ahmetUsta)
 *           .islem("Motor yağı değişimi")
 *           .islem("Yağ filtresi değişimi")
 *           .aciklama("Müşteri ses şikâyeti de kontrol edilecek")
 *           .tahminiMaliyet(1500)
 *           .build();
 */
public class IsEmriBuilder {

    private static final int EN_FAZLA_ISLEM = 20;

    private final Randevu randevu;
    private Kullanici personel;
    private final List<String> islemler = new ArrayList<>();
    private String aciklama;
    private Double tahminiMaliyet;

    public IsEmriBuilder(Randevu randevu) {
        this.randevu = randevu;
    }

    public IsEmriBuilder personel(Kullanici personel) {
        this.personel = personel;
        return this;
    }

    /** Tek bir yapılacak işlem ekler. */
    public IsEmriBuilder islem(String islem) {
        if (islem != null && !islem.isBlank()) {
            islemler.add(islem.trim());
        }
        return this;
    }

    /** Her satırı bir işlem olan metinden işlemleri ekler. */
    public IsEmriBuilder islemler(String satirSatirIslemler) {
        IsEmri.islemleriAyir(satirSatirIslemler).forEach(this::islem);
        return this;
    }

    public IsEmriBuilder aciklama(String aciklama) {
        this.aciklama = (aciklama == null || aciklama.isBlank()) ? null : aciklama.trim();
        return this;
    }

    public IsEmriBuilder tahminiMaliyet(Double tahminiMaliyet) {
        this.tahminiMaliyet = tahminiMaliyet;
        return this;
    }

    /** Tüm zorunlu alanları kontrol eder ve "Bekliyor" durumunda yeni bir iş emri döndürür. */
    public IsEmri build() {
        if (randevu == null) {
            throw new IsKuraliException("İş emri bir randevuya bağlı olmalıdır.");
        }
        if (personel == null) {
            throw new IsKuraliException("İş emrine bir servis personeli atanmalıdır.");
        }
        if (personel.getRol() != Rol.PERSONEL || !personel.isAktif()) {
            throw new IsKuraliException("İş emri yalnızca aktif bir servis personeline atanabilir.");
        }
        if (islemler.isEmpty()) {
            throw new IsKuraliException("En az bir yapılacak işlem girilmelidir (her satıra bir işlem).");
        }
        if (islemler.size() > EN_FAZLA_ISLEM) {
            throw new IsKuraliException("Bir iş emrinde en fazla " + EN_FAZLA_ISLEM + " işlem olabilir.");
        }
        if (islemler.stream().anyMatch(i -> i.length() > 200)) {
            throw new IsKuraliException("Her işlem en fazla 200 karakter olabilir.");
        }
        if (aciklama != null && aciklama.length() > 500) {
            throw new IsKuraliException("Açıklama en fazla 500 karakter olabilir.");
        }
        if (tahminiMaliyet == null) {
            throw new IsKuraliException("Tahmini maliyet girilmelidir.");
        }

        IsEmri ie = new IsEmri(); // durum: Bekliyor
        ie.setRandevuId(randevu.getId());
        ie.setPersonelId(personel.getId());
        ie.setPersonelAdSoyad(personel.getAdSoyad());
        ie.setYapilacakIslemler(islemler);
        ie.setAciklama(aciklama);
        ie.setTahminiMaliyet(tahminiMaliyet);
        ie.setOlusturma(LocalDateTime.now());
        // Randevudan gelen gösterim bilgileri
        ie.setAracId(randevu.getAracId());
        ie.setPlaka(randevu.getPlaka());
        ie.setAracMarkaModel(randevu.getAracMarkaModel());
        ie.setMusteriId(randevu.getMusteriId());
        ie.setMusteriAdSoyad(randevu.getMusteriAdSoyad());
        ie.setServisTuruAdi(randevu.getServisTuruAdi());
        ie.setRandevuTarihSaat(randevu.getTarihSaat());
        return ie;
    }
}
