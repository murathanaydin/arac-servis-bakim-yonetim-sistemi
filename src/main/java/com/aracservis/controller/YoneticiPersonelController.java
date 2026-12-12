package com.aracservis.controller;

import com.aracservis.exception.IsKuraliException;
import com.aracservis.exception.VeriErisimException;
import com.aracservis.exception.YetkisizErisimException;
import com.aracservis.model.Kullanici;
import com.aracservis.service.KullaniciYonetimService;
import com.aracservis.util.FormMesaji;
import com.aracservis.util.MesajKutusu;
import com.aracservis.util.TabloYardimcisi;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/** Yöneticinin servis personeli kayıtlarını oluşturduğu, güncellediği ve listelediği ekran. */
public class YoneticiPersonelController {

    @FXML private TableView<Kullanici> personelTablosu;
    @FXML private TableColumn<Kullanici, String> adSoyadSutunu;
    @FXML private TableColumn<Kullanici, String> emailSutunu;
    @FXML private TableColumn<Kullanici, String> telefonSutunu;
    @FXML private TableColumn<Kullanici, String> durumSutunu;
    @FXML private Label sayacLabel;

    @FXML private Label formBasligi;
    @FXML private TextField adField;
    @FXML private TextField soyadField;
    @FXML private TextField emailField;
    @FXML private TextField telefonField;
    @FXML private Label sifreEtiketi;
    @FXML private PasswordField sifreField;
    @FXML private CheckBox aktifKutusu;
    @FXML private Label formMesaj;

    private final KullaniciYonetimService service = new KullaniciYonetimService();
    private Kullanici secili;

    @FXML
    private void initialize() {
        TabloYardimcisi.bagla(adSoyadSutunu, "adSoyad");
        TabloYardimcisi.bagla(emailSutunu, "email");
        TabloYardimcisi.bagla(telefonSutunu, "telefon");
        TabloYardimcisi.bagla(durumSutunu, "durumMetni");
        TabloYardimcisi.rozetSutunu(durumSutunu, k -> k.isAktif() ? "rozet-aktif" : "rozet-pasif");

        personelTablosu.getSelectionModel().selectedItemProperty().addListener((o, e, k) -> {
            if (k != null) {
                duzenlemeModu(k);
            }
        });
        yeniPersonelModu();
        listeyiYenile();
    }

    @FXML
    private void kaydet() {
        try {
            if (secili == null) {
                Kullanici k = service.personelEkle(adField.getText(), soyadField.getText(), emailField.getText(),
                        telefonField.getText(), sifreField.getText(), aktifKutusu.isSelected());
                listeyiYenile();
                yeniPersonelModu();
                FormMesaji.basari(formMesaj, k.getAdSoyad() + " personel olarak eklendi.");
            } else {
                Kullanici k = service.personelGuncelle(secili.getId(), adField.getText(), soyadField.getText(),
                        emailField.getText(), telefonField.getText(), aktifKutusu.isSelected(), sifreField.getText());
                listeyiYenile();
                personelTablosu.getItems().stream().filter(p -> p.getId() == k.getId()).findFirst()
                        .ifPresent(p -> personelTablosu.getSelectionModel().select(p));
                FormMesaji.basari(formMesaj, "Personel bilgileri güncellendi"
                        + (k.isAktif() ? "." : ". Hesap pasif olduğu için personel giriş yapamaz."));
            }
        } catch (IsKuraliException | YetkisizErisimException | VeriErisimException e) {
            FormMesaji.hata(formMesaj, e.getMessage());
        } finally {
            sifreField.clear();
        }
    }

    @FXML
    private void yeniPersonelModu() {
        secili = null;
        personelTablosu.getSelectionModel().clearSelection();
        formBasligi.setText("Yeni Personel");
        adField.clear();
        soyadField.clear();
        emailField.clear();
        telefonField.clear();
        sifreField.clear();
        sifreEtiketi.setText("Şifre * (en az 6 karakter)");
        sifreField.setPromptText("");
        aktifKutusu.setSelected(true);
        FormMesaji.gizle(formMesaj);
    }

    private void duzenlemeModu(Kullanici k) {
        secili = k;
        formBasligi.setText("Personel Düzenle");
        adField.setText(k.getAd());
        soyadField.setText(k.getSoyad());
        emailField.setText(k.getEmail());
        telefonField.setText(k.getTelefon());
        sifreField.clear();
        sifreEtiketi.setText("Yeni şifre (isteğe bağlı)");
        sifreField.setPromptText("Boş bırakılırsa değişmez");
        aktifKutusu.setSelected(k.isAktif());
        FormMesaji.gizle(formMesaj);
    }

    private void listeyiYenile() {
        try {
            personelTablosu.setItems(FXCollections.observableArrayList(service.personelListele()));
            long aktif = personelTablosu.getItems().stream().filter(Kullanici::isAktif).count();
            sayacLabel.setText(personelTablosu.getItems().size() + " personel, " + aktif + " aktif");
        } catch (VeriErisimException e) {
            MesajKutusu.hata(e.getMessage());
        }
    }
}
