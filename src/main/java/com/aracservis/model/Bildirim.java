package com.aracservis.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Kullanıcıya gösterilen bildirim (ör. "Aracınızın iş emri işleme alındı"). */
public class Bildirim {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private int id;
    private int kullaniciId;
    private String mesaj;
    private boolean okundu;
    private LocalDateTime tarih;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getKullaniciId() { return kullaniciId; }
    public void setKullaniciId(int kullaniciId) { this.kullaniciId = kullaniciId; }

    public String getMesaj() { return mesaj; }
    public void setMesaj(String mesaj) { this.mesaj = mesaj; }

    public boolean isOkundu() { return okundu; }
    public void setOkundu(boolean okundu) { this.okundu = okundu; }

    public LocalDateTime getTarih() { return tarih; }
    public void setTarih(LocalDateTime tarih) { this.tarih = tarih; }

    @Override
    public String toString() {
        return (okundu ? "" : "● ") + (tarih == null ? "" : tarih.format(FORMAT) + "  ") + mesaj;
    }
}
