# Sunum Hazırlığı

Yönergeye göre sunumda uygulama çalıştırılarak **kullanıcı arayüzü, işlevler, kod yapısı,
veritabanı ilişkileri ve tasarım desenleri** anlatılır, ardından sorular sorulur.
Bu belge yaklaşık 10 dakikalık bir demo akışı ile olası soruları ve cevaplarını içerir.

## Sunumdan önce

- [ ] `aracservis.db` dosyasını silip uygulamayı bir kez aç. Temiz veritabanı ve demo hesaplar oluşur.
- [ ] Müşteri hesabıyla **yarın için** bir randevu al ki onay ve iş emri akışı canlı gösterilebilsin.
- [ ] IntelliJ'de şu dosyaları sekme olarak açık tut: `IsEmriDurumu`, `BekliyorDurumu`, `IsEmri`,
      `IsEmriGozlemcisi`, `ServisGecmisiGozlemcisi`, `IsEmriBuilder`, `UcretHesaplamaStratejisi`,
      `KullaniciFactory`, `DatabaseConnection`, `Kullanici`, `BaseDao`.
- [ ] `docs/diyagramlar/png/` klasörünü ayrı bir pencerede aç.
- [ ] GitHub deposu güncel mi? (son commit push edildi mi?)

## Demo akışı (yaklaşık 10 dakika)

| Süre | Ne gösterilir | Hangi gereksinim / desen |
|---|---|---|
| 1 dk | Proje amacı, 3 rol, katmanlı mimari (Controller → Service → DAO → SQLite) | Kapsam, mimari |
| 1 dk | **Müşteri:** kayıt ol (hatalı e-posta uyarısı), giriş, Araçlarım (hatalı plaka uyarısı, araç ekle) | CRUD, doğrulama, rol |
| 1 dk | **Müşteri:** Randevularım. Takvimde Pazar ve geçmiş günler kapalı, aynı gün ikinci randevu engelleniyor. | İş kuralları |
| 1 dk | **Personel:** Müşteriler ve Araçlar (plakayla arama), Randevular (filtre, **Onayla**) | Personel işlemleri |
| 2 dk | **Personel:** İş Emri Oluştur (**Builder**) → İş Emirleri: butonlar duruma göre değişiyor (**State**) → İşleme Al → Başlat → Tamamla: stratejiyi değiştirince tutar değişiyor (**Strategy**) → Teslim Et | State, Builder, Strategy |
| 1 dk | **Müşteri:** İş Emri Takibi'nde bildirimler, Servis Geçmişi'nde otomatik kayıt (**Observer**) | Observer |
| 1 dk | **Yönetici:** Servis Personeli (pasif yap), Servis Türleri, Özet Bilgiler | Yönetici işlemleri |
| 2 dk | Kod: `KullaniciFactory`, `DatabaseConnection`, `IsEmriDurumu` + `BekliyorDurumu`, `IsEmri.durumuDegistir`, Class ve Sequence diyagramları | Desen doğrulaması |

> **Kapanış cümlesi önerisi:** "Uygulamayı kapatıp açıyorum, veriler duruyor. Veriler SQLite
> ilişkisel veritabanında kalıcı olarak tutuluyor."

---

## Olası sorular ve cevaplar

### Genel / mimari

**1. Projenin mimarisi nedir?**
Katmanlı mimari: **Controller** (JavaFX ekranları) → **Service** (iş kuralları ve yetki kontrolü)
→ **DAO** (SQL) → **SQLite**. Controller'da SQL yok, DAO'da iş kuralı yok. Desen sınıfları ayrı
paketlerde: `state`, `observer`, `builder`, `strategy`, `factory`.

**2. Neden SQLite?**
İlişkisel bir veritabanı (tablolar, PK/FK, UNIQUE, CHECK kısıtları). Ayrı bir sunucu kurulumu
gerektirmez, veriler `aracservis.db` dosyasında kalıcı tutulur. Yabancı anahtar kontrolü
`PRAGMA foreign_keys = ON` ile açılır.

**3. Rol bazlı yetkilendirme nasıl yapılıyor?**
İki katmanda. (1) Ekran: `AnaEkranController.initialize()` ekran açılırken
`SessionManager.yetkiGerektir(...)` çağırır, yetkisi olmayan kullanıcı giriş ekranına döner.
(2) Servis: her servis metodu da yetki kontrolü yapar, yani menü gizlenmese bile işlem yapılamaz.
Müşterinin yalnızca kendi kayıtlarına erişmesi `kayitErisimKontrol(sahipId, …)` ile sağlanır.
Hangi rolün hangi yetkiye sahip olduğunu `Musteri`, `ServisPersoneli` ve `Yonetici` sınıfları
kendi `getYetkiler()` metotlarıyla belirler.

**4. Şifreler nasıl saklanıyor?**
Açık metin olarak saklanmıyor. Her şifre için rastgele bir salt üretilip SHA-256 ile özetleniyor
(`PasswordUtil`). Giriş sırasında aynı işlem tekrarlanıp karşılaştırılıyor.

