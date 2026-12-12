# Tasarım Desenleri ve Abstract Class Açıklamaları

Bu belge, projede kullanılan **6 tasarım deseninin** amacını, hangi sınıflarda uygulandığını,
sınıflar arasındaki ilişkileri ve desen kullanılmasaydı ortaya çıkacak tasarım sorununu açıklar.
Ayrıca projedeki **4 abstract class** anlatılır.

| # | Desen | Tür | Puanlama maddesi | Ana sınıflar |
|---|---|---|---|---|
| 1 | Singleton | Zorunlu | Singleton | `DatabaseConnection`, `SessionManager` |
| 2 | Factory | Zorunlu | Factory / Abstract Factory | `KullaniciFactory` |
| 3 | Observer | Zorunlu | Observer | `IsEmriGozlemcisi` + 3 gözlemci, konu: `IsEmri` |
| 4 | State | Zorunlu | State | `IsEmriDurumu` + 6 durum, bağlam: `IsEmri` |
| 5 | Builder | Ekip seçimi 1 | Ek desen 1 | `IsEmriBuilder` |
| 6 | Strategy | Ekip seçimi 2 | Ek desen 2 | `UcretHesaplamaStratejisi` + 3 strateji |

Ekip seçimi desenler (Builder ve Strategy), proje başında iş emri sürecinin ihtiyaçlarına göre
belirlenmiştir: iş emri çok parçalı bir nesne olduğu için **Builder**, servis ücreti farklı
kurallarla hesaplandığı için **Strategy** seçilmiştir.

Sınıf ilişkileri için bkz. [Class Diyagramı 1](diyagramlar/png/class_kullanici_ve_veri.png)
ve [Class Diyagramı 2](diyagramlar/png/class_is_emri_desenleri.png). Desenlerin birlikte çalıştığı
akış için bkz. [Sequence Diyagramı 1](diyagramlar/png/sequence_is_emri_tamamla.png).

---

## 1. Singleton

**Amaç:** Bir sınıftan uygulama boyunca yalnızca tek bir nesne oluşturulmasını ve bu nesneye
her yerden aynı yoldan erişilmesini sağlamak.

**Uygulandığı sınıflar**

| Sınıf | Tek örnek olarak tuttuğu şey |
|---|---|
| `util/DatabaseConnection` | SQLite veritabanı bağlantısı |
| `util/SessionManager` | Giriş yapan kullanıcı (oturum) ve yetki kontrolü |

**Nasıl uygulandı:** Kurucu metot `private`, tek örnek `private static` alanda, erişim
`public static synchronized getInstance()` ile.

```java
public final class DatabaseConnection {
    private static DatabaseConnection instance;
    private DatabaseConnection() { connect(); }
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) instance = new DatabaseConnection();
        return instance;
    }
}
```

**İlişkiler:** Tüm DAO'lar `BaseDao.baglanti()` üzerinden `DatabaseConnection.getInstance()`'ı
kullanır. Tüm servisler ve ana ekran controller'ları yetki kontrolü için `SessionManager.getInstance()`'ı kullanır.

**Desen olmasaydı:** Her DAO kendi bağlantısını açardı. Aynı SQLite dosyasına çok sayıda bağlantı
açılır, "database is locked" hataları ve kaynak israfı oluşurdu. Bağlantı ayarları (URL, yabancı
anahtar desteği) birçok yerde tekrarlanırdı. Oturum için ise giriş yapan kullanıcı nesnesini her
ekrana parametre olarak taşımak gerekirdi ve yetki kontrolü dağınık olurdu.

---

## 2. Factory

**Amaç:** Nesne oluşturma işini kapsüllemek. İstemci kod somut sınıfları bilmeden "şu role uygun
bir kullanıcı ver" der, doğru alt sınıfı fabrika üretir.

**Uygulandığı sınıflar:** `factory/KullaniciFactory`. Ürettiği nesneler `Kullanici` soyut sınıfının
alt sınıfları olan `Musteri`, `ServisPersoneli` ve `Yonetici`.

