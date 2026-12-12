package com.aracservis.controller;

import com.aracservis.exception.IsKuraliException;
import com.aracservis.exception.VeriErisimException;
import com.aracservis.exception.YetkisizErisimException;
import com.aracservis.model.Arac;
import com.aracservis.model.Randevu;
import com.aracservis.model.ServisTuru;
import com.aracservis.service.AracService;
import com.aracservis.service.RandevuService;
import com.aracservis.util.FormMesaji;
import com.aracservis.util.MesajKutusu;
import com.aracservis.util.TabloYardimcisi;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;

/** Müşterinin randevularını listelediği, yeni randevu oluşturduğu ve iptal ettiği ekran. */
public class MusteriRandevularController {

    private static final String FILTRE_TUMU = "Tüm randevular";
    private static final String FILTRE_AKTIF = "Aktif randevular";
    private static final String FILTRE_KAPALI = "Tamamlanan / iptal edilen";

    @FXML private ComboBox<String> filtreCombo;
    @FXML private TableView<Randevu> randevuTablosu;
    @FXML private TableColumn<Randevu, String> tarihSutunu;
    @FXML private TableColumn<Randevu, String> saatSutunu;
    @FXML private TableColumn<Randevu, String> aracSutunu;
    @FXML private TableColumn<Randevu, String> servisSutunu;
    @FXML private TableColumn<Randevu, String> durumSutunu;
    @FXML private Button iptalButon;
    @FXML private Button detayButon;

    @FXML private ComboBox<Arac> aracCombo;
    @FXML private ComboBox<ServisTuru> servisTuruCombo;
    @FXML private DatePicker tarihPicker;
    @FXML private ComboBox<LocalTime> saatCombo;
    @FXML private TextArea aciklamaArea;
    @FXML private Label formMesaj;
    @FXML private Button olusturButon;

    private final RandevuService randevuService = new RandevuService();
    private final AracService aracService = new AracService();
    private List<Randevu> tumRandevular = List.of();

    @FXML
    private void initialize() {
        TabloYardimcisi.bagla(tarihSutunu, "tarihMetni");
        TabloYardimcisi.bagla(saatSutunu, "saatMetni");
        TabloYardimcisi.bagla(aracSutunu, "plaka");
        TabloYardimcisi.bagla(servisSutunu, "servisTuruAdi");
        TabloYardimcisi.bagla(durumSutunu, "durumMetni");
        TabloYardimcisi.rozetSutunu(durumSutunu, r -> "rozet-" + r.getDurum().name().toLowerCase(Locale.ROOT));
        TabloYardimcisi.ciftTiklama(randevuTablosu, this::detayGoster);

        filtreCombo.setItems(FXCollections.observableArrayList(FILTRE_TUMU, FILTRE_AKTIF, FILTRE_KAPALI));
        filtreCombo.getSelectionModel().select(FILTRE_TUMU);
        filtreCombo.valueProperty().addListener((o, e, y) -> filtreUygula());

        randevuTablosu.getSelectionModel().selectedItemProperty().addListener((o, e, secili) -> {
            iptalButon.setDisable(secili == null || !secili.getDurum().isAktif());
            detayButon.setDisable(secili == null);
        });
        iptalButon.setDisable(true);
        detayButon.setDisable(true);

        formuHazirla();
        listeyiYenile();
    }

    // ---------- Yeni randevu formu ----------

    private void formuHazirla() {
        FormMesaji.gizle(formMesaj);
        List<Arac> araclar = aracService.araclarim();
        aracCombo.setItems(FXCollections.observableArrayList(araclar));
        servisTuruCombo.setItems(FXCollections.observableArrayList(randevuService.aktifServisTurleri()));

        // Takvimde geçmiş günler, Pazar ve 60 günden sonrası seçilemez
        tarihPicker.setEditable(false);
        tarihPicker.setDayCellFactory(p -> new DateCell() {
            @Override
            public void updateItem(LocalDate gun, boolean bos) {
                super.updateItem(gun, bos);
                if (!bos && gun != null && randevuService.gunUygunDegilMesaji(gun) != null) {
                    setDisable(true);
                    getStyleClass().add("kapali-gun");
                }
            }
        });
        tarihPicker.valueProperty().addListener((o, e, gun) -> saatleriYenile(gun));
        saatleriYenile(null);

        if (araclar.isEmpty()) {
            olusturButon.setDisable(true);
            FormMesaji.hata(formMesaj, "Randevu oluşturabilmek için önce \"Araçlarım\" ekranından araç eklemelisiniz.");
        } else if (araclar.size() == 1) {
            aracCombo.getSelectionModel().selectFirst();
        }
    }