**5. Bir işlem yarıda hata verirse ne olur?**
İş emri işlemleri `VeritabaniIslemi.calistir()` ile tek transaction içinde yürür. Örneğin
tamamlamada iş emri güncellemesi, servis geçmişi, randevu güncellemesi ve bildirim birlikte
kaydedilir. Biri hata verirse ROLLBACK yapılır ve hiçbiri kaydedilmez.

### Singleton

**6. Singleton'ı nerede, neden kullandınız?**
`DatabaseConnection`: tüm DAO'lar aynı bağlantıyı kullansın, SQLite'ta "database is locked"
hatası ve kaynak israfı olmasın diye. `SessionManager`: giriş yapan kullanıcı her ekranda gerekli,
tek bir oturum nesnesi olsun ve yetki kontrolü tek yerden yapılsın diye.

**7. Singleton'ı ne garanti ediyor?**
`private` kurucu (dışarıdan `new` yapılamaz), `static` tek örnek alanı ve `synchronized getInstance()`
(iki iş parçacığı aynı anda iki örnek oluşturamaz).

### Factory

**8. Factory hangi problemi çözüyor?**
Veritabanında kullanıcının rolü sadece bir metin (`"PERSONEL"`). Bu metinden doğru alt sınıfın
(`ServisPersoneli`) nesnesi üretilmeli. Fabrika olmasaydı bu if-else, DAO'da, kayıt serviste ve
personel ekleme serviste tekrar tekrar yazılırdı.

**9. Factory'de de bir eşleştirme var, bu if-else ile aynı şey değil mi?**
Hayır. Eşleşme bir `EnumMap<Rol, Supplier>` kayıt tablosunda tutuluyor, koşul zinciri yok.
Daha önemlisi, oluşturma bilgisi **tek bir yerde**. İstemciler (`KullaniciDao`, `AuthService`,
`KullaniciYonetimService`) somut sınıfları bilmiyor. Yeni bir rol eklemek tek satırlık bir kayıt.

### State

**10. State desenini anlatır mısınız?**
İş emrinin 6 durumu var ve her biri ayrı bir sınıf. Soyut `IsEmriDurumu` her geçişi varsayılan
olarak "yapılamaz" hatasıyla tanımlar. Her durum yalnızca kendisinden mümkün olan geçişi override
eder. `IsEmri`, `islemeAl()` çağrıldığında kararı kendisi vermez, `durum.islemeAl(this)` ile o anki
duruma devreder.

**11. "Bekliyor" durumundaki iş emrini teslim etmeye çalışırsam ne olur?**
`BekliyorDurumu` `teslimEt()` metodunu override etmediği için soyut sınıftaki varsayılan çalışır ve
`GecersizDurumGecisiException` fırlatılır: *"Bekliyor durumundaki iş emri teslim edilemez."*
Arayüz bu butonu zaten göstermez, çünkü butonlar `durum.izinliIslemler()` ile belirlenir. Servis
doğrudan çağrılsa bile işlem engellenir.

**12. Yeni bir durum eklemek isteseniz (ör. "Parça Bekleniyor") ne yapardınız?**
`IsEmriDurumu`'ndan türeyen yeni bir sınıf yazar, geçerli geçişlerini override ederdim. Ardından
`DevamEdiyorDurumu` içinde o duruma geçişi ekler ve `koddan()` kayıt tablosuna bir satır eklerdim.
`IsEmri` ve `IsEmriService` değişmez.

**13. Durum veritabanında nasıl saklanıyor?**
`durum` sütununda kod olarak (`"DEVAM_EDIYOR"`). Okurken `IsEmriDurumu.koddan(kod)` ilgili durum
nesnesini oluşturur. Bu sırada gözlemciler tetiklenmez (`setDurum`), çünkü bu bir geçiş değil, yükleme.

### Observer

**14. Observer'ı anlatır mısınız?**
`IsEmri` konu (subject), `IsEmriGozlemcisi` arayüzü gözlemci. Üç gözlemci var: müşteriye bildirim,
servis geçmişine kayıt ve randevu durumunu güncelleme. Durum değişince `IsEmri` gözlemci listesini
dolaşıp hepsine `durumDegisti(...)` der. Gözlemcilerin ne yaptığını bilmez.

**15. Observer olmasaydı ne olurdu?**
`IsEmri` veya servis; bildirim, servis geçmişi ve randevu DAO'larını doğrudan çağırırdı (sıkı
bağlılık). SMS bildirimi eklemek istesek iş emri kodunu değiştirmemiz gerekirdi. Şimdi yeni bir
gözlemci sınıfı yazıp bağlamak yeterli.