```java
private static final Map<Rol, Supplier<? extends Kullanici>> OLUSTURUCULAR = new EnumMap<>(Rol.class);
static {
    OLUSTURUCULAR.put(Rol.MUSTERI,  Musteri::new);
    OLUSTURUCULAR.put(Rol.PERSONEL, ServisPersoneli::new);
    OLUSTURUCULAR.put(Rol.YONETICI, Yonetici::new);
}
public static Kullanici olustur(Rol rol) { return OLUSTURUCULAR.get(rol).get(); }
```

Rol ile oluşturucu arasındaki eşleşme bir kayıt tablosunda (`EnumMap`) tutulur. Bu yüzden
fabrikada if-else ya da switch zinciri yoktur.

**Kullanıldığı üç yer**
1. `KullaniciDao.mapRow()`: veritabanından okunan satırdaki rol metninden doğru nesneyi üretir.
2. `AuthService.musteriKaydet()`: müşterinin kendi kaydında `Musteri` üretir.
3. `KullaniciYonetimService.yeniKullaniciKaydet(rol, …)`: personelin müşteri, yöneticinin
   personel eklemesi aynı metottan geçer, hangi sınıfın oluşacağına rol karar verir.

**Desen olmasaydı:** DAO'da, kayıt serviste ve personel ekleme ekranında
`if (rol.equals("MUSTERI")) new Musteri(); else if …` kodu tekrar tekrar yazılırdı. Yeni bir rol
eklendiğinde bu kodların hepsinin bulunup değiştirilmesi gerekirdi.

---

## 3. State

**Amaç:** Bir nesnenin davranışının, bulunduğu duruma göre değişmesini sağlamak. Her durum ayrı
bir sınıftır ve yalnızca kendisinden mümkün olan geçişleri tanımlar.

**Uygulandığı sınıflar**

| Rol | Sınıf |
|---|---|
| Soyut durum | `state/IsEmriDurumu` (abstract class) |
| Somut durumlar | `BekliyorDurumu`, `IslemeAlindiDurumu`, `DevamEdiyorDurumu`, `TamamlandiDurumu`, `TeslimEdildiDurumu`, `IptalEdildiDurumu` |
| Bağlam (context) | `model/IsEmri` |

**Durum akışı**

```
Bekliyor ──İşleme Al──► İşleme Alındı ──Başlat──► Bakım/Onarım Devam Ediyor ──Tamamla──► Tamamlandı ──Teslim Et──► Teslim Edildi
   │                          │
   └──────────İptal───────────┴──────────────► İptal Edildi
```

**Nasıl uygulandı**
- `IsEmriDurumu`, tüm geçiş metotlarını (`islemeAl`, `bakimaBasla`, `tamamla`, `teslimEt`, `iptalEt`)
  varsayılan olarak **"bu durumda yapılamaz"** hatası (`GecersizDurumGecisiException`) fırlatacak şekilde tanımlar.
- Her somut durum yalnızca **geçerli olan** geçişleri override eder. Örneğin `BekliyorDurumu` yalnızca
  `islemeAl` ve `iptalEt` metotlarını override eder.
- `IsEmri` geçişi kendisi yapmaz, o anki durum nesnesine devreder:

```java
public class IsEmri {
    private IsEmriDurumu durum = new BekliyorDurumu();
    public void islemeAl() { durum.islemeAl(this); }   // karar durum nesnesinde
    public void durumuDegistir(IsEmriDurumu yeni) { ... }
}
public class BekliyorDurumu extends IsEmriDurumu {
    @Override public void islemeAl(IsEmri ie) { ie.durumuDegistir(new IslemeAlindiDurumu()); }
    @Override public void iptalEt(IsEmri ie)  { ie.durumuDegistir(new IptalEdildiDurumu()); }
}
```

