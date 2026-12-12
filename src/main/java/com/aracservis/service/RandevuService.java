package com.aracservis.service;

import com.aracservis.dao.RandevuDao;
import com.aracservis.dao.ServisTuruDao;
import com.aracservis.exception.IsKuraliException;
import com.aracservis.model.Arac;
import com.aracservis.model.Kullanici;
import com.aracservis.model.Randevu;
import com.aracservis.model.RandevuDurumu;
import com.aracservis.model.ServisTuru;
import com.aracservis.model.Yetki;
import com.aracservis.util.Dogrulama;
import com.aracservis.util.ServisAyarlari;
import com.aracservis.util.SessionManager;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Servis randevusu iş kuralları:
 *  - Geçmiş tarihe, kapalı güne (Pazar) veya çalışma saatleri dışına randevu alınamaz.
 *  - Aynı saat dilimindeki aktif randevu sayısı atölye kapasitesini aşamaz.
 *  - Bir aracın aynı gün içinde birden fazla aktif randevusu olamaz (çakışma).
 *  - Müşteri yalnızca kendi araçları için randevu oluşturup iptal edebilir.
 */
public class RandevuService {

    private final RandevuDao randevuDao = new RandevuDao();
    private final ServisTuruDao servisTuruDao = new ServisTuruDao();
    private final AracService aracService = new AracService();

    public List<ServisTuru> aktifServisTurleri() {
        return servisTuruDao.aktifTurler();
    }

    /** Oturumdaki müşterinin randevuları (yeniden eskiye). */
    public List<Randevu> randevularim() {
        Kullanici k = SessionManager.getInstance().yetkiGerektir(Yetki.KENDI_RANDEVULARINI_YONET);
        return randevuDao.musterininRandevulari(k.getId());
    }

    /** Seçilen gün için kapasitesi dolmamış ve geçmemiş saatler. */
    public List<LocalTime> musaitSaatler(LocalDate gun) {
        List<LocalTime> saatler = new ArrayList<>();
        if (gun == null || gunUygunDegilMesaji(gun) != null) {
            return saatler;
        }
        LocalDateTime simdi = LocalDateTime.now();
        for (int saat = ServisAyarlari.ACILIS_SAATI; saat < ServisAyarlari.KAPANIS_SAATI; saat++) {
            LocalDateTime dilim = gun.atTime(saat, 0);
            if (dilim.isAfter(simdi)
                    && randevuDao.saatDilimiDolulugu(dilim, 0) < ServisAyarlari.SAAT_BASI_KAPASITE) {
                saatler.add(LocalTime.of(saat, 0));
            }
        }
        return saatler;
    }

    /** Takvimde seçilemeyecek günler için (DatePicker) kullanılır. null dönerse gün uygundur. */
    public String gunUygunDegilMesaji(LocalDate gun) {
        LocalDate bugun = LocalDate.now();
        if (gun.isBefore(bugun)) {
            return "Geçmiş bir tarihe randevu oluşturulamaz.";
        }
        if (gun.isAfter(bugun.plusDays(ServisAyarlari.EN_FAZLA_GUN_ILERI))) {
            return "En fazla " + ServisAyarlari.EN_FAZLA_GUN_ILERI + " gün sonrasına randevu oluşturulabilir.";
        }
        if (gun.getDayOfWeek() == ServisAyarlari.KAPALI_GUN) {
            return "Servisimiz Pazar günleri kapalıdır.";
        }
        return null;
    }

