package com.aracservis.controller;

import com.aracservis.exception.VeriErisimException;
import com.aracservis.model.Arac;
import com.aracservis.model.Kullanici;
import com.aracservis.service.AracService;
import com.aracservis.service.KullaniciYonetimService;
import com.aracservis.util.FormYardimcisi;
import com.aracservis.util.MesajKutusu;
import com.aracservis.util.TabloYardimcisi;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

import java.util.List;

/**
 * Servis personelinin müşteri ve araç kayıtlarını listelediği, aradığı, oluşturduğu
 * ve güncellediği ekran. Arama ad, soyad, telefon, e-posta veya plaka ile yapılır.
 */
public class PersonelMusterilerController {

    @FXML private TextField aramaField;
    @FXML private Label sonucLabel;

    @FXML private TableView<Kullanici> musteriTablosu;
    @FXML private TableColumn<Kullanici, String> adSoyadSutunu;
    @FXML private TableColumn<Kullanici, String> telefonSutunu;
    @FXML private TableColumn<Kullanici, String> emailSutunu;
    @FXML private Button musteriDuzenleButon;

    @FXML private Label seciliMusteriLabel;
    @FXML private TableView<Arac> aracTablosu;
    @FXML private TableColumn<Arac, String> plakaSutunu;
    @FXML private TableColumn<Arac, String> markaModelSutunu;
    @FXML private TableColumn<Arac, Integer> yilSutunu;
    @FXML private TableColumn<Arac, String> kmSutunu;
    @FXML private Button aracEkleButon;
    @FXML private Button aracDuzenleButon;

    private final KullaniciYonetimService kullaniciService = new KullaniciYonetimService();
    private final AracService aracService = new AracService();

    @FXML
    private void initialize() {
        TabloYardimcisi.bagla(adSoyadSutunu, "adSoyad");
        TabloYardimcisi.bagla(telefonSutunu, "telefon");
        TabloYardimcisi.bagla(emailSutunu, "email");
        TabloYardimcisi.bagla(plakaSutunu, "plaka");
        TabloYardimcisi.bagla(markaModelSutunu, "markaModel");
        TabloYardimcisi.bagla(yilSutunu, "modelYili");
        TabloYardimcisi.bagla(kmSutunu, "kilometreMetni");
        TabloYardimcisi.ciftTiklama(musteriTablosu, m -> musteriFormu(m));
        TabloYardimcisi.ciftTiklama(aracTablosu, a -> aracFormu(a));

        musteriTablosu.getSelectionModel().selectedItemProperty()
                .addListener((o, eski, secili) -> musteriSecildi(secili));
        aracTablosu.getSelectionModel().selectedItemProperty()
                .addListener((o, eski, secili) -> aracDuzenleButon.setDisable(secili == null));

        ara();
    }

    // ---------- Arama ----------

    @FXML
    private void ara() {
        try {
            List<Kullanici> sonuc = kullaniciService.musteriAra(aramaField.getText());
            musteriTablosu.setItems(FXCollections.observableArrayList(sonuc));
            sonucLabel.setText(sonuc.size() + " müşteri");
            if (sonuc.size() == 1) {
                musteriTablosu.getSelectionModel().selectFirst();
            }
        } catch (VeriErisimException e) {
            MesajKutusu.hata(e.getMessage());
        }
    }

    @FXML
    private void aramayiTemizle() {
        aramaField.clear();
        ara();
    }

    private void musteriSecildi(Kullanici musteri) {
        musteriDuzenleButon.setDisable(musteri == null);
        aracEkleButon.setDisable(musteri == null);
        aracDuzenleButon.setDisable(true);
        if (musteri == null) {
            seciliMusteriLabel.setText("Araçlarını görmek için soldan bir müşteri seçin.");
            aracTablosu.getItems().clear();
            return;
        }
        seciliMusteriLabel.setText(musteri.getAdSoyad() + " – " + musteri.getTelefon());
        araclariYukle(musteri);
    }

    private void araclariYukle(Kullanici musteri) {
        aracTablosu.setItems(FXCollections.observableArrayList(aracService.musterininAraclari(musteri.getId())));
    }

    // ---------- Müşteri kayıt / güncelleme ----------

    @FXML
    private void yeniMusteri() {
        musteriFormu(null);
    }

    @FXML
    private void musteriDuzenle() {
        Kullanici secili = musteriTablosu.getSelectionModel().getSelectedItem();
        if (secili != null) {
            musteriFormu(secili);
        }
    }

