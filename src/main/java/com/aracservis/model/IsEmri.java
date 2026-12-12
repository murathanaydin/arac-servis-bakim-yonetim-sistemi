package com.aracservis.model;

import com.aracservis.observer.IsEmriGozlemcisi;
import com.aracservis.state.BekliyorDurumu;
import com.aracservis.state.IsEmriDurumu;
import com.aracservis.strategy.UcretHesabi;
import com.aracservis.strategy.UcretHesaplamaStratejisi;
import com.aracservis.strategy.UcretStratejileri;
import com.aracservis.util.ParaBicimi;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * İş emri. Üç desenin buluştuğu sınıftır:
 *
 *  - STATE (bağlam / context): Durum geçişlerini kendisi yapmaz, o anki durum nesnesine devreder
 *    (islemeAl() → durum.islemeAl(this)). Hangi geçişin geçerli olduğuna durum sınıfı karar verir.
 *
 *  - OBSERVER (konu / subject): Durum her değiştiğinde kayıtlı gözlemcileri bilgilendirir.
 *
 *  - STRATEGY (bağlam): Tamamlanırken ücreti, seçilen hesaplama stratejisine hesaplatır.
 *
 * Yeni iş emri nesnesi IsEmriBuilder ile oluşturulur (BUILDER).
 */
public class IsEmri {

    public static final DateTimeFormatter TARIH_SAAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private int id;
    private int randevuId;
    private Integer personelId;
    private List<String> yapilacakIslemler = new ArrayList<>();
    private String aciklama;
    private double tahminiMaliyet;
    private Double iscilikUcreti;
    private Double parcaTutari;
    private Double nihaiUcret;
    private String ucretTuru;
    private LocalDateTime olusturma;
    private LocalDateTime tamamlanma;
    private LocalDateTime teslimTarihi;

    /** STATE: o anki durum nesnesi. Yeni iş emri "Bekliyor" durumunda başlar. */
    private IsEmriDurumu durum = new BekliyorDurumu();

    /** OBSERVER: durum değişikliğinden haberdar edilecek gözlemciler. */
    private final List<IsEmriGozlemcisi> gozlemciler = new ArrayList<>();

    // Gösterim için JOIN ile okunan alanlar
    private int aracId;
    private String plaka;
    private String aracMarkaModel;
    private int aracKilometre;
    private int musteriId;
    private String musteriAdSoyad;
    private String personelAdSoyad;
    private String servisTuruAdi;
    private LocalDateTime randevuTarihSaat;

    // ======================= STATE: işlemler duruma devredilir =======================

    public void islemeAl() {
        durum.islemeAl(this);
    }

    public void bakimaBasla() {
        durum.bakimaBasla(this);
    }

    /** STRATEGY: ücret, seçilen stratejiye hesaplatılır; tamamlanıp tamamlanamayacağına durum karar verir. */
    public void tamamla(UcretHesaplamaStratejisi strateji, double iscilik, double parca) {
        UcretHesabi hesap = strateji.hesapla(iscilik, parca);
        durum.tamamla(this, hesap, strateji.getKod());
    }

    public void teslimEt() {
        durum.teslimEt(this);
    }

    public void iptalEt() {
        durum.iptalEt(this);
    }

    public boolean duzenlenebilir() {
        return durum.duzenlenebilir();
    }

    /**
     * Yalnızca durum sınıfları çağırır: yeni durumu atar ve gözlemcileri bilgilendirir.
     */
    public void durumuDegistir(IsEmriDurumu yeniDurum) {
        IsEmriDurumu eski = this.durum;
        this.durum = yeniDurum;
        gozlemcileriBilgilendir(eski, yeniDurum);
    }

    /** Durum sınıfı (DevamEdiyorDurumu) tamamlama sırasında ücret bilgisini kaydeder. */
    public void ucretBilgisiniKaydet(UcretHesabi hesap, String stratejiKodu) {
        this.iscilikUcreti = hesap.iscilik();
        this.parcaTutari = hesap.parca();
        this.nihaiUcret = hesap.toplam();
        this.ucretTuru = stratejiKodu;
    }

    // ======================= OBSERVER: konu (subject) metotları =======================

    public void gozlemciEkle(IsEmriGozlemcisi g) {
        gozlemciler.add(g);
    }

    public void gozlemciCikar(IsEmriGozlemcisi g) {
        gozlemciler.remove(g);
    }

    /** İş emri ilk kez kaydedildiğinde çağrılır (önceki durum yok). */
    public void olusturuldu() {
        gozlemcileriBilgilendir(null, durum);
    }

    private void gozlemcileriBilgilendir(IsEmriDurumu eski, IsEmriDurumu yeni) {
        for (IsEmriGozlemcisi g : List.copyOf(gozlemciler)) {
            g.durumDegisti(this, eski, yeni);
        }
    }

    // ======================= Getter / Setter =======================

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getRandevuId() { return randevuId; }
    public void setRandevuId(int randevuId) { this.randevuId = randevuId; }

