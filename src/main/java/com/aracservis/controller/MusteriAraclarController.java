package com.aracservis.controller;

import com.aracservis.exception.IsKuraliException;
import com.aracservis.exception.VeriErisimException;
import com.aracservis.exception.YetkisizErisimException;
import com.aracservis.model.Arac;
import com.aracservis.service.AracService;
import com.aracservis.util.FormMesaji;
import com.aracservis.util.MesajKutusu;
import com.aracservis.util.SessionManager;
import com.aracservis.util.TabloYardimcisi;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/** Müşterinin kendi araçlarını listelediği, eklediği, güncellediği ve sildiği ekran. */
public class MusteriAraclarController {

    @FXML private TableView<Arac> aracTablosu;
    @FXML private TableColumn<Arac, String> plakaSutunu;
    @FXML private TableColumn<Arac, String> markaSutunu;
    @FXML private TableColumn<Arac, String> modelSutunu;
    @FXML private TableColumn<Arac, Integer> yilSutunu;
    @FXML private TableColumn<Arac, String> kmSutunu;

    @FXML private Label formBasligi;
    @FXML private TextField plakaField;
    @FXML private TextField markaField;
    @FXML private TextField modelField;
    @FXML private TextField yilField;
    @FXML private TextField kmField;
    @FXML private Label formMesaj;
    @FXML private Button silButon;
    @FXML private Label aracSayisiLabel;

    private final AracService aracService = new AracService();
    /** Düzenlenen araç; null ise form "yeni araç" modundadır. */
    private Arac seciliArac;

    @FXML
    private void initialize() {
        TabloYardimcisi.bagla(plakaSutunu, "plaka");
        TabloYardimcisi.bagla(markaSutunu, "marka");
        TabloYardimcisi.bagla(modelSutunu, "model");
        TabloYardimcisi.bagla(yilSutunu, "modelYili");
        TabloYardimcisi.bagla(kmSutunu, "kilometreMetni");

        aracTablosu.getSelectionModel().selectedItemProperty().addListener((obs, eski, yeni) -> {
            if (yeni != null) {
                duzenlemeModu(yeni);
            }
        });
        yeniAracModu();
        listeyiYenile();
    }

    @FXML
    private void kaydet() {
        try {
            if (seciliArac == null) {
                int musteriId = SessionManager.getInstance().getAktifKullanici().getId();
                Arac eklenen = aracService.aracEkle(musteriId, plakaField.getText(), markaField.getText(),
                        modelField.getText(), yilField.getText(), kmField.getText());
                listeyiYenile();
                yeniAracModu();
                FormMesaji.basari(formMesaj, eklenen.getPlaka() + " plakalı araç eklendi.");
            } else {
                Arac guncellenen = aracService.aracGuncelle(seciliArac.getId(), plakaField.getText(),
                        markaField.getText(), modelField.getText(), yilField.getText(), kmField.getText());
                listeyiYenile();
                aracTablosu.getItems().stream().filter(a -> a.getId() == guncellenen.getId())
                        .findFirst().ifPresent(a -> aracTablosu.getSelectionModel().select(a));
                FormMesaji.basari(formMesaj, "Araç bilgileri güncellendi.");
            }
        } catch (IsKuraliException | YetkisizErisimException | VeriErisimException e) {
            FormMesaji.hata(formMesaj, e.getMessage());
        }
    }

    @FXML
    private void sil() {
        if (seciliArac == null) {
            return;
        }
        if (!MesajKutusu.onayla(seciliArac.getPlaka() + " plakalı aracı silmek istediğinize emin misiniz?")) {
            return;
        }
        try {
            aracService.aracSil(seciliArac.getId());
            listeyiYenile();
            yeniAracModu();
            FormMesaji.basari(formMesaj, "Araç silindi.");
        } catch (IsKuraliException | YetkisizErisimException | VeriErisimException e) {
            FormMesaji.hata(formMesaj, e.getMessage());
        }
    }

    @FXML
    private void yeniAracModu() {
        seciliArac = null;
        aracTablosu.getSelectionModel().clearSelection();
        formBasligi.setText("Yeni Araç Ekle");
        plakaField.clear();
        markaField.clear();
        modelField.clear();
        yilField.clear();
        kmField.clear();
        silButon.setDisable(true);
        FormMesaji.gizle(formMesaj);
    }

    private void duzenlemeModu(Arac arac) {
        seciliArac = arac;
        formBasligi.setText("Araç Detayı / Düzenle");
        plakaField.setText(arac.getPlaka());
        markaField.setText(arac.getMarka());
        modelField.setText(arac.getModel());
        yilField.setText(String.valueOf(arac.getModelYili()));
        kmField.setText(String.valueOf(arac.getKilometre()));
        silButon.setDisable(false);
        FormMesaji.gizle(formMesaj);
    }

    private void listeyiYenile() {
        try {
            aracTablosu.setItems(FXCollections.observableArrayList(aracService.araclarim()));
            aracSayisiLabel.setText(aracTablosu.getItems().size() + " araç");
        } catch (VeriErisimException e) {
            MesajKutusu.hata(e.getMessage());
        }
    }
}