- Arayüz de durumdan beslenir: `IsEmriYonetimController`, butonları `durum.izinliIslemler()`
  sonucuna göre gösterir. "Bekliyor" durumunda yalnızca **İşleme Al / İptal**, "Devam Ediyor"
  durumunda yalnızca **Tamamla** görünür.
- Veritabanında yalnızca durum kodu (`durum` sütunu) saklanır. Okurken `IsEmriDurumu.koddan(kod)`
  ilgili durum nesnesini üretir.

**Desen olmasaydı:** `IsEmri` ve servisin her metodunda
`if (durum == BEKLIYOR) … else if (durum == ISLEME_ALINDI) … else if …` zincirleri olurdu.
Kurallar dağınık olur, yeni bir durum eklemek (ör. "Parça Bekleniyor") bütün zincirleri
değiştirmeyi gerektirir ve hatalı bir geçiş (ör. "Bekliyor → Teslim Edildi") kolayca gözden kaçardı.

---

## 4. Observer

**Amaç:** Bir nesnenin durumu değiştiğinde ona bağlı nesnelerin otomatik olarak bilgilendirilmesi.
Bunu yaparken konu (subject), gözlemcilerin ne yaptığını bilmez.

**Uygulandığı sınıflar**

| Rol | Sınıf | Tepki |
|---|---|---|
| Gözlemci arayüzü | `observer/IsEmriGozlemcisi` | `durumDegisti(isEmri, eskiDurum, yeniDurum)` |
| Somut gözlemci | `MusteriBildirimGozlemcisi` | Her değişiklikte araç sahibine bildirim kaydı oluşturur |
| Somut gözlemci | `ServisGecmisiGozlemcisi` | İş emri **Tamamlandı** olunca aracın servis geçmişine kayıt ekler |
| Somut gözlemci | `RandevuDurumGozlemcisi` | Tamamlanınca randevuyu "Tamamlandı", iptalde "İptal Edildi" yapar |
| Konu (subject) | `model/IsEmri` | `gozlemciEkle`, `gozlemciCikar`, `gozlemcileriBilgilendir` |

**Nasıl uygulandı:** `IsEmriService`, iş emrini yükledikten sonra üç gözlemciyi bağlar
(`gozlemcileriBagla`). Durum sınıfı `isEmri.durumuDegistir(yeni)` çağırdığında `IsEmri`, kayıtlı
gözlemcilerin hepsine haber verir:

```java
public void durumuDegistir(IsEmriDurumu yeniDurum) {
    IsEmriDurumu eski = this.durum;
    this.durum = yeniDurum;
    for (IsEmriGozlemcisi g : gozlemciler) g.durumDegisti(this, eski, yeniDurum);
}
```

Yönergedeki **"Servis tamamlandığında araç servis geçmişi güncellenmelidir"** kuralı
`ServisGecmisiGozlemcisi` ile karşılanır. Müşterinin **"iş emri ve servis işlemlerinin durumunu
takip edebilmesi"** ise `MusteriBildirimGozlemcisi` ile sağlanır.

Tüm bu işlemler `VeritabaniIslemi.calistir(...)` ile **tek transaction** içinde yürür. Herhangi bir
adım hata verirse hiçbiri kaydedilmez.

**Desen olmasaydı:** `IsEmri` veya `IsEmriService` bildirim, servis geçmişi ve randevu sınıflarını
doğrudan çağırırdı (sıkı bağlılık). Yeni bir tepki eklemek (ör. SMS veya e-posta gönderimi) her
seferinde iş emri kodunu değiştirmeyi gerektirirdi. Observer ile yalnızca yeni bir gözlemci sınıfı
yazılıp bağlanır.

---

## 5. Builder (ekip seçimi 1)

**Amaç:** Çok parçalı bir nesneyi adım adım, okunabilir şekilde kurmak ve geçerliliğini tek
noktada (`build()`) kontrol etmek.

**Uygulandığı sınıf:** `builder/IsEmriBuilder`, ürettiği nesne ise `IsEmri`.

