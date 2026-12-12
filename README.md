# Araç Servis ve Bakım Yönetim Sistemi

Kırklareli Üniversitesi Mühendislik Fakültesi Yazılım Mühendisliği Bölümü,
**Yazılım Mimarisi ve Tasarımı** dersi dönem projesi (**PRJ-6**).

## Amaç ve Kapsam

Müşterilerin araçlarını sisteme kaydedip servis randevusu oluşturabildiği; servis personelinin
müşteri, araç, randevu, bakım/onarım ve iş emri süreçlerini; yöneticinin ise servis personelini,
servis türlerini ve servis özetlerini yönetebildiği bir **JavaFX masaüstü uygulaması**.

Proje, nesne yönelimli programlama kavramlarını, katmanlı mimariyi, ilişkisel veritabanı
modellemesini ve **6 tasarım desenini** (Singleton, Factory, State, Observer, Builder, Strategy)
çalışan bir uygulamada bir araya getirir.

## Özellikler

**Müşteri**
- Kayıt olma, giriş, profil görüntüleme/güncelleme, şifre değiştirme
- Araç kaydı oluşturma, listeleme, detay görüntüleme, güncelleme ve silme (plaka, marka, model, model yılı, kilometre)
- Araç seçerek servis randevusu oluşturma (tarih, saat, servis türü, açıklama); takvimde yalnızca uygun günler ve boş saatler
- Randevuları listeleme, detay görüntüleme ve kurallara uygun iptal
- İş emri durumunu takip etme ve bildirimleri görüntüleme
- Araçlarının bakım/onarım geçmişini görüntüleme

**Servis Personeli**
- Müşteri ve araç kayıtlarını listeleme; ad, soyad, telefon, e-posta veya **plaka** ile arama
- Müşteri ve araç kaydı oluşturma ve güncelleme
- Randevuları tarih, müşteri, plaka, servis türü ve durum ile filtreleme; onaylama, güncelleme ve iptal
- Randevu için **iş emri** oluşturma (araç, yapılacak işlemler, açıklama, atanan personel, tahmini maliyet)
- İş emri durumlarını ilerletme: Bekliyor → İşleme Alındı → Bakım/Onarım Devam Ediyor → Tamamlandı → Teslim Edildi / İptal Edildi
- Tamamlanan iş için servis ücretini hesaplama (standart / garanti / sadık müşteri)
- Müşterilerin servis geçmişini görüntüleme

**Yönetici**
- Servis personeli oluşturma, güncelleme, listeleme; aktif/pasif yapma
- Servis türü tanımlama (isteğe bağlı fiyatla)
- Tüm randevuları, iş emirlerini ve servis geçmişini listeleme
- **Özet bilgiler:** bugünkü randevular, onay bekleyenler, açık iş emirleri, bu ay tamamlanan iş emri ve ciro, 7 günlük randevu yoğunluğu, iş emri durum dağılımı, servis türü yoğunluğu, personel performansı

## Ekran Görüntüleri

| Personel – İş Emirleri (State: butonlar duruma göre) | Müşteri – İş Emri Takibi (Observer: bildirimler) |
|---|---|
| ![İş emirleri](docs/ekran-goruntuleri/3_personel_is_emirleri.png) | ![İş emri takibi](docs/ekran-goruntuleri/5_musteri_is_emri_takibi.png) |
| **Müşteri – Randevularım** | **Yönetici – Özet Bilgiler** |
| ![Randevularım](docs/ekran-goruntuleri/2_musteri_randevularim.png) | ![Özet](docs/ekran-goruntuleri/6_yonetici_ozet.png) |

Diğer görüntüler: [docs/ekran-goruntuleri](docs/ekran-goruntuleri)

## Kullanıcı Rolleri ve Rol Tabanlı Yetkiler

| Yetki (`Yetki` enum) | Müşteri | Servis Personeli | Yönetici |
|---|:-:|:-:|:-:|
| `PROFIL_YONET`: kendi profili ve şifresi | ✔ | ✔ | ✔ |
| `KENDI_ARACLARINI_YONET` | ✔ | | |
| `KENDI_RANDEVULARINI_YONET` (iş emri takibi dahil) | ✔ | | |
| `KENDI_SERVIS_GECMISINI_GORUNTULE` | ✔ | | |
| `MUSTERI_YONET`, `ARAC_YONET` | | ✔ | |
| `RANDEVU_YONET`, `IS_EMRI_YONET` | | ✔ | |
| `TUM_SERVIS_GECMISINI_GORUNTULE` | | ✔ | ✔ |
| `PERSONEL_YONET`, `SERVIS_TURU_YONET` | | | ✔ |
| `TUM_RANDEVU_VE_IS_EMIRLERINI_LISTELE`, `OZET_RAPOR_GORUNTULE` | | | ✔ |

Yetkiler iki katmanda denetlenir: ekran açılırken (`AnaEkranController`) ve her servis metodunda
(`SessionManager.yetkiGerektir`, `kayitErisimKontrol`). Böylece müşteri yalnızca **kendi** profil,
araç, randevu ve iş emri kayıtlarına erişebilir.

