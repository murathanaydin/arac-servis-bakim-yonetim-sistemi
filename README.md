# Araç Servis ve Bakım Yönetim Sistemi

Kırklareli Üniversitesi Yazılım Mühendisliği – **Yazılım Mimarisi ve Tasarımı** dersi dönem projesi (PRJ-6).

Müşterilerin araçlarını kaydedip servis randevusu oluşturabildiği; servis personelinin müşteri, araç, randevu,
bakım/onarım ve iş emri süreçlerini, yöneticinin ise personel ve servis türlerini yönetebildiği bir masaüstü uygulaması.

> 🚧 Proje geliştirme aşamasındadır. Bu dosya her adımda güncellenmektedir.

## Kullanılan Teknolojiler

| Katman | Teknoloji |
|---|---|
| Dil | Java 17+ |
| Arayüz | JavaFX 21 (FXML + CSS) |
| Veritabanı | SQLite (ilişkisel, `aracservis.db` dosyası) |
| Veri erişimi | JDBC (DAO katmanı) |
| Derleme | Maven |

## Uygulama Mimarisi

Katmanlı mimari kullanılmıştır:

```
Controller (JavaFX ekranları)  →  Service (iş kuralları)  →  DAO (veri erişimi)  →  SQLite
```

| Paket | İçerik |
|---|---|
| `model` | Varlık sınıfları (`Kullanici` ve alt sınıfları, `Arac`, `Randevu`, `ServisTuru` ...) |
| `dao` | Veri erişim sınıfları (`BaseDao` ve tablo DAO'ları) |
| `service` | İş kuralları (`AuthService`, `ProfilService`, `AracService`, `RandevuService`, `KullaniciYonetimService`, `ServisTuruService`) |
| `controller` | JavaFX ekran kontrolcüleri |
| `factory` | Factory deseni (`KullaniciFactory`) |
| `state` | State deseni (iş emri durumları) |
| `observer` | Observer deseni (iş emri gözlemcileri) |
| `builder` | Builder deseni (`IsEmriBuilder`) |
| `strategy` | Strategy deseni (ücret hesaplama) |
| `util` | Veritabanı bağlantısı, oturum, ekran yönetimi, doğrulama |
| `exception` | Uygulamaya özel hata türleri |

## Ekranlar

| Rol | Ekranlar |
|---|---|
| Müşteri | Profilim, Araçlarım, Randevularım, Servis Geçmişi, İş Emri Takibi (bildirimlerle) |
| Servis Personeli | Profilim, Müşteriler ve Araçlar (arama: ad/soyad/telefon/plaka), Randevular (filtre, onay, güncelleme, iptal, iş emri oluşturma), İş Emirleri (durum ilerletme, ücretlendirme), Servis Geçmişi |
| Yönetici | Profilim, Servis Personeli, Servis Türleri, Randevular, İş Emirleri ve Servis Geçmişi (salt okunur) |

## Kullanıcı Rolleri

| Rol | Yetkiler |
|---|---|
| Müşteri | Kayıt/giriş, profil, kendi araçları, randevu oluşturma/iptal, servis geçmişi, iş emri takibi |
| Servis Personeli | Müşteri ve araç yönetimi, randevu onay/iptal, iş emri oluşturma ve takibi, servis ücreti |
| Yönetici | Personel yönetimi, servis türleri, tüm randevu ve iş emirleri, özet bilgiler |

## İş Kuralları (özet)

- Plaka Türk plaka biçiminde olmalı (il kodu 01–81) ve sistemde benzersiz olmalıdır; kilometre azaltılamaz.
- Randevular Pazartesi–Cumartesi 09:00–17:00 arasında, saat başlarında ve en fazla 60 gün sonrasına alınabilir.
- Aynı saat diliminde en fazla 3 aktif randevu olabilir (atölye kapasitesi).
- Bir aracın aynı gün içinde birden fazla aktif randevusu olamaz.
- Müşteri randevusunu en geç 2 saat öncesine kadar ve iş emri açılmamışsa iptal edebilir.
- Randevusu/servis kaydı bulunan araç, geçmişin korunması için silinemez.
- Müşteriler yalnızca kendi profil, araç ve randevu kayıtlarına erişebilir.
- Yalnızca "Onay Bekliyor" durumundaki randevular onaylanabilir; iptal edilen/tamamlanan randevu güncellenemez.
- Personel silinmez, pasif yapılır; pasif hesaplar giriş yapamaz.
- Randevuda kullanılmış servis türü silinemez, pasif yapılabilir; pasif türler yeni randevularda görünmez.
- E-posta adresleri ve servis türü adları benzersizdir.
- İş emri yalnızca onaylanmış randevu için ve randevu başına bir kez oluşturulabilir; iş emri açılmış randevu doğrudan iptal edilemez.
- İş emri durum geçişleri State deseniyle denetlenir; bakım/onarım başlamış veya tamamlanmış iş emri iptal edilemez.
- İş emri tamamlanırken ücret hesaplanır, servis geçmişine kayıt eklenir ve randevu "Tamamlandı" olur (tek transaction).

## Tasarım Desenleri ve Abstract Class'lar

Projede **6 farklı tasarım deseni** kullanılmıştır (4 zorunlu + 2 ekip seçimi).

| Desen | Sınıflar | Hangi problemi çözüyor? |
|---|---|---|
| **Singleton** | `DatabaseConnection`, `SessionManager` | Uygulama boyunca tek veritabanı bağlantısı ve tek oturum nesnesi kullanılır. |
| **Factory** | `KullaniciFactory` | Rol bilgisinden (`MUSTERI`, `PERSONEL`, `YONETICI`) doğru `Kullanici` alt sınıfını üretir. Veritabanından okuma, müşteri kaydı ve personel ekleme aynı fabrikayı kullanır. |
| **State** | `IsEmriDurumu` (soyut) → `BekliyorDurumu`, `IslemeAlindiDurumu`, `DevamEdiyorDurumu`, `TamamlandiDurumu`, `TeslimEdildiDurumu`, `IptalEdildiDurumu`; bağlam: `IsEmri` | İş emrinin hangi işlemi yapabileceğine o anki durum nesnesi karar verir; geçersiz geçişler (ör. "Bekliyor → Teslim") durum sınıfında engellenir. Arayüzdeki işlem butonları da `izinliIslemler()` ile durumdan gelir. |
| **Observer** | `IsEmriGozlemcisi` → `MusteriBildirimGozlemcisi`, `ServisGecmisiGozlemcisi`, `RandevuDurumGozlemcisi`; konu: `IsEmri` | İş emri durumu değişince müşteriye bildirim gider, "Tamamlandı" olunca servis geçmişine kayıt eklenir, bağlı randevu güncellenir. `IsEmri` gözlemcilerin ne yaptığını bilmez. |
| **Builder** *(ekip seçimi 1)* | `IsEmriBuilder` | Çok parçalı iş emri (randevu, personel, işlem listesi, açıklama, tahmini maliyet) adım adım ve okunabilir şekilde kurulur; tüm zorunlu alan kontrolleri `build()` içindedir. |
| **Strategy** *(ekip seçimi 2)* | `UcretHesaplamaStratejisi` → `StandartUcretStratejisi`, `GarantiKapsamiStratejisi`, `SadikMusteriIndirimiStratejisi` | Tamamlanan işin ücreti seçilen stratejiyle hesaplanır (tam ücret / garanti: parça ücretsiz / sadık müşteri: %10 indirim). Yeni kampanya için yalnızca yeni sınıf eklenir. |

| Abstract Class | Alt sınıflar | Ortak davranış |
|---|---|---|
| `Kullanici` | `Musteri`, `ServisPersoneli`, `Yonetici` | Ortak kullanıcı alanları, `yetkiliMi()` ile rol bazlı yetki kontrolü, rolün ana ekranı |
| `BaseDao<T>` | `KullaniciDao`, `AracDao`, `ServisTuruDao`, `RandevuDao`, `IsEmriDao`, `ServisGecmisiDao`, `BildirimDao` | Bağlantı, parametreli sorgu, `bulById`, `tumunuGetir`, `sil`, hata yönetimi |
| `IsEmriDurumu` | 6 durum sınıfı | State deseninin soyut durumu: varsayılan olarak her geçiş geçersizdir |
| `AnaEkranController` | `MusteriAnaController`, `PersonelAnaController`, `YoneticiAnaController` | Ekran açılırken yetki kontrolü, menü, profil, çıkış |

### İş emri durum akışı

```
Bekliyor ──İşleme Al──► İşleme Alındı ──Başlat──► Bakım/Onarım Devam Ediyor ──Tamamla (ücret)──► Tamamlandı ──Teslim Et──► Teslim Edildi
   │                          │
   └─────────İptal────────────┴──────────────► İptal Edildi
```

## Kurulum ve Çalıştırma

**Gereksinimler:** JDK 17 veya üstü, Maven (IntelliJ IDEA ile birlikte gelir).

```bash
git clone https://github.com/murathanaydin/arac-servis-bakim-yonetim-sistemi.git
cd arac-servis-bakim-yonetim-sistemi
mvn clean javafx:run
```

IntelliJ IDEA'da: projeyi açın → `MainApp` sınıfına sağ tıklayın → **Run**.

Veritabanı için ayrıca kurulum gerekmez. Uygulama ilk açılışta proje klasöründe `aracservis.db` dosyasını
ve tabloları (`src/main/resources/com/aracservis/db/schema.sql`) otomatik oluşturur. Veritabanını sıfırlamak için
uygulama kapalıyken bu dosyayı silmeniz yeterlidir.

### Demo hesaplar

| Rol | E-posta | Şifre |
|---|---|---|
| Yönetici | admin@aracservis.com | admin123 |
| Servis Personeli | personel@aracservis.com | personel123 |
| Müşteri | musteri@aracservis.com | musteri123 |

## Ekip Üyeleri

| Ad Soyad | GitHub |
|---|---|
| Murathan Aydın | [@murathanaydin](https://github.com/murathanaydin) |
