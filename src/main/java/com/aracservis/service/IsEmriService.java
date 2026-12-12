package com.aracservis.service;

import com.aracservis.builder.IsEmriBuilder;
import com.aracservis.dao.BildirimDao;
import com.aracservis.dao.IsEmriDao;
import com.aracservis.dao.KullaniciDao;
import com.aracservis.dao.RandevuDao;
import com.aracservis.dao.ServisGecmisiDao;
import com.aracservis.exception.IsKuraliException;
import com.aracservis.model.IsEmri;
import com.aracservis.model.Kullanici;
import com.aracservis.model.Randevu;
import com.aracservis.model.RandevuDurumu;
import com.aracservis.model.Rol;
import com.aracservis.model.Yetki;
import com.aracservis.observer.MusteriBildirimGozlemcisi;
import com.aracservis.observer.RandevuDurumGozlemcisi;
import com.aracservis.observer.ServisGecmisiGozlemcisi;
import com.aracservis.state.IsEmriDurumu;
import com.aracservis.strategy.UcretHesabi;
import com.aracservis.strategy.UcretHesaplamaStratejisi;
import com.aracservis.strategy.UcretStratejileri;
import com.aracservis.util.Dogrulama;
import com.aracservis.util.SessionManager;
import com.aracservis.util.VeritabaniIslemi;

import java.util.List;
import java.util.function.Consumer;

/**
 * İş emri süreçleri. Bu sınıf durum kurallarını bilmez (if-else yoktur):
 *  - Geçişin geçerli olup olmadığına iş emrinin o anki DURUM nesnesi karar verir (State),
 *  - geçişten sonra olacakları GÖZLEMCİLER yapar (Observer),
 *  - ücreti seçilen STRATEJİ hesaplar (Strategy),
 *  - yeni iş emri BUILDER ile kurulur (Builder).
 * Servis yalnızca yetki kontrolü, yükleme/kaydetme ve transaction yönetimini yapar.
 */
public class IsEmriService {

    private final IsEmriDao isEmriDao = new IsEmriDao();
    private final RandevuDao randevuDao = new RandevuDao();
    private final KullaniciDao kullaniciDao = new KullaniciDao();
    private final ServisGecmisiDao servisGecmisiDao = new ServisGecmisiDao();
    private final BildirimDao bildirimDao = new BildirimDao();

    /** OBSERVER: iş emrine sistemdeki gözlemciler eklenir. */
    private void gozlemcileriBagla(IsEmri ie) {
        ie.gozlemciEkle(new ServisGecmisiGozlemcisi(servisGecmisiDao));
        ie.gozlemciEkle(new RandevuDurumGozlemcisi(randevuDao));
        ie.gozlemciEkle(new MusteriBildirimGozlemcisi(bildirimDao));
    }

    // ---------- Oluşturma (Builder) ----------

    public List<Kullanici> atanabilirPersonel() {
        SessionManager.getInstance().yetkiGerektir(Yetki.IS_EMRI_YONET);
        return kullaniciDao.roleGoreListele(Rol.PERSONEL).stream().filter(Kullanici::isAktif).toList();
    }

    public IsEmri olustur(int randevuId, Kullanici personel, String islemler, String aciklama, String tahminiMaliyet) {
        SessionManager.getInstance().yetkiGerektir(Yetki.IS_EMRI_YONET);
        Randevu randevu = randevuDao.bulById(randevuId)
                .orElseThrow(() -> new IsKuraliException("Randevu bulunamadı."));
        if (randevu.getDurum() != RandevuDurumu.ONAYLANDI) {
            throw new IsKuraliException("İş emri yalnızca onaylanmış randevu için oluşturulabilir. "
                    + "Randevunun durumu: " + randevu.getDurumMetni() + ".");
        }
        if (randevu.isIsEmriVar()) {
            throw new IsKuraliException("Bu randevu için zaten bir iş emri var.");
        }
        Double maliyet = Dogrulama.tutarOpsiyonel(tahminiMaliyet, "Tahmini maliyet");

        // BUILDER: iş emri adım adım kurulur, tüm kontroller build() içindedir
        IsEmri ie = new IsEmriBuilder(randevu)
                .personel(personel)
                .islemler(islemler)
                .aciklama(aciklama)
                .tahminiMaliyet(maliyet)
                .build();

        VeritabaniIslemi.calistir(() -> {
            isEmriDao.ekle(ie);
            gozlemcileriBagla(ie);
            ie.olusturuldu(); // müşteriye "iş emri oluşturuldu" bildirimi
        });
        return ie;
    }

    // ---------- Durum geçişleri (State + Observer) ----------

    public IsEmri islemeAl(int isEmriId) {
        return durumGecisi(isEmriId, IsEmri::islemeAl);
    }

    public IsEmri bakimaBasla(int isEmriId) {
        return durumGecisi(isEmriId, IsEmri::bakimaBasla);
    }