## Kullanılan Teknolojiler

| Katman | Teknoloji |
|---|---|
| Dil | Java 17+ |
| Arayüz | JavaFX 21 (FXML + CSS, BarChart) |
| Veritabanı | SQLite 3 (ilişkisel; PK, FK, UNIQUE, CHECK kısıtları), dosya: `aracservis.db` |
| Veri erişimi | JDBC (`sqlite-jdbc`), DAO katmanı |
| Derleme | Maven (`javafx-maven-plugin`) |
| Diyagramlar | PlantUML |

## Uygulama Mimarisi

Katmanlı mimari kullanılmıştır. Üst katman yalnızca bir alttakini çağırır:

```
Controller (JavaFX ekranları, FXML)  →  Service (iş kuralları + yetki)  →  DAO (SQL)  →  SQLite
                                           │
                          state / observer / builder / strategy / factory (desen sınıfları)
```

```
src/main/java/com/aracservis/
├── MainApp.java                 Uygulama girişi
├── model/                       Varlıklar: Kullanici (abstract) ve alt sınıfları, Arac, Randevu, IsEmri, ...
├── dao/                         BaseDao<T> (abstract) ve 8 DAO
├── service/                     İş kuralları: Auth, Profil, Arac, Randevu, IsEmri, ServisGecmisi, Rapor, ...
├── controller/                  JavaFX controller'ları (AnaEkranController abstract)
├── factory/                     Factory: KullaniciFactory
├── state/                       State: IsEmriDurumu (abstract) ve 6 durum
├── observer/                    Observer: IsEmriGozlemcisi ve 3 gözlemci
├── builder/                     Builder: IsEmriBuilder
├── strategy/                    Strategy: ücret hesaplama stratejileri
├── exception/                   IsKuraliException, YetkisizErisimException, ...
└── util/                        Singleton'lar (DatabaseConnection, SessionManager), doğrulama, ekran yönetimi
src/main/resources/com/aracservis/
├── db/schema.sql                Veritabanı şeması
├── view/*.fxml                  Ekranlar
└── css/style.css                Görünüm
docs/                            UML diyagramları, desen açıklamaları, sunum hazırlığı
```

## UML Diyagramları

Tüm diyagramlar ve açıklamaları: **[docs/UML_DIYAGRAMLARI.md](docs/UML_DIYAGRAMLARI.md)**
(kaynaklar: `docs/diyagramlar/*.puml`)

| Diyagram | Dosya |
|---|---|
| Use-Case | [use_case.png](docs/diyagramlar/png/use_case.png) |
| ER | [er_diyagrami.png](docs/diyagramlar/png/er_diyagrami.png) |
| Class 1: `Kullanici` ve `BaseDao<T>` abstract class'ları, Factory, Singleton | [class_kullanici_ve_veri.png](docs/diyagramlar/png/class_kullanici_ve_veri.png) |
| Class 2: İş emri; State, Observer, Builder, Strategy | [class_is_emri_desenleri.png](docs/diyagramlar/png/class_is_emri_desenleri.png) |
| Sequence 1: Personel iş emrini tamamlar | [sequence_is_emri_tamamla.png](docs/diyagramlar/png/sequence_is_emri_tamamla.png) |
| Sequence 2: Müşteri randevu oluşturur | [sequence_randevu_olustur.png](docs/diyagramlar/png/sequence_randevu_olustur.png) |

### Use-Case Diyagramı
![Use-Case](docs/diyagramlar/png/use_case.png)

### ER Diyagramı
![ER](docs/diyagramlar/png/er_diyagrami.png)

## Tasarım Desenleri

Ayrıntılı açıklama (amaç, sınıflar, ilişkiler, desen olmasaydı ne olurdu):
**[docs/TASARIM_DESENLERI.md](docs/TASARIM_DESENLERI.md)**

| Desen | Sınıflar | Kullanım amacı |
|---|---|---|
| **Singleton** | `DatabaseConnection`, `SessionManager` | Tek veritabanı bağlantısı; tek oturum ve merkezi yetki kontrolü |
| **Factory** | `KullaniciFactory` | Rol bilgisinden doğru `Kullanici` alt sınıfını (`Musteri`, `ServisPersoneli`, `Yonetici`) üretmek |
| **State** | `IsEmriDurumu` → 6 durum; bağlam `IsEmri` | İş emri geçişlerini durum sınıflarında denetlemek; geçersiz geçişleri engellemek |
| **Observer** | `IsEmriGozlemcisi` → `MusteriBildirimGozlemcisi`, `ServisGecmisiGozlemcisi`, `RandevuDurumGozlemcisi` | Durum değişince bildirim, servis geçmişi ve randevu güncellemesi |
| **Builder** *(ekip seçimi)* | `IsEmriBuilder` | Çok parçalı iş emrini adım adım kurmak ve tek noktada doğrulamak |
| **Strategy** *(ekip seçimi)* | `UcretHesaplamaStratejisi` → Standart, Garanti Kapsamı, Sadık Müşteri | Servis ücretini seçilen yöntemle hesaplamak |

