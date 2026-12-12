package com.aracservis.model;

/** Müşteriye ait araç kaydı. */
public class Arac {

    private int id;
    private int musteriId;
    private String plaka;
    private String marka;
    private String model;
    private int modelYili;
    private int kilometre;

    /** Listelemelerde gösterim için (veritabanı sütunu değil, JOIN ile okunur). */
    private String musteriAdSoyad;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getMusteriId() { return musteriId; }
    public void setMusteriId(int musteriId) { this.musteriId = musteriId; }

    public String getPlaka() { return plaka; }
    public void setPlaka(String plaka) { this.plaka = plaka; }

    public String getMarka() { return marka; }
    public void setMarka(String marka) { this.marka = marka; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public int getModelYili() { return modelYili; }
    public void setModelYili(int modelYili) { this.modelYili = modelYili; }

    public int getKilometre() { return kilometre; }
    public void setKilometre(int kilometre) { this.kilometre = kilometre; }

    public String getMusteriAdSoyad() { return musteriAdSoyad; }
    public void setMusteriAdSoyad(String musteriAdSoyad) { this.musteriAdSoyad = musteriAdSoyad; }

    /** Tabloda "85.000 km" biçiminde göstermek için. */
    public String getKilometreMetni() {
        return String.format(java.util.Locale.forLanguageTag("tr-TR"), "%,d km", kilometre);
    }

    public String getMarkaModel() {
        return marka + " " + model;
    }

    /** ComboBox'larda görünen metin. */
    @Override
    public String toString() {
        return plaka + " – " + marka + " " + model;
    }
}