```java
IsEmri ie = new IsEmriBuilder(randevu)
        .personel(ahmetUsta)
        .islem("Motor yağı değişimi")
        .islem("Yağ filtresi değişimi")
        .aciklama("Ses şikâyeti de kontrol edilecek")
        .tahminiMaliyet(1500.0)
        .build();   // eksik/hatalı alan varsa IsKuraliException
```

`build()` şu kontrolleri yapar: randevu var mı, aktif bir servis personeli atanmış mı, en az bir
(en fazla 20) işlem girilmiş mi, açıklama 500 karakteri aşıyor mu, tahmini maliyet girilmiş mi.
Yeni iş emri her zaman **Bekliyor** durumunda başlar ve gösterim bilgileri randevudan alınır.

**İlişkiler:** `IsEmriService.olustur()` iş emrini Builder ile kurar.
`IsEmriService.guncelle()` de aynı doğrulamaları yeniden kullanmak için Builder'dan yararlanır.

**Desen olmasaydı:** 8–10 parametreli bir kurucu (`new IsEmri(randevu, personel, islemler, null, 0, …)`)
ya da çok sayıda `set` çağrısı gerekirdi. Hangi parametrenin ne olduğu okunamaz, zorunlu bir alan
unutulursa yarım ve geçersiz bir iş emri oluşabilirdi.

---

## 6. Strategy (ekip seçimi 2)

**Amaç:** Bir işin (servis ücreti hesaplama) farklı yöntemlerini ayrı sınıflara koymak ve çalışma
anında birini seçebilmek.

**Uygulandığı sınıflar**

| Sınıf | Hesaplama (işçilik 1000 ₺, parça 500 ₺ için) |
|---|---|
| `strategy/UcretHesaplamaStratejisi` | Arayüz: `hesapla(iscilik, parca) : UcretHesabi` |
| `StandartUcretStratejisi` | (1000 + 500) + %20 KDV = **1.800 ₺** |
| `GarantiKapsamiStratejisi` | Parça ücretsiz: 1000 + %20 KDV = **1.200 ₺** |
| `SadikMusteriIndirimiStratejisi` | %10 indirim: 1350 + %20 KDV = **1.620 ₺** |
| `UcretHesabi` (record) | Hesap dökümü: işçilik, parça, indirim, KDV, toplam |

**Nasıl uygulandı:** Personel iş emrini tamamlarken ücretlendirme türünü seçer. Seçilen strateji
`IsEmri.tamamla(strateji, iscilik, parca)` metoduna verilir. İş emri hangi formülün kullanıldığını
bilmez, yalnızca `strateji.hesapla(...)` der. Seçilen stratejinin kodu (`ucret_turu`) veritabanına
kaydedilir. Tamamlama penceresinde tutar, seçilen stratejiye göre canlı olarak önizlenir.

**Desen olmasaydı:** Servis içinde `if (tur.equals("GARANTI")) … else if (tur.equals("SADIK")) …`
zinciri olurdu ve her yeni kampanyada bu metot değiştirilmek zorunda kalırdı (açık/kapalı ilkesine
aykırı). Strategy ile yeni bir kampanya için yalnızca yeni bir sınıf yazılıp `UcretStratejileri`
listesine eklenir.

---

## Desenlerin birlikte çalışması: "İş emrini tamamla"

[Sequence Diyagramı 1](diyagramlar/png/sequence_is_emri_tamamla.png) tek bir kullanıcı işleminde
beş desenin nasıl birlikte çalıştığını gösterir:

1. **Singleton:** `SessionManager` personelin yetkisini kontrol eder, `DatabaseConnection` transaction'ı başlatır.
2. **Observer:** Servis, iş emrine üç gözlemciyi bağlar.
3. **Strategy:** `IsEmri.tamamla()` ücreti seçilen stratejiye hesaplatır.
4. **State:** Hesaplanan ücretle geçişe `DevamEdiyorDurumu.tamamla()` karar verir ve durumu
   `TamamlandiDurumu` yapar. Durum "Bekliyor" olsaydı `BekliyorDurumu` hata fırlatırdı.
