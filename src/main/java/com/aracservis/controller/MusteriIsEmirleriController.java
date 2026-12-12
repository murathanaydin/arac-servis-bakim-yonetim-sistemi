package com.aracservis.controller;

import com.aracservis.exception.VeriErisimException;
import com.aracservis.model.Bildirim;
import com.aracservis.model.IsEmri;
import com.aracservis.service.BildirimService;
import com.aracservis.service.IsEmriService;
import com.aracservis.util.MesajKutusu;
import com.aracservis.util.TabloYardimcisi;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;

import java.util.List;

/** Müşterinin araçlarına ait iş emirlerini ve servis bildirimlerini takip ettiği ekran. */
public class MusteriIsEmirleriController {

    @FXML private TableView<IsEmri> isEmriTablosu;
    @FXML private TableColumn<IsEmri, String> noSutunu;
    @FXML private TableColumn<IsEmri, String> randevuSutunu;
    @FXML private TableColumn<IsEmri, String> plakaSutunu;
    @FXML private TableColumn<IsEmri, String> servisSutunu;
    @FXML private TableColumn<IsEmri, String> durumSutunu;
    @FXML private TableColumn<IsEmri, String> ucretSutunu;
    @FXML private VBox detayAlani;
    @FXML private ListView<Bildirim> bildirimListesi;
    @FXML private Label bildirimBasligi;

    private final IsEmriService isEmriService = new IsEmriService();
    private final BildirimService bildirimService = new BildirimService();

    @FXML
    private void initialize() {
        TabloYardimcisi.bagla(noSutunu, "no");
        TabloYardimcisi.bagla(randevuSutunu, "randevuMetni");
        TabloYardimcisi.bagla(plakaSutunu, "plaka");
        TabloYardimcisi.bagla(servisSutunu, "servisTuruAdi");
        TabloYardimcisi.bagla(durumSutunu, "durumKisaAdi");
        TabloYardimcisi.bagla(ucretSutunu, "ucretMetni");
        TabloYardimcisi.rozetSutunu(durumSutunu, IsEmriGorunumu::rozetStili);

        isEmriTablosu.getSelectionModel().selectedItemProperty().addListener((o, e, ie) -> detayGoster(ie));
        bildirimListesi.setCellFactory(l -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(Bildirim b, boolean bos) {
                super.updateItem(b, bos);
                setText(bos || b == null ? null : b.toString());
                setWrapText(true);
                setPrefWidth(0);
                getStyleClass().remove("okunmamis");
                if (!bos && b != null && !b.isOkundu()) {
                    getStyleClass().add("okunmamis");
                }
            }
        });

        try {
            List<IsEmri> liste = isEmriService.isEmirlerim();
            isEmriTablosu.setItems(FXCollections.observableArrayList(liste));
            if (!liste.isEmpty()) {
                isEmriTablosu.getSelectionModel().selectFirst();
            } else {
                detayGoster(null);
            }
            List<Bildirim> bildirimler = bildirimService.bildirimlerim();
            long okunmamis = bildirimler.stream().filter(b -> !b.isOkundu()).count();
            bildirimBasligi.setText("Bildirimler" + (okunmamis > 0 ? " (" + okunmamis + " yeni)" : ""));
            bildirimListesi.setItems(FXCollections.observableArrayList(bildirimler));
            bildirimService.tumunuOkunduYap(); // ekranda gösterildi → okundu
        } catch (VeriErisimException e) {
            MesajKutusu.hata(e.getMessage());
        }
    }

    private void detayGoster(IsEmri ie) {
        if (ie == null) {
            Label bos = new Label("Henüz iş emriniz yok. Randevunuz servis tarafından onaylanıp araç "
                    + "servise alındığında iş emri burada görünür.");
            bos.setWrapText(true);
            bos.getStyleClass().add("aciklama");
            detayAlani.getChildren().setAll(bos);
        } else {
            detayAlani.getChildren().setAll(IsEmriGorunumu.detayPaneli(ie));
        }
    }
}