    public Integer getPersonelId() { return personelId; }
    public void setPersonelId(Integer personelId) { this.personelId = personelId; }

    public List<String> getYapilacakIslemler() { return yapilacakIslemler; }
    public void setYapilacakIslemler(List<String> yapilacakIslemler) { this.yapilacakIslemler = new ArrayList<>(yapilacakIslemler); }

    public String getAciklama() { return aciklama; }
    public void setAciklama(String aciklama) { this.aciklama = aciklama; }

    public double getTahminiMaliyet() { return tahminiMaliyet; }
    public void setTahminiMaliyet(double tahminiMaliyet) { this.tahminiMaliyet = tahminiMaliyet; }

    public Double getIscilikUcreti() { return iscilikUcreti; }
    public void setIscilikUcreti(Double iscilikUcreti) { this.iscilikUcreti = iscilikUcreti; }

    public Double getParcaTutari() { return parcaTutari; }
    public void setParcaTutari(Double parcaTutari) { this.parcaTutari = parcaTutari; }

    public Double getNihaiUcret() { return nihaiUcret; }
    public void setNihaiUcret(Double nihaiUcret) { this.nihaiUcret = nihaiUcret; }

    public String getUcretTuru() { return ucretTuru; }
    public void setUcretTuru(String ucretTuru) { this.ucretTuru = ucretTuru; }

    public LocalDateTime getOlusturma() { return olusturma; }
    public void setOlusturma(LocalDateTime olusturma) { this.olusturma = olusturma; }

    public LocalDateTime getTamamlanma() { return tamamlanma; }
    public void setTamamlanma(LocalDateTime tamamlanma) { this.tamamlanma = tamamlanma; }

    public LocalDateTime getTeslimTarihi() { return teslimTarihi; }
    public void setTeslimTarihi(LocalDateTime teslimTarihi) { this.teslimTarihi = teslimTarihi; }

    public IsEmriDurumu getDurum() { return durum; }

    /** Veritabanından okurken kullanılır; gözlemcileri TETİKLEMEZ. */
    public void setDurum(IsEmriDurumu durum) { this.durum = durum; }

    public int getAracId() { return aracId; }
    public void setAracId(int aracId) { this.aracId = aracId; }

    public String getPlaka() { return plaka; }
    public void setPlaka(String plaka) { this.plaka = plaka; }

    public String getAracMarkaModel() { return aracMarkaModel; }
    public void setAracMarkaModel(String aracMarkaModel) { this.aracMarkaModel = aracMarkaModel; }

    public int getAracKilometre() { return aracKilometre; }
    public void setAracKilometre(int aracKilometre) { this.aracKilometre = aracKilometre; }

    public int getMusteriId() { return musteriId; }
    public void setMusteriId(int musteriId) { this.musteriId = musteriId; }

    public String getMusteriAdSoyad() { return musteriAdSoyad; }
    public void setMusteriAdSoyad(String musteriAdSoyad) { this.musteriAdSoyad = musteriAdSoyad; }

    public String getPersonelAdSoyad() { return personelAdSoyad; }
    public void setPersonelAdSoyad(String personelAdSoyad) { this.personelAdSoyad = personelAdSoyad; }

    public String getServisTuruAdi() { return servisTuruAdi; }
    public void setServisTuruAdi(String servisTuruAdi) { this.servisTuruAdi = servisTuruAdi; }

    public LocalDateTime getRandevuTarihSaat() { return randevuTarihSaat; }
    public void setRandevuTarihSaat(LocalDateTime randevuTarihSaat) { this.randevuTarihSaat = randevuTarihSaat; }

    // ======================= Tablolarda gösterim =======================

    public String getNo() { return "#" + id; }

    public String getDurumAdi() { return durum.getAd(); }

    public String getDurumKisaAdi() { return durum.getKisaAd(); }

    public String getRandevuMetni() {
        return randevuTarihSaat == null ? "" : randevuTarihSaat.format(TARIH_SAAT);
    }

    public String getTahminiMaliyetMetni() { return ParaBicimi.bicimle(tahminiMaliyet); }

    public String getUcretMetni() { return ParaBicimi.bicimle(nihaiUcret); }

    public String getIslemlerMetni() { return String.join("\n", yapilacakIslemler); }

    /** Tabloda tek satır gösterim: "Yağ değişimi, Filtre değişimi" */
    public String getIslemlerOzeti() { return String.join(", ", yapilacakIslemler); }

    public String getUcretTuruAdi() { return UcretStratejileri.adi(ucretTuru); }

    /** Veritabanına yazmak / okumak için işlemler satır satır saklanır. */
    public static List<String> islemleriAyir(String metin) {
        if (metin == null || metin.isBlank()) {
            return new ArrayList<>();
        }
        return new ArrayList<>(Arrays.stream(metin.split("\\R")).map(String::trim).filter(s -> !s.isEmpty()).toList());
    }
}