    /** Seçilen güne göre boş saatleri yükler; önceki seçim hâlâ boşsa korunur. */
    private void saatleriYenile(LocalDate gun) {
        LocalTime oncekiSecim = saatCombo.getValue();
        saatCombo.getSelectionModel().clearSelection();
        saatCombo.setValue(null);
        if (gun == null) {
            saatCombo.getItems().clear();
            saatCombo.setPromptText("Önce tarih seçiniz");
            saatCombo.setDisable(true);
            return;
        }
        List<LocalTime> saatler = randevuService.musaitSaatler(gun);
        saatCombo.setItems(FXCollections.observableArrayList(saatler));
        saatCombo.setDisable(saatler.isEmpty());
        saatCombo.setPromptText(saatler.isEmpty() ? "Bu gün için boş saat yok" : "Saat seçiniz");
        if (oncekiSecim != null && saatler.contains(oncekiSecim)) {
            saatCombo.setValue(oncekiSecim);
        }
    }

    @FXML
    private void randevuOlustur() {
        try {
            Arac arac = aracCombo.getValue();
            Randevu r = randevuService.randevuOlustur(arac == null ? null : arac.getId(),
                    servisTuruCombo.getValue(), tarihPicker.getValue(), saatCombo.getValue(), aciklamaArea.getText());
            listeyiYenile();
            formuTemizle();
            FormMesaji.basari(formMesaj, "Randevunuz oluşturuldu: " + r.getTarihMetni() + " " + r.getSaatMetni()
                    + ". Servis onayı bekleniyor.");
        } catch (IsKuraliException | YetkisizErisimException | VeriErisimException e) {
            FormMesaji.hata(formMesaj, e.getMessage());
            saatleriYenile(tarihPicker.getValue()); // saat bu arada dolmuş olabilir
        }
    }

    @FXML
    private void formuTemizle() {
        servisTuruCombo.getSelectionModel().clearSelection();
        tarihPicker.setValue(null);
        aciklamaArea.clear();
        if (aracCombo.getItems().size() != 1) {
            aracCombo.getSelectionModel().clearSelection();
        }
        FormMesaji.gizle(formMesaj);
    }

    // ---------- Randevu listesi ----------

    @FXML
    private void iptalEt() {
        Randevu secili = randevuTablosu.getSelectionModel().getSelectedItem();
        if (secili == null) {
            return;
        }
        if (!MesajKutusu.onayla(secili.getTarihMetni() + " " + secili.getSaatMetni() + " tarihli "
                + secili.getPlaka() + " randevusunu iptal etmek istediğinize emin misiniz?")) {
            return;
        }
        try {
            randevuService.musteriIptal(secili.getId());
            listeyiYenile();
            saatleriYenile(tarihPicker.getValue());
            MesajKutusu.bilgi("Randevunuz iptal edildi.");
        } catch (IsKuraliException | YetkisizErisimException | VeriErisimException e) {
            MesajKutusu.uyari(e.getMessage());
        }
    }

    @FXML
    private void seciliDetayGoster() {
        Randevu secili = randevuTablosu.getSelectionModel().getSelectedItem();
        if (secili != null) {
            detayGoster(secili);
        }
    }

    private void detayGoster(Randevu r) {
        MesajKutusu.bilgi("Tarih: " + r.getTarihMetni() + "  " + r.getSaatMetni()
                + "\nAraç: " + r.getPlaka() + " (" + r.getAracMarkaModel() + ")"
                + "\nServis türü: " + r.getServisTuruAdi()
                + "\nDurum: " + r.getDurumMetni()
                + "\nİş emri: " + (r.isIsEmriVar() ? "Oluşturuldu" : "Henüz oluşturulmadı")
                + "\n\nAçıklama:\n" + r.getAciklama());
    }

    private void listeyiYenile() {
        try {
            tumRandevular = randevuService.randevularim();
            filtreUygula();
        } catch (VeriErisimException e) {
            MesajKutusu.hata(e.getMessage());
        }
    }

    private void filtreUygula() {
        Predicate<Randevu> kosul = switch (filtreCombo.getValue()) {
            case FILTRE_AKTIF -> r -> r.getDurum().isAktif();
            case FILTRE_KAPALI -> r -> !r.getDurum().isAktif();
            default -> r -> true;
        };
        randevuTablosu.setItems(FXCollections.observableArrayList(
                tumRandevular.stream().filter(kosul).toList()));
    }
}