**16. Gözlemcilerin içinde `instanceof TamamlandiDurumu` kontrolü var, bu State'i bozmuyor mu?**
Hayır. Durum geçişine karar veren State sınıfları. Gözlemci yalnızca **ilgilendiği olayı**
filtreliyor: servis geçmişi gözlemcisi sadece tamamlanma olayıyla ilgilenir. Bu, gözlemcinin
kendi sorumluluğu ve iş emrinin davranışını değiştirmiyor.

**17. "Servis tamamlandığında araç servis geçmişi güncellenmeli" kuralını nasıl sağladınız?**
`ServisGecmisiGozlemcisi` ile. İş emri `TamamlandiDurumu`'na geçtiği anda `servis_gecmisi`
tablosuna tarih, kilometre, yapılan işlemler ve ücret yazılıyor. `is_emri_id UNIQUE` olduğu için
aynı iş emri iki kez yazılamıyor.

### Builder ve Strategy (ekip seçimi)

**18. Neden Builder seçtiniz?**
İş emri çok parçalı: randevu, personel, işlem listesi, açıklama, tahmini maliyet. Builder ile adım
adım ve okunabilir şekilde kuruluyor, tüm zorunlu alan kontrolleri `build()` içinde. Eksik bir
alanla yarım bir iş emri oluşamıyor.

**19. Neden Strategy seçtiniz?**
Servis ücreti duruma göre farklı hesaplanıyor: standart, garanti kapsamı (parça ücretsiz) ve sadık
müşteri indirimi. Her biri ayrı bir sınıf. Yeni bir kampanya için mevcut kodu değiştirmeden yeni
bir sınıf ekleniyor (açık/kapalı ilkesi).

**20. Strategy ile State birbirine benziyor, farkı ne?**
İkisinde de bağlam işi başka bir nesneye devrediyor. Farkları şunlar:
- **State'te** davranışı nesnenin kendi durumu belirler, durum nesneleri birbirine geçiş yapar
  (Bekliyor → İşleme Alındı).
- **Strategy'de** algoritmayı **dışarıdan istemci seçer** (personel ücretlendirme türünü seçiyor),
  stratejiler birbirinden habersiz ve birbirine geçmez.

### Abstract class

**21. Abstract class'larınız neler, neden abstract?**
`Kullanici`: ortak alanlar ve `yetkiliMi()` davranışı var, ama "kullanıcı" tek başına anlamsız,
her kullanıcı bir rol. `BaseDao<T>`: ortak CRUD altyapısı var, ama tablo adı ve satırın nesneye
dönüşümü tabloya özel. Ayrıca `IsEmriDurumu` (State'in soyut durumu) ve `AnaEkranController`
(3 rol ekranının ortak davranışı).

**22. Interface yerine neden abstract class?**
Çünkü ortak **durum** (alanlar: id, ad, e-posta…) ve ortak **gövdeli metotlar** (`yetkiliMi`,
`bulById`, `sorgula`) var. Interface bunları taşıyamaz. Strategy ve Observer'da ise ortak durum
olmadığı için interface kullandık.

### Veritabanı ve iş kuralları

**23. Tablolar arasındaki ilişkileri anlatın.**
Müşteri 1–N araç, araç 1–N randevu, servis türü 1–N randevu, randevu 1–0..1 iş emri
(`randevu_id UNIQUE`), personel 1–N iş emri, araç 1–N servis geçmişi, iş emri 1–0..1 servis
geçmişi, kullanıcı 1–N bildirim. Bkz. ER diyagramı.

**24. Çakışan veya kapasiteyi aşan randevu nasıl engelleniyor?**
`RandevuService.zamanVeKapasiteDogrula()` ile. Bir aracın aynı gün ikinci aktif randevusu olamaz
(`aracinGunlukAktifRandevusuVarMi`). Aynı saat diliminde en fazla 3 aktif randevu olabilir
(`saatDilimiDolulugu`). Ayrıca geçmiş tarih, Pazar ve çalışma saatleri dışı reddedilir. Takvimde
bu günler zaten seçilemez ve saat listesinde yalnızca boş saatler görünür.

**25. Müşteri başka bir müşterinin aracına randevu alabilir mi?**
Hayır. `AracService.aracGetir()` içindeki `SessionManager.kayitErisimKontrol()` aracın sahibini
kontrol eder ve `YetkisizErisimException` fırlatır. Arayüz atlansa bile servis katmanı engeller.

**26. Uygulama kapatılıp açılınca veriler neden kaybolmuyor?**
Veriler bellekte değil SQLite dosyasında. Açılışta `CREATE TABLE IF NOT EXISTS` mevcut tabloları
korur. Demo veriler de yalnızca ilgili tablo boşsa eklenir.

**27. Bu projeye yeni bir özellik eklemeniz istense (ör. SMS bildirimi) nereyi değiştirirdiniz?**
Yalnızca `IsEmriGozlemcisi`'ni uygulayan bir `SmsBildirimGozlemcisi` yazıp
`IsEmriService.gozlemcileriBagla()` içinde bağlardım. Durum ve ücret kodu değişmez.