    private void musteriFormu(Kullanici mevcut) {
        TextField ad = new TextField(mevcut == null ? "" : mevcut.getAd());
        TextField soyad = new TextField(mevcut == null ? "" : mevcut.getSoyad());
        TextField email = new TextField(mevcut == null ? "" : mevcut.getEmail());
        TextField telefon = new TextField(mevcut == null ? "" : mevcut.getTelefon());
        telefon.setPromptText("05XX XXX XX XX");
        PasswordField sifre = new PasswordField();
        sifre.setPromptText("En az 6 karakter");

        GridPane form = FormYardimcisi.formIzgarasi();
        FormYardimcisi.satirEkle(form, "Ad *", ad);
        FormYardimcisi.satirEkle(form, "Soyad *", soyad);
        FormYardimcisi.satirEkle(form, "E-posta *", email);
        FormYardimcisi.satirEkle(form, "Telefon *", telefon);
        if (mevcut == null) {
            FormYardimcisi.satirEkle(form, "Geçici şifre *", sifre);
        }

        Kullanici[] sonuc = new Kullanici[1];
        boolean kaydedildi = FormYardimcisi.formPenceresi(
                mevcut == null ? "Yeni Müşteri Kaydı" : "Müşteri Bilgilerini Düzenle", form,
                "Kaydet", () -> sonuc[0] = mevcut == null
                        ? kullaniciService.musteriEkle(ad.getText(), soyad.getText(), email.getText(),
                        telefon.getText(), sifre.getText())
                        : kullaniciService.musteriGuncelle(mevcut.getId(), ad.getText(), soyad.getText(),
                        email.getText(), telefon.getText()));

        if (kaydedildi) {
            aramaField.setText(sonuc[0].getEmail());
            ara();
            if (mevcut == null) {
                MesajKutusu.bilgi(sonuc[0].getAdSoyad() + " için müşteri hesabı oluşturuldu.\n"
                        + "Müşteri e-posta adresi ve verdiğiniz geçici şifreyle giriş yapıp şifresini değiştirebilir.");
            }
        }
    }

    // ---------- Araç kayıt / güncelleme ----------

    @FXML
    private void aracEkle() {
        if (musteriTablosu.getSelectionModel().getSelectedItem() != null) {
            aracFormu(null);
        }
    }

    @FXML
    private void aracDuzenle() {
        Arac secili = aracTablosu.getSelectionModel().getSelectedItem();
        if (secili != null) {
            aracFormu(secili);
        }
    }

    private void aracFormu(Arac mevcut) {
        Kullanici musteri = musteriTablosu.getSelectionModel().getSelectedItem();
        if (musteri == null) {
            return;
        }
        TextField plaka = new TextField(mevcut == null ? "" : mevcut.getPlaka());
        plaka.setPromptText("34 ABC 123");
        TextField marka = new TextField(mevcut == null ? "" : mevcut.getMarka());
        TextField model = new TextField(mevcut == null ? "" : mevcut.getModel());
        TextField yil = new TextField(mevcut == null ? "" : String.valueOf(mevcut.getModelYili()));
        TextField km = new TextField(mevcut == null ? "" : String.valueOf(mevcut.getKilometre()));

        GridPane form = FormYardimcisi.formIzgarasi();
        FormYardimcisi.satirEkle(form, "Müşteri", new Label(musteri.getAdSoyad()));
        FormYardimcisi.satirEkle(form, "Plaka *", plaka);
        FormYardimcisi.satirEkle(form, "Marka *", marka);
        FormYardimcisi.satirEkle(form, "Model *", model);
        FormYardimcisi.satirEkle(form, "Model yılı *", yil);
        FormYardimcisi.satirEkle(form, "Kilometre *", km);

        boolean kaydedildi = FormYardimcisi.formPenceresi(
                mevcut == null ? "Müşteriye Araç Ekle" : "Araç Bilgilerini Güncelle", form, "Kaydet", () -> {
                    if (mevcut == null) {
                        aracService.aracEkle(musteri.getId(), plaka.getText(), marka.getText(),
                                model.getText(), yil.getText(), km.getText());
                    } else {
                        aracService.aracGuncelle(mevcut.getId(), plaka.getText(), marka.getText(),
                                model.getText(), yil.getText(), km.getText());
                    }
                });
        if (kaydedildi) {
            araclariYukle(musteri);
        }
    }
}