    /** STRATEGY: seçilen ücret stratejisiyle tamamlar. */
    public IsEmri tamamla(int isEmriId, UcretHesaplamaStratejisi strateji, String iscilik, String parca) {
        if (strateji == null) {
            throw new IsKuraliException("Lütfen ücretlendirme türünü seçiniz.");
        }
        double iscilikTutari = zorunluTutar(iscilik, "İşçilik ücreti");
        double parcaTutari = zorunluTutar(parca, "Parça/malzeme tutarı");
        return durumGecisi(isEmriId, ie -> ie.tamamla(strateji, iscilikTutari, parcaTutari));
    }

    public IsEmri teslimEt(int isEmriId) {
        return durumGecisi(isEmriId, IsEmri::teslimEt);
    }

    public IsEmri iptalEt(int isEmriId) {
        return durumGecisi(isEmriId, IsEmri::iptalEt);
    }

    /**
     * Ortak akış: iş emrini yükle → gözlemcileri bağla → işlemi iş emrine (o da durumuna) devret
     * → kaydet. Hepsi tek transaction içinde; geçersiz geçişte durum sınıfı hata fırlatır ve hiçbir şey kaydedilmez.
     */
    private IsEmri durumGecisi(int isEmriId, Consumer<IsEmri> islem) {
        SessionManager.getInstance().yetkiGerektir(Yetki.IS_EMRI_YONET);
        VeritabaniIslemi.calistir(() -> {
            IsEmri ie = getir(isEmriId);
            gozlemcileriBagla(ie);
            islem.accept(ie);
            isEmriDao.guncelle(ie);
        });
        return getir(isEmriId);
    }

    // ---------- Düzenleme ----------

    public IsEmri guncelle(int isEmriId, Kullanici personel, String islemler, String aciklama, String tahminiMaliyet) {
        SessionManager.getInstance().yetkiGerektir(Yetki.IS_EMRI_YONET);
        IsEmri mevcut = getir(isEmriId);
        if (!mevcut.duzenlenebilir()) {
            throw new IsKuraliException("\"" + mevcut.getDurumAdi() + "\" durumundaki iş emri düzenlenemez.");
        }
        Randevu randevu = randevuDao.bulById(mevcut.getRandevuId())
                .orElseThrow(() -> new IsKuraliException("Randevu bulunamadı."));
        // Doğrulamalar için Builder yeniden kullanılır
        IsEmri yeni = new IsEmriBuilder(randevu).personel(personel).islemler(islemler).aciklama(aciklama)
                .tahminiMaliyet(Dogrulama.tutarOpsiyonel(tahminiMaliyet, "Tahmini maliyet")).build();
        mevcut.setPersonelId(yeni.getPersonelId());
        mevcut.setYapilacakIslemler(yeni.getYapilacakIslemler());
        mevcut.setAciklama(yeni.getAciklama());
        mevcut.setTahminiMaliyet(yeni.getTahminiMaliyet());
        isEmriDao.guncelle(mevcut);
        return getir(isEmriId);
    }

    // ---------- Listeleme ----------

    public List<IsEmri> listele(IsEmriDurumu durum, String metin, boolean sadeceBana) {
        Kullanici k = SessionManager.getInstance().herhangiYetkiGerektir(
                Yetki.IS_EMRI_YONET, Yetki.TUM_RANDEVU_VE_IS_EMIRLERINI_LISTELE);
        return isEmriDao.filtrele(durum, metin, sadeceBana ? Integer.valueOf(k.getId()) : null);
    }

    /** Müşterinin kendi araçlarına ait iş emirleri (iş emri takibi). */
    public List<IsEmri> isEmirlerim() {
        Kullanici k = SessionManager.getInstance().yetkiGerektir(Yetki.KENDI_RANDEVULARINI_YONET);
        return isEmriDao.musterininIsEmirleri(k.getId());
    }

    public IsEmri getir(int isEmriId) {
        IsEmri ie = isEmriDao.bulById(isEmriId)
                .orElseThrow(() -> new IsKuraliException("İş emri bulunamadı."));
        SessionManager.getInstance().kayitErisimKontrol(ie.getMusteriId(),
                Yetki.KENDI_RANDEVULARINI_YONET, Yetki.IS_EMRI_YONET);
        return ie;
    }

    // ---------- Ücret (Strategy) ----------

    public List<UcretHesaplamaStratejisi> ucretStratejileri() {
        return UcretStratejileri.tumu();
    }

    /** Tamamlama penceresinde canlı önizleme; geçersiz giriş varsa null döner. */
    public UcretHesabi ucretOnizle(UcretHesaplamaStratejisi strateji, String iscilik, String parca) {
        try {
            if (strateji == null) {
                return null;
            }
            return strateji.hesapla(zorunluTutar(iscilik, "İşçilik"), zorunluTutar(parca, "Parça"));
        } catch (IsKuraliException e) {
            return null;
        }
    }

    private double zorunluTutar(String metin, String alan) {
        Double d = Dogrulama.tutarOpsiyonel(metin, alan);
        if (d == null) {
            throw new IsKuraliException(alan + " girilmelidir (yoksa 0 yazınız).");
        }
        return d;
    }
}
