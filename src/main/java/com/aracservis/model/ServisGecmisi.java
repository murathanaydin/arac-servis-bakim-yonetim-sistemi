package com.aracservis.model;

import com.aracservis.util.ParaBicimi;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Aracın tamamlanmış bakım/onarım kaydı. İş emri "Tamamlandı" olduğunda Observer tarafından eklenir. */
public class ServisGecmisi {

    private static final DateTimeFormatter TARIH = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private int id;
    private int aracId;
    private int isEmriId;
    private LocalDateTime tarih;
    private int kilometre;
    private String yapilanIslemler;
    private double ucret;

    // Gösterim için
    private String plaka;
    private String aracMarkaModel;
    private String musteriAdSoyad;
    private String servisTuruAdi;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getAracId() { return aracId; }
    public void setAracId(int aracId) { this.aracId = aracId; }

    public int getIsEmriId() { return isEmriId; }
    public void setIsEmriId(int isEmriId) { this.isEmriId = isEmriId; }

    public LocalDateTime getTarih() { return tarih; }
    public void setTarih(LocalDateTime tarih) { this.tarih = tarih; }

    public int getKilometre() { return kilometre; }
    public void setKilometre(int kilometre) { this.kilometre = kilometre; }

    public String getYapilanIslemler() { return yapilanIslemler; }
    public void setYapilanIslemler(String yapilanIslemler) { this.yapilanIslemler = yapilanIslemler; }

    public double getUcret() { return ucret; }
    public void setUcret(double ucret) { this.ucret = ucret; }

    public String getPlaka() { return plaka; }
    public void setPlaka(String plaka) { this.plaka = plaka; }

    public String getAracMarkaModel() { return aracMarkaModel; }
    public void setAracMarkaModel(String aracMarkaModel) { this.aracMarkaModel = aracMarkaModel; }

    public String getMusteriAdSoyad() { return musteriAdSoyad; }
    public void setMusteriAdSoyad(String musteriAdSoyad) { this.musteriAdSoyad = musteriAdSoyad; }

    public String getServisTuruAdi() { return servisTuruAdi; }
    public void setServisTuruAdi(String servisTuruAdi) { this.servisTuruAdi = servisTuruAdi; }

    public String getTarihMetni() { return tarih == null ? "" : tarih.format(TARIH); }

    public String getKilometreMetni() {
        return String.format(Locale.forLanguageTag("tr-TR"), "%,d km", kilometre);
    }

    public String getUcretMetni() { return ParaBicimi.bicimle(ucret); }

    public String getIslemlerOzeti() {
        return yapilanIslemler == null ? "" : yapilanIslemler.replace("\n", ", ");
    }

    public String getIsEmriNo() { return "#" + isEmriId; }
}
