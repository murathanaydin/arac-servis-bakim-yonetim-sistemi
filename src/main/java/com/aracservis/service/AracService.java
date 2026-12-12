package com.aracservis.service;

import com.aracservis.dao.AracDao;
import com.aracservis.exception.IsKuraliException;
import com.aracservis.model.Arac;
import com.aracservis.model.Kullanici;
import com.aracservis.model.Yetki;
import com.aracservis.util.Dogrulama;
import com.aracservis.util.ServisAyarlari;
import com.aracservis.util.SessionManager;

import java.time.Year;
import java.util.List;

/**
 * Araç işlemlerinin iş kuralları.
 * Müşteri yalnızca kendi araçlarını, servis personeli tüm araçları yönetebilir.
 */
public class AracService {

    private final AracDao aracDao = new AracDao();

    /** Oturumdaki müşterinin araçları. */
    public List<Arac> araclarim() {
        Kullanici k = SessionManager.getInstance().yetkiGerektir(Yetki.KENDI_ARACLARINI_YONET);
        return aracDao.musterininAraclari(k.getId());
    }

    public List<Arac> musterininAraclari(int musteriId) {
        SessionManager.getInstance().kayitErisimKontrol(musteriId, Yetki.KENDI_ARACLARINI_YONET, Yetki.ARAC_YONET);
        return aracDao.musterininAraclari(musteriId);
    }

    public Arac aracEkle(int musteriId, String plaka, String marka, String model,
                         String modelYili, String kilometre) {
        SessionManager.getInstance().kayitErisimKontrol(musteriId, Yetki.KENDI_ARACLARINI_YONET, Yetki.ARAC_YONET);

        Arac arac = new Arac();
        arac.setMusteriId(musteriId);
        alanlariDoldur(arac, plaka, marka, model, modelYili, kilometre);

        if (aracDao.plakaKullaniliyorMu(arac.getPlaka(), 0)) {
            throw new IsKuraliException(arac.getPlaka() + " plakalı araç sistemde zaten kayıtlı.");
        }
        aracDao.ekle(arac);
        return arac;
    }

    public Arac aracGuncelle(int aracId, String plaka, String marka, String model,
                             String modelYili, String kilometre) {
        Arac arac = aracGetir(aracId);
        int eskiKilometre = arac.getKilometre();

        alanlariDoldur(arac, plaka, marka, model, modelYili, kilometre);

        if (arac.getKilometre() < eskiKilometre) {
            throw new IsKuraliException("Kilometre bilgisi azaltılamaz (kayıtlı değer: " + eskiKilometre + " km).");
        }
        if (aracDao.plakaKullaniliyorMu(arac.getPlaka(), arac.getId())) {
            throw new IsKuraliException(arac.getPlaka() + " plakalı başka bir araç sistemde kayıtlı.");
        }
        aracDao.guncelle(arac);
        return arac;
    }

    /** Servis kaydı (randevu) bulunan araç, geçmişin korunması için silinemez. */
    public void aracSil(int aracId) {
        Arac arac = aracGetir(aracId);
        if (aracDao.randevuSayisi(arac.getId()) > 0) {
            throw new IsKuraliException("Bu araca ait randevu/servis kaydı bulunduğu için araç silinemez. "
                    + "Servis geçmişi korunmalıdır.");
        }
        aracDao.sil(arac.getId());
    }

    /** Aracı getirir ve oturumdaki kullanıcının bu araca erişimi olup olmadığını kontrol eder. */
    public Arac aracGetir(int aracId) {
        Arac arac = aracDao.bulById(aracId)
                .orElseThrow(() -> new IsKuraliException("Araç kaydı bulunamadı."));
        SessionManager.getInstance().kayitErisimKontrol(arac.getMusteriId(),
                Yetki.KENDI_ARACLARINI_YONET, Yetki.ARAC_YONET);
        return arac;
    }

    private void alanlariDoldur(Arac arac, String plaka, String marka, String model,
                                String modelYili, String kilometre) {
        arac.setPlaka(Dogrulama.plaka(plaka));
        arac.setMarka(Dogrulama.metin(marka, "Marka", 2, 40));
        arac.setModel(Dogrulama.metin(model, "Model", 1, 40));
        arac.setModelYili(Dogrulama.tamSayi(modelYili, "Model yılı",
                ServisAyarlari.EN_ESKI_MODEL_YILI, Year.now().getValue() + 1));
        arac.setKilometre(Dogrulama.tamSayi(kilometre, "Kilometre", 0, ServisAyarlari.EN_FAZLA_KILOMETRE));
    }
}