**Abstract class'lar:** `Kullanici`, `BaseDao<T>`, `IsEmriDurumu`, `AnaEkranController`.

```
İş emri durum akışı (State):
Bekliyor ──İşleme Al──► İşleme Alındı ──Başlat──► Bakım/Onarım Devam Ediyor ──Tamamla──► Tamamlandı ──Teslim Et──► Teslim Edildi
   │                          │
   └──────────İptal───────────┴──────────────► İptal Edildi
```

## İş Kuralları

- Plaka Türk plaka biçiminde olmalı (il kodu 01–81) ve benzersizdir; kilometre azaltılamaz; model yılı 1950 ile gelecek yıl arasındadır.
- Randevular Pazartesi–Cumartesi, 09:00–17:00 arasında, saat başlarında ve en fazla 60 gün sonrasına alınabilir; geçmişe randevu alınamaz.
- Aynı saat diliminde en fazla 3 aktif randevu olabilir (atölye kapasitesi). Bir aracın aynı gün içinde birden fazla aktif randevusu olamaz.
- Müşteri, randevusunu en geç 2 saat öncesine kadar ve iş emri açılmamışsa iptal edebilir.
- Yalnızca "Onay Bekliyor" durumundaki randevu onaylanabilir; iptal edilmiş veya tamamlanmış randevu güncellenemez.
- İş emri yalnızca onaylanmış randevu için ve randevu başına bir kez oluşturulabilir; iş emri açılmış randevu doğrudan iptal edilemez.
- İş emri durum geçişleri State deseniyle denetlenir; bakım/onarım başlamış veya tamamlanmış iş emri iptal edilemez, tamamlanmamış iş emri teslim edilemez.
- İş emri tamamlanırken ücret hesaplanır, servis geçmişine kayıt eklenir, randevu "Tamamlandı" olur ve müşteriye bildirim gider. Bu işlemler tek bir veritabanı işleminde (transaction) yapılır.
- Randevusu bulunan araç ve randevuda kullanılmış servis türü silinemez (geçmiş korunur); servis türü ve personel pasif yapılabilir.
- E-posta adresleri ve servis türü adları benzersizdir; pasif hesaplar giriş yapamaz; şifreler salt + SHA-256 ile saklanır.

## Kurulum, Yapılandırma ve Çalıştırma

**Gereksinimler:** JDK 17 veya üstü ve Maven (IntelliJ IDEA ile birlikte gelir). Veritabanı için
ayrıca bir kurulum gerekmez.

```bash
git clone https://github.com/murathanaydin/arac-servis-bakim-yonetim-sistemi.git
cd arac-servis-bakim-yonetim-sistemi
mvn clean javafx:run
```

**IntelliJ IDEA ile:** `File → Open` ile `pom.xml` dosyasını açın. Maven bağımlılıkları indirildikten
sonra `src/main/java/com/aracservis/MainApp.java` dosyasına sağ tıklayıp **Run** deyin.

**Veritabanı yapılandırması:**
- Uygulama ilk açılışta çalışma klasöründe `aracservis.db` dosyasını ve
  `src/main/resources/com/aracservis/db/schema.sql` içindeki tabloları otomatik oluşturur.
- Tablolar `CREATE TABLE IF NOT EXISTS` ile oluşturulduğu için veriler uygulama kapatılıp açıldığında korunur.
  Eski sürümlerle oluşturulmuş veritabanlarına eksik sütunlar açılışta otomatik eklenir.
- Her rol için hiç kullanıcı yoksa aşağıdaki demo hesaplar ve örnek servis türleri eklenir.
- Veritabanını sıfırlamak için uygulama kapalıyken `aracservis.db` dosyasını silmeniz yeterlidir.
- Veritabanı dosya yolu `util/DatabaseConnection.java` içindeki `DB_URL` sabitinden değiştirilebilir.

### Demo hesaplar

| Rol | E-posta | Şifre |
|---|---|---|
| Yönetici | admin@aracservis.com | admin123 |
| Servis Personeli | personel@aracservis.com | personel123 |
| Müşteri | musteri@aracservis.com | musteri123 |

## Dokümantasyon

| Belge | İçerik |
|---|---|
| [docs/UML_DIYAGRAMLARI.md](docs/UML_DIYAGRAMLARI.md) | Use-Case, ER, 2 Class ve 2 Sequence diyagramı |
| [docs/TASARIM_DESENLERI.md](docs/TASARIM_DESENLERI.md) | 6 desen ve 4 abstract class'ın açıklaması |
| [docs/SUNUM_HAZIRLIK.md](docs/SUNUM_HAZIRLIK.md) | Demo akışı ve olası sorular |

## Ekip Üyeleri

| Ad Soyad | GitHub Profili | Sorumluluk |
|---|---|---|
| Murathan Aydın | [github.com/murathanaydin](https://github.com/murathanaydin) | Projenin tamamı: analiz, veritabanı, tasarım desenleri, arayüz, dokümantasyon |
