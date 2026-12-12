package com.aracservis.service;

import com.aracservis.dao.ServisTuruDao;
import com.aracservis.exception.IsKuraliException;
import com.aracservis.model.ServisTuru;
import com.aracservis.model.Yetki;
import com.aracservis.util.Dogrulama;
import com.aracservis.util.SessionManager;

import java.util.List;
import java.util.Locale;

/** Yöneticinin servis türlerini (bakım, yağ değişimi, fren kontrolü ...) tanımladığı işlemler. */
public class ServisTuruService {

    private final ServisTuruDao servisTuruDao = new ServisTuruDao();

    public List<ServisTuru> tumTurler() {
        SessionManager.getInstance().yetkiGerektir(Yetki.SERVIS_TURU_YONET);
        return servisTuruDao.adaGoreTumu();
    }

    public ServisTuru ekle(String ad, String aciklama, String fiyat, boolean aktif) {
        SessionManager.getInstance().yetkiGerektir(Yetki.SERVIS_TURU_YONET);
        ServisTuru s = new ServisTuru();
        alanlariDoldur(s, ad, aciklama, fiyat, aktif);
        if (adKullaniliyorMu(s.getAd(), 0)) {
            throw new IsKuraliException("\"" + s.getAd() + "\" adında bir servis türü zaten var.");
        }
        servisTuruDao.ekle(s);
        return s;
    }

    public ServisTuru guncelle(int id, String ad, String aciklama, String fiyat, boolean aktif) {
        SessionManager.getInstance().yetkiGerektir(Yetki.SERVIS_TURU_YONET);
        ServisTuru s = servisTuruDao.bulById(id)
                .orElseThrow(() -> new IsKuraliException("Servis türü bulunamadı."));
        alanlariDoldur(s, ad, aciklama, fiyat, aktif);
        if (adKullaniliyorMu(s.getAd(), s.getId())) {
            throw new IsKuraliException("\"" + s.getAd() + "\" adında başka bir servis türü var.");
        }
        servisTuruDao.guncelle(s);
        return s;
    }

    /** Randevularda kullanılmış tür silinemez; geçmiş kayıtlar bozulmasın diye pasif yapılmalıdır. */
    public void sil(int id) {
        SessionManager.getInstance().yetkiGerektir(Yetki.SERVIS_TURU_YONET);
        int kullanim = servisTuruDao.kullanimSayisi(id);
        if (kullanim > 0) {
            throw new IsKuraliException("Bu servis türü " + kullanim + " randevuda kullanıldığı için silinemez. "
                    + "Yeni randevularda görünmemesi için \"Aktif\" kutusunu kaldırıp kaydedebilirsiniz.");
        }
        servisTuruDao.sil(id);
    }

    /** Türkçe büyük/küçük harf duyarsız ad karşılaştırması ("KLİMA" = "klima"). */
    private boolean adKullaniliyorMu(String ad, int haricId) {
        Locale tr = Locale.forLanguageTag("tr-TR");
        String aranan = ad.toLowerCase(tr);
        return servisTuruDao.adaGoreTumu().stream()
                .anyMatch(t -> t.getId() != haricId && t.getAd().toLowerCase(tr).equals(aranan));
    }

    private void alanlariDoldur(ServisTuru s, String ad, String aciklama, String fiyat, boolean aktif) {
        s.setAd(Dogrulama.metin(ad, "Servis türü adı", 2, 50));
        s.setAciklama(Dogrulama.metinOpsiyonel(aciklama, "Açıklama", 200));
        s.setFiyat(Dogrulama.tutarOpsiyonel(fiyat, "Fiyat"));
        s.setAktif(aktif);
    }
}
