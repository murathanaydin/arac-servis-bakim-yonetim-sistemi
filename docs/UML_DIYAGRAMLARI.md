# UML Diyagramları

Diyagramlar [PlantUML](https://plantuml.com) ile hazırlanmıştır. Kaynak dosyalar (`.puml`) bu
klasördedir, çizimleri `png/` ve `svg/` klasörlerindedir. Diyagramlar uygulamanın gerçek
sınıf, metot ve tablo adlarıyla birebir uyumludur.

Yeniden üretmek için:
```bash
java -jar plantuml.jar -charset UTF-8 -tpng -o png docs/diyagramlar/*.puml
```

---

## 1. Use-Case Diyagramı

Üç kullanıcı rolü (Müşteri, Servis Personeli, Yönetici) ve her rolün yapabildiği işlemler.
Giriş, profil, şifre değiştirme ve çıkış tüm roller için ortaktır ("Kullanıcı" aktöründen kalıtım).

![Use-Case Diyagramı](diyagramlar/png/use_case.png)

## 2. ER Diyagramı

7 tablo, birincil anahtarlar (PK), yabancı anahtarlar (FK), benzersiz alanlar (UNIQUE) ve ilişkiler.

![ER Diyagramı](diyagramlar/png/er_diyagrami.png)

| İlişki | Tür | Açıklama |
|---|---|---|
| kullanicilar → araclar | 1 – N | Bir müşterinin birden çok aracı olabilir |
| araclar → randevular | 1 – N | Bir aracın birden çok randevusu olabilir |
| servis_turleri → randevular | 1 – N | Her randevunun bir servis türü vardır |
| randevular → is_emirleri | 1 – 0..1 | Bir randevudan en fazla bir iş emri açılır (`randevu_id UNIQUE`) |
| kullanicilar → is_emirleri | 0..1 – N | İş emrine atanan servis personeli |
| araclar → servis_gecmisi | 1 – N | Aracın tamamlanmış bakım/onarım kayıtları |
| is_emirleri → servis_gecmisi | 1 – 0..1 | Her tamamlanan iş emri için bir geçmiş kaydı |
| kullanicilar → bildirimler | 1 – N | Kullanıcıya gönderilen bildirimler |

## 3. Class Diyagramı 1: Kullanıcılar, veri erişimi, Factory ve Singleton

Abstract class'lar: **`Kullanici`** (→ `Musteri`, `ServisPersoneli`, `Yonetici`) ve
**`BaseDao<T>`** (→ 8 DAO). Ayrıca Factory (`KullaniciFactory`) ve Singleton
(`DatabaseConnection`, `SessionManager`).

![Class Diyagramı 1](diyagramlar/png/class_kullanici_ve_veri.png)

## 4. Class Diyagramı 2: İş emri desenleri

Abstract class **`IsEmriDurumu`** ve 6 durum (State), gözlemciler (Observer), `IsEmriBuilder`
(Builder) ve ücret stratejileri (Strategy). `IsEmri`, State ve Strategy için bağlam (context),
Observer için konudur (subject).

![Class Diyagramı 2](diyagramlar/png/class_is_emri_desenleri.png)

## 5. Sequence Diyagramı 1: Servis personeli iş emrini tamamlar

Rol: **Servis Personeli**. Tek işlemde State, Strategy, Observer ve Singleton'ın birlikte
çalışması ve transaction (COMMIT / ROLLBACK) akışı.

![Sequence Diyagramı 1](diyagramlar/png/sequence_is_emri_tamamla.png)

## 6. Sequence Diyagramı 2: Müşteri servis randevusu oluşturur

Rol: **Müşteri**. Rol bazlı erişim kontrolü (müşteri yalnızca kendi aracı için randevu alabilir),
kapasite ve çakışma kuralları.

![Sequence Diyagramı 2](diyagramlar/png/sequence_randevu_olustur.png)
