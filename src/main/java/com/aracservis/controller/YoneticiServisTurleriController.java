package com.aracservis.controller;

import com.aracservis.exception.IsKuraliException;
import com.aracservis.exception.VeriErisimException;
import com.aracservis.exception.YetkisizErisimException;
import com.aracservis.model.ServisTuru;
import com.aracservis.service.ServisTuruService;
import com.aracservis.util.FormMesaji;
import com.aracservis.util.MesajKutusu;
import com.aracservis.util.TabloYardimcisi;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.util.Locale;

/** Yöneticinin servis türlerini ve (isteğe bağlı) fiyatlarını tanımladığı ekran. */
public class YoneticiServisTurleriController {

    @FXML private TableView<ServisTuru> turTablosu;
    @FXML private TableColumn<ServisTuru, String> adSutunu;
    @FXML private TableColumn<ServisTuru, String> fiyatSutunu;
    @FXML private TableColumn<ServisTuru, String> aciklamaSutunu;
    @FXML private TableColumn<ServisTuru, String> durumSutunu;
    @FXML private Label sayacLabel;

    @FXML private Label formBasligi;
    @FXML private TextField adField;
    @FXML private TextField fiyatField;
    @FXML private TextArea aciklamaArea;
    @FXML private CheckBox aktifKutusu;
    @FXML private Label formMesaj;
    @FXML private Button silButon;

    private final ServisTuruService service = new ServisTuruService();
    private ServisTuru secili;

    @FXML
    private void initialize() {
        TabloYardimcisi.bagla(adSutunu, "ad");
        TabloYardimcisi.bagla(fiyatSutunu, "fiyatMetni");
        TabloYardimcisi.bagla(aciklamaSutunu, "aciklama");
        TabloYardimcisi.bagla(durumSutunu, "durumMetni");
        TabloYardimcisi.rozetSutunu(durumSutunu, t -> t.isAktif() ? "rozet-aktif" : "rozet-pasif");

        turTablosu.getSelectionModel().selectedItemProperty().addListener((o, e, t) -> {
            if (t != null) {
                duzenlemeModu(t);
            }
        });
        yeniTurModu();
        listeyiYenile();
    }

    @FXML
    private void kaydet() {
        try {
            ServisTuru t = secili == null
                    ? service.ekle(adField.getText(), aciklamaArea.getText(), fiyatField.getText(), aktifKutusu.isSelected())
                    : service.guncelle(secili.getId(), adField.getText(), aciklamaArea.getText(),
                    fiyatField.getText(), aktifKutusu.isSelected());
            boolean yeni = secili == null;
            listeyiYenile();
            turTablosu.getItems().stream().filter(x -> x.getId() == t.getId()).findFirst()
                    .ifPresent(x -> turTablosu.getSelectionModel().select(x));
            FormMesaji.basari(formMesaj, "\"" + t.getAd() + "\" " + (yeni ? "eklendi." : "güncellendi."));
        } catch (IsKuraliException | YetkisizErisimException | VeriErisimException e) {
            FormMesaji.hata(formMesaj, e.getMessage());
        }
    }

    @FXML
    private void sil() {
        if (secili == null || !MesajKutusu.onayla("\"" + secili.getAd() + "\" servis türü silinsin mi?")) {
            return;
        }
        try {
            service.sil(secili.getId());
            listeyiYenile();
            yeniTurModu();
            FormMesaji.basari(formMesaj, "Servis türü silindi.");
        } catch (IsKuraliException | YetkisizErisimException | VeriErisimException e) {
            FormMesaji.hata(formMesaj, e.getMessage());
        }
    }

    @FXML
    private void yeniTurModu() {
        secili = null;
        turTablosu.getSelectionModel().clearSelection();
        formBasligi.setText("Yeni Servis Türü");
        adField.clear();
        fiyatField.clear();
        aciklamaArea.clear();
        aktifKutusu.setSelected(true);
        silButon.setDisable(true);
        FormMesaji.gizle(formMesaj);
    }

    private void duzenlemeModu(ServisTuru t) {
        secili = t;
        formBasligi.setText("Servis Türünü Düzenle");
        adField.setText(t.getAd());
        fiyatField.setText(t.getFiyat() == null ? ""
                : String.format(Locale.forLanguageTag("tr-TR"), "%.2f", t.getFiyat()));
        aciklamaArea.setText(t.getAciklama() == null ? "" : t.getAciklama());
        aktifKutusu.setSelected(t.isAktif());
        silButon.setDisable(false);
        FormMesaji.gizle(formMesaj);
    }

    private void listeyiYenile() {
        try {
            turTablosu.setItems(FXCollections.observableArrayList(service.tumTurler()));
            sayacLabel.setText(turTablosu.getItems().size() + " tür");
        } catch (VeriErisimException e) {
            MesajKutusu.hata(e.getMessage());
        }
    }
}
