package com.aracservis.controller;

import com.aracservis.exception.VeriErisimException;
import com.aracservis.exception.YetkisizErisimException;
import com.aracservis.model.Arac;
import com.aracservis.model.ServisGecmisi;
import com.aracservis.model.Yetki;
import com.aracservis.service.AracService;
import com.aracservis.service.ServisGecmisiService;
import com.aracservis.util.MesajKutusu;
import com.aracservis.util.ParaBicimi;
import com.aracservis.util.SessionManager;
import com.aracservis.util.TabloYardimcisi;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

import java.util.List;

/**
 * Araç bakım/onarım geçmişi.
 *  - Müşteri: kendi araçlarının geçmişi, araç seçerek filtreler.
 *  - Personel / yönetici: tüm geçmiş, plaka veya müşteri adıyla arar.
 */
public class ServisGecmisiController {

    @FXML private HBox musteriFiltresi;
    @FXML private ComboBox<Arac> aracCombo;
    @FXML private HBox personelFiltresi;
    @FXML private TextField aramaField;
    @FXML private Label ozetLabel;

    @FXML private TableView<ServisGecmisi> gecmisTablosu;
    @FXML private TableColumn<ServisGecmisi, String> tarihSutunu;
    @FXML private TableColumn<ServisGecmisi, String> isEmriSutunu;
    @FXML private TableColumn<ServisGecmisi, String> plakaSutunu;
    @FXML private TableColumn<ServisGecmisi, String> aracSutunu;
    @FXML private TableColumn<ServisGecmisi, String> musteriSutunu;
    @FXML private TableColumn<ServisGecmisi, String> servisSutunu;
    @FXML private TableColumn<ServisGecmisi, String> kmSutunu;
    @FXML private TableColumn<ServisGecmisi, String> islemlerSutunu;
    @FXML private TableColumn<ServisGecmisi, String> ucretSutunu;

    private final ServisGecmisiService service = new ServisGecmisiService();
    private boolean tumGecmis;

    @FXML
    private void initialize() {
        tumGecmis = SessionManager.getInstance().getAktifKullanici().yetkiliMi(Yetki.TUM_SERVIS_GECMISINI_GORUNTULE);
        musteriFiltresi.setVisible(!tumGecmis);
        musteriFiltresi.setManaged(!tumGecmis);
        personelFiltresi.setVisible(tumGecmis);
        personelFiltresi.setManaged(tumGecmis);
        musteriSutunu.setVisible(tumGecmis);

        TabloYardimcisi.bagla(tarihSutunu, "tarihMetni");
        TabloYardimcisi.bagla(isEmriSutunu, "isEmriNo");
        TabloYardimcisi.bagla(plakaSutunu, "plaka");
        TabloYardimcisi.bagla(aracSutunu, "aracMarkaModel");
        TabloYardimcisi.bagla(musteriSutunu, "musteriAdSoyad");
        TabloYardimcisi.bagla(servisSutunu, "servisTuruAdi");
        TabloYardimcisi.bagla(kmSutunu, "kilometreMetni");
        TabloYardimcisi.bagla(islemlerSutunu, "islemlerOzeti");
        TabloYardimcisi.bagla(ucretSutunu, "ucretMetni");
        TabloYardimcisi.ciftTiklama(gecmisTablosu, g -> MesajKutusu.bilgi(
                g.getTarihMetni() + " · " + g.getPlaka() + " (" + g.getAracMarkaModel() + ")"
                        + "\nİş emri: " + g.getIsEmriNo() + " · " + g.getKilometreMetni()
                        + "\n\nYapılan işlemler:\n• " + g.getYapilanIslemler().replace("\n", "\n• ")
                        + "\n\nÜcret: " + g.getUcretMetni()));

        if (!tumGecmis) {
            aracCombo.setItems(FXCollections.observableArrayList(new AracService().araclarim()));
            aracCombo.valueProperty().addListener((o, e, y) -> listele());
        }
        listele();
    }

    @FXML
    private void listele() {
        try {
            List<ServisGecmisi> liste;
            if (tumGecmis) {
                liste = service.ara(aramaField.getText());
            } else if (aracCombo.getValue() != null) {
                liste = service.aracGecmisi(aracCombo.getValue().getId());
            } else {
                liste = service.gecmisim();
            }
            gecmisTablosu.setItems(FXCollections.observableArrayList(liste));
            double toplam = liste.stream().mapToDouble(ServisGecmisi::getUcret).sum();
            ozetLabel.setText(liste.size() + " kayıt · toplam " + ParaBicimi.bicimle(toplam));
        } catch (YetkisizErisimException | VeriErisimException e) {
            MesajKutusu.hata(e.getMessage());
        }
    }

    @FXML
    private void tumunuGoster() {
        aracCombo.getSelectionModel().clearSelection();
        aracCombo.setValue(null);
        aramaField.clear();
        listele();
    }
}
