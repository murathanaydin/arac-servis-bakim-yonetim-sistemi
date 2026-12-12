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
| `factory` | Factory deseni sınıfları |
| `util` | Veritabanı bağlantısı, oturum, ekran yönetimi, doğrulama |
| `exception` | Uygulamaya özel hata türleri |

## Ekranlar

| Rol | Ekranlar |
|---|---|
| Müşteri | Profilim, Araçlarım, Randevularım |
| Servis Personeli | Profilim, Müşteriler ve Araçlar (arama: ad/soyad/telefon/plaka), Randevular (filtre, onay, güncelleme, iptal) |
| Yönetici | Profilim, Servis Personeli, Servis Türleri, Randevular (salt okunur) |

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

## Tasarım Desenleri ve Abstract Class'lar

| Desen / Yapı | Sınıflar | Amaç |
|---|---|---|
| Singleton | `DatabaseConnection`, `SessionManager` | Tek veritabanı bağlantısı ve tek oturum nesnesi |
| Factory | `KullaniciFactory` | Rol bilgisinden doğru `Kullanici` alt sınıfını üretmek (veritabanından okuma, müşteri kaydı, personel ekleme) |
| Observer | *(Adım 5)* | İş emri durumu değiştiğinde ilgili bileşenleri bilgilendirmek |
| State | *(Adım 5)* | İş emri durum geçişlerini yönetmek |
| Strategy | *(planlandı)* | Servis ücreti hesaplama |
| Builder | *(planlandı)* | İş emri nesnesi oluşturma |
| Abstract Class 1 | `Kullanici` → `Musteri`, `ServisPersoneli`, `Yonetici` | Ortak kullanıcı özellikleri ve rol bazlı yetki davranışı |
| Abstract Class 2 | `BaseDao<T>` → `KullaniciDao`, `AracDao`, `ServisTuruDao`, `RandevuDao` | Tüm DAO'larda ortak CRUD işlemleri |
| Abstract Class 3 | `AnaEkranController` → rol ana ekranları | Ortak ana ekran davranışı ve ekran erişim kontrolü |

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