5. **Observer:** Durum değişince servis geçmişi eklenir, randevu güncellenir, müşteriye bildirim gider.
6. Transaction onaylanır (COMMIT). Herhangi bir hata olursa hiçbir değişiklik kaydedilmez (ROLLBACK).

İş emrinin kendisi ise daha önce **Builder** ile oluşturulmuştur.

---

## Abstract Class'lar

| Abstract class | Alt sınıflar | Ortak davranış / özellik | Alt sınıfa bırakılan (abstract) kısım |
|---|---|---|---|
| `model/Kullanici` | `Musteri`, `ServisPersoneli`, `Yonetici` | id, ad, soyad, e-posta, telefon, şifre, aktiflik; **`yetkiliMi(yetki)`** (final) ile rol bazlı yetki kontrolü; `getAdSoyad()` | `getRol()`, `getYetkiler()`, `getAnaEkranFxml()` |
| `dao/BaseDao<T>` | `KullaniciDao`, `AracDao`, `ServisTuruDao`, `RandevuDao`, `IsEmriDao`, `ServisGecmisiDao`, `BildirimDao`, `RaporDao` | bağlantı alma, parametreli sorgu, `bulById`, `tumunuGetir`, `sil`, ekleme/güncelleme çalıştırma, SQL hata yönetimi | `getTabloAdi()`, `mapRow()`, `ekle()`, `guncelle()` |
| `state/IsEmriDurumu` | 6 durum sınıfı | Her geçişin varsayılan "yapılamaz" davranışı, `izinliIslemler()`, `koddan()` | `getKod()`, `getAd()`, `getSira()` |
| `controller/AnaEkranController` | `MusteriAnaController`, `PersonelAnaController`, `YoneticiAnaController` | Ekran açılırken yetki kontrolü, üst bar, menü seçimi, profil ve çıkış | `getGerekliYetki()`, `getKarsilamaMetni()` |

Yönergenin istediği "en az 2 abstract class" şartı `Kullanici` ve `BaseDao<T>` ile karşılanmıştır.
Bu ikisi [Class Diyagramı 1](diyagramlar/png/class_kullanici_ve_veri.png)'de gösterilmiştir.
`IsEmriDurumu` ise [Class Diyagramı 2](diyagramlar/png/class_is_emri_desenleri.png)'de yer alır.

**Kullanici olmasaydı:** Üç rol sınıfında aynı alanlar ve getter/setter'lar kopyalanırdı. Yetki
kontrolü için her yerde `if (rol == …)` yazılırdı. Şimdi `kullanici.yetkiliMi(Yetki.RANDEVU_YONET)`
çağrısı nesnenin gerçek türüne göre doğru sonucu verir (çok biçimlilik).

**BaseDao olmasaydı:** 8 DAO'nun her birinde aynı `try-with-resources`, parametre ayarlama,
`ResultSet` dolaşma ve hata yakalama kodu tekrarlanırdı.

---

## Desenlerin if-else ile taklit edilmediğinin gösterimi

| Desen | Kodda koşul zinciri yerine ne var? |
|---|---|
| Factory | `EnumMap<Rol, Supplier<Kullanici>>` kayıt tablosu |
| State | Her durum sınıfı yalnızca kendi geçerli geçişlerini override eder. `IsEmri` ve `IsEmriService` içinde durum kontrolü yapan if-else yoktur. |
| Observer | `IsEmri`, gözlemci listesini dolaşır, hangi sınıfların bağlı olduğunu bilmez |
| Strategy | `IsEmri.tamamla()` yalnızca `strateji.hesapla()` çağırır, tür kontrolü yoktur |
| Builder | Zorunlu alan kontrolleri tek yerde, `build()` içindedir |
