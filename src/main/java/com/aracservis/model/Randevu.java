package com.aracservis.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Servis randevusu. */
public class Randevu {

    public static final DateTimeFormatter TARIH_FORMATI = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    public static final DateTimeFormatter SAAT_FORMATI = DateTimeFormatter.ofPattern("HH:mm");

    private int id;
    private int aracId;
    private int servisTuruId;
    private LocalDateTime tarihSaat;
    private String aciklama;
    private RandevuDurumu durum = RandevuDurumu.BEKLIYOR;

    // Listelemelerde gösterim için JOIN ile okunan alanlar
    private String plaka;
    private String aracMarkaModel;
    private String servisTuruAdi;
    private int musteriId;
    private String musteriAdSoyad;
    private boolean isEmriVar;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getAracId() { return aracId; }
    public void setAracId(int aracId) { this.aracId = aracId; }

    public int getServisTuruId() { return servisTuruId; }
    public void setServisTuruId(int servisTuruId) { this.servisTuruId = servisTuruId; }

    public LocalDateTime getTarihSaat() { return tarihSaat; }
    public void setTarihSaat(LocalDateTime tarihSaat) { this.tarihSaat = tarihSaat; }

    public String getAciklama() { return aciklama; }
    public void setAciklama(String aciklama) { this.aciklama = aciklama; }

    public RandevuDurumu getDurum() { return durum; }
    public void setDurum(RandevuDurumu durum) { this.durum = durum; }

    public String getPlaka() { return plaka; }
    public void setPlaka(String plaka) { this.plaka = plaka; }

    public String getAracMarkaModel() { return aracMarkaModel; }
    public void setAracMarkaModel(String aracMarkaModel) { this.aracMarkaModel = aracMarkaModel; }

    public String getServisTuruAdi() { return servisTuruAdi; }
    public void setServisTuruAdi(String servisTuruAdi) { this.servisTuruAdi = servisTuruAdi; }

    public int getMusteriId() { return musteriId; }
    public void setMusteriId(int musteriId) { this.musteriId = musteriId; }

    public String getMusteriAdSoyad() { return musteriAdSoyad; }
    public void setMusteriAdSoyad(String musteriAdSoyad) { this.musteriAdSoyad = musteriAdSoyad; }

    public boolean isIsEmriVar() { return isEmriVar; }
    public void setIsEmriVar(boolean isEmriVar) { this.isEmriVar = isEmriVar; }

    // ---------- Tablolarda gösterim için ----------

    public String getTarihMetni() {
        return tarihSaat == null ? "" : tarihSaat.format(TARIH_FORMATI);
    }

    public String getSaatMetni() {
        return tarihSaat == null ? "" : tarihSaat.format(SAAT_FORMATI);
    }

    public String getDurumMetni() {
        return durum.getGorunenAd();
    }

    public boolean isGecmis() {
        return tarihSaat != null && tarihSaat.isBefore(LocalDateTime.now());
    }
}
