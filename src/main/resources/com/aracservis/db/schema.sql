-- Araç Servis ve Bakım Yönetim Sistemi - Veritabanı Şeması (SQLite)
-- Uygulama her açılışta bu dosyayı çalıştırır; IF NOT EXISTS sayesinde mevcut veriler korunur.

CREATE TABLE IF NOT EXISTS kullanicilar (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    ad            TEXT    NOT NULL,
    soyad         TEXT    NOT NULL,
    email         TEXT    NOT NULL UNIQUE,
    telefon       TEXT,
    sifre_hash    TEXT    NOT NULL,
    rol           TEXT    NOT NULL CHECK (rol IN ('MUSTERI', 'PERSONEL', 'YONETICI')),
    aktif         INTEGER NOT NULL DEFAULT 1,
    olusturma     TEXT    NOT NULL DEFAULT (datetime('now', 'localtime'))
);

CREATE TABLE IF NOT EXISTS araclar (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    musteri_id    INTEGER NOT NULL,
    plaka         TEXT    NOT NULL UNIQUE,
    marka         TEXT    NOT NULL,
    model         TEXT    NOT NULL,
    model_yili    INTEGER NOT NULL CHECK (model_yili BETWEEN 1950 AND 2100),
    kilometre     INTEGER NOT NULL CHECK (kilometre >= 0),
    FOREIGN KEY (musteri_id) REFERENCES kullanicilar(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS servis_turleri (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    ad            TEXT    NOT NULL UNIQUE,
    aciklama      TEXT,
    fiyat         REAL    CHECK (fiyat IS NULL OR fiyat >= 0),
    aktif         INTEGER NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS randevular (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    arac_id         INTEGER NOT NULL,
    servis_turu_id  INTEGER NOT NULL,
    tarih_saat      TEXT    NOT NULL,             -- 'yyyy-MM-dd HH:mm'
    aciklama        TEXT,
    durum           TEXT    NOT NULL DEFAULT 'BEKLIYOR'
                    CHECK (durum IN ('BEKLIYOR', 'ONAYLANDI', 'IPTAL_EDILDI', 'TAMAMLANDI')),
    olusturma       TEXT    NOT NULL DEFAULT (datetime('now', 'localtime')),
    FOREIGN KEY (arac_id)        REFERENCES araclar(id) ON DELETE CASCADE,
    FOREIGN KEY (servis_turu_id) REFERENCES servis_turleri(id)
);

CREATE TABLE IF NOT EXISTS is_emirleri (
    id                  INTEGER PRIMARY KEY AUTOINCREMENT,
    randevu_id          INTEGER NOT NULL UNIQUE,  -- bir randevuya tek iş emri
    personel_id         INTEGER,
    yapilacak_islemler  TEXT    NOT NULL,
    aciklama            TEXT,
    tahmini_maliyet     REAL    NOT NULL DEFAULT 0 CHECK (tahmini_maliyet >= 0),
    iscilik_ucreti      REAL,
    parca_tutari        REAL,
    nihai_ucret         REAL    CHECK (nihai_ucret IS NULL OR nihai_ucret >= 0),
    ucret_turu          TEXT,                     -- Strategy kodu (STANDART, GARANTI, SADIK_MUSTERI)
    durum               TEXT    NOT NULL DEFAULT 'BEKLIYOR'
                        CHECK (durum IN ('BEKLIYOR', 'ISLEME_ALINDI', 'DEVAM_EDIYOR',
                                         'TAMAMLANDI', 'TESLIM_EDILDI', 'IPTAL_EDILDI')),
    olusturma           TEXT    NOT NULL DEFAULT (datetime('now', 'localtime')),
    tamamlanma          TEXT,
    teslim_tarihi       TEXT,
    FOREIGN KEY (randevu_id)  REFERENCES randevular(id) ON DELETE CASCADE,
    FOREIGN KEY (personel_id) REFERENCES kullanicilar(id)
);

CREATE TABLE IF NOT EXISTS servis_gecmisi (
    id                INTEGER PRIMARY KEY AUTOINCREMENT,
    arac_id           INTEGER NOT NULL,
    is_emri_id        INTEGER NOT NULL UNIQUE,
    tarih             TEXT    NOT NULL,
    kilometre         INTEGER NOT NULL,
    yapilan_islemler  TEXT    NOT NULL,
    ucret             REAL    NOT NULL DEFAULT 0,
    FOREIGN KEY (arac_id)    REFERENCES araclar(id) ON DELETE CASCADE,
    FOREIGN KEY (is_emri_id) REFERENCES is_emirleri(id)
);

CREATE TABLE IF NOT EXISTS bildirimler (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    kullanici_id  INTEGER NOT NULL,
    mesaj         TEXT    NOT NULL,
    okundu        INTEGER NOT NULL DEFAULT 0,
    tarih         TEXT    NOT NULL DEFAULT (datetime('now', 'localtime')),
    FOREIGN KEY (kullanici_id) REFERENCES kullanicilar(id) ON DELETE CASCADE
);