    public Randevu randevuOlustur(Integer aracId, ServisTuru servisTuru, LocalDate gun,
                                  LocalTime saat, String aciklama) {
        if (aracId == null) {
            throw new IsKuraliException("Lütfen randevu için bir araç seçiniz.");
        }
        Arac arac = aracService.aracGetir(aracId); // erişim kontrolü burada yapılır
        SessionManager.getInstance().kayitErisimKontrol(arac.getMusteriId(),
                Yetki.KENDI_RANDEVULARINI_YONET, Yetki.RANDEVU_YONET);

        if (servisTuru == null) {
            throw new IsKuraliException("Lütfen servis türünü seçiniz.");
        }
        ServisTuru tur = servisTuruDao.bulById(servisTuru.getId())
                .filter(ServisTuru::isAktif)
                .orElseThrow(() -> new IsKuraliException("Seçilen servis türü artık hizmet vermemektedir."));
        if (gun == null) {
            throw new IsKuraliException("Lütfen randevu tarihini seçiniz.");
        }
        String gunHatasi = gunUygunDegilMesaji(gun);
        if (gunHatasi != null) {
            throw new IsKuraliException(gunHatasi);
        }
        if (saat == null) {
            throw new IsKuraliException("Lütfen randevu saatini seçiniz.");
        }
        if (saat.getMinute() != 0 || saat.getHour() < ServisAyarlari.ACILIS_SAATI
                || saat.getHour() >= ServisAyarlari.KAPANIS_SAATI) {
            throw new IsKuraliException("Randevular " + ServisAyarlari.ACILIS_SAATI + ":00 – "
                    + (ServisAyarlari.KAPANIS_SAATI - 1) + ":00 arasında, saat başlarında oluşturulabilir.");
        }
        LocalDateTime tarihSaat = gun.atTime(saat);
        if (!tarihSaat.isAfter(LocalDateTime.now())) {
            throw new IsKuraliException("Geçmiş bir saate randevu oluşturulamaz.");
        }
        String temizAciklama = Dogrulama.metin(aciklama, "Açıklama", 3, 500);

        if (randevuDao.aracinGunlukAktifRandevusuVarMi(arac.getId(), gun, 0)) {
            throw new IsKuraliException(arac.getPlaka() + " plakalı aracın bu tarihte zaten aktif bir randevusu var.");
        }
        if (randevuDao.saatDilimiDolulugu(tarihSaat, 0) >= ServisAyarlari.SAAT_BASI_KAPASITE) {
            throw new IsKuraliException("Seçilen saat dolu. Lütfen başka bir saat seçiniz.");
        }

        Randevu r = new Randevu();
        r.setAracId(arac.getId());
        r.setServisTuruId(tur.getId());
        r.setTarihSaat(tarihSaat);
        r.setAciklama(temizAciklama);
        r.setDurum(RandevuDurumu.BEKLIYOR);
        randevuDao.ekle(r);
        return r;
    }

    /** Müşterinin kendi randevusunu iptal etmesi. */
    public void musteriIptal(int randevuId) {
        Randevu r = randevuDao.bulById(randevuId)
                .orElseThrow(() -> new IsKuraliException("Randevu bulunamadı."));
        SessionManager.getInstance().kayitErisimKontrol(r.getMusteriId(), Yetki.KENDI_RANDEVULARINI_YONET, null);

        if (!r.getDurum().isAktif()) {
            throw new IsKuraliException("Durumu \"" + r.getDurumMetni() + "\" olan randevu iptal edilemez.");
        }
        if (r.isIsEmriVar()) {
            throw new IsKuraliException("Bu randevu için iş emri oluşturulmuş, aracınız işlemde. "
                    + "İptal için servisle iletişime geçiniz.");
        }
        if (r.getTarihSaat().isBefore(LocalDateTime.now().plusHours(ServisAyarlari.IPTAL_ICIN_EN_AZ_SAAT))) {
            throw new IsKuraliException("Randevuya " + ServisAyarlari.IPTAL_ICIN_EN_AZ_SAAT
                    + " saatten az kaldığı için çevrimiçi iptal yapılamaz. Lütfen servisle iletişime geçiniz.");
        }
        randevuDao.durumGuncelle(r.getId(), RandevuDurumu.IPTAL_EDILDI);
    }
}
