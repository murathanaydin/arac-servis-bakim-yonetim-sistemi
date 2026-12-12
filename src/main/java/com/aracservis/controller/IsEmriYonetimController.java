package com.aracservis.controller;

import com.aracservis.exception.IsKuraliException;
import com.aracservis.exception.VeriErisimException;
import com.aracservis.exception.YetkisizErisimException;
import com.aracservis.model.IsEmri;
import com.aracservis.model.Yetki;
import com.aracservis.service.IsEmriService;
import com.aracservis.state.IsEmriDurumu;
import com.aracservis.state.IsEmriIslemi;
import com.aracservis.util.MesajKutusu;
import com.aracservis.util.SessionManager;
import com.aracservis.util.TabloYardimcisi;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntFunction;

/**
 * İş emirleri ekranı.
 *  - Servis personeli: iş emirlerini takip eder ve durumlarını ilerletir.
 *  - Yönetici: yalnızca listeler (işlem butonları gizlenir).
 *
 * İşlem butonları iş emrinin o anki DURUM nesnesine sorularak gösterilir:
 * durum.izinliIslemler() → yalnızca o durumda geçerli olan butonlar görünür (State deseni).
 */
public class IsEmriYonetimController {

    @FXML private TextField aramaField;
    @FXML private ComboBox<IsEmriDurumu> durumCombo;
    @FXML private CheckBox sadeceBanaKutusu;
    @FXML private Label sonucLabel;

    @FXML private TableView<IsEmri> isEmriTablosu;
    @FXML private TableColumn<IsEmri, String> noSutunu;
    @FXML private TableColumn<IsEmri, String> randevuSutunu;
    @FXML private TableColumn<IsEmri, String> plakaSutunu;
    @FXML private TableColumn<IsEmri, String> musteriSutunu;
    @FXML private TableColumn<IsEmri, String> durumSutunu;
    @FXML private TableColumn<IsEmri, String> ucretSutunu;

    @FXML private VBox detayAlani;
    @FXML private VBox islemAlani;

    private final IsEmriService service = new IsEmriService();
    private final Map<IsEmriIslemi, Button> islemButonlari = new EnumMap<>(IsEmriIslemi.class);
    private Button duzenleButon;
    private boolean yonetebilir;

    @FXML
    private void initialize() {
        yonetebilir = SessionManager.getInstance().getAktifKullanici().yetkiliMi(Yetki.IS_EMRI_YONET);
        sadeceBanaKutusu.setVisible(yonetebilir);
        sadeceBanaKutusu.setManaged(yonetebilir);

        TabloYardimcisi.bagla(noSutunu, "no");
        TabloYardimcisi.bagla(randevuSutunu, "randevuMetni");
        TabloYardimcisi.bagla(plakaSutunu, "plaka");
        TabloYardimcisi.bagla(musteriSutunu, "musteriAdSoyad");
        TabloYardimcisi.bagla(durumSutunu, "durumKisaAdi");
        TabloYardimcisi.bagla(ucretSutunu, "ucretMetni");
        TabloYardimcisi.rozetSutunu(durumSutunu, IsEmriGorunumu::rozetStili);

        durumCombo.setItems(FXCollections.observableArrayList(IsEmriDurumu.tumDurumlar()));
        islemButonlariniOlustur();

        isEmriTablosu.getSelectionModel().selectedItemProperty().addListener((o, e, secili) -> detayGoster(secili));
        listele();
    }

    /** Her durum geçişi için bir buton; hangi butonun görüneceğine iş emrinin durumu karar verir. */
    private void islemButonlariniOlustur() {
        Map<IsEmriIslemi, IntFunction<IsEmri>> islemler = new EnumMap<>(IsEmriIslemi.class);
        islemler.put(IsEmriIslemi.ISLEME_AL, service::islemeAl);
        islemler.put(IsEmriIslemi.BASLAT, service::bakimaBasla);
        islemler.put(IsEmriIslemi.TESLIM_ET, service::teslimEt);
        islemler.put(IsEmriIslemi.IPTAL_ET, service::iptalEt);

        for (IsEmriIslemi islem : IsEmriIslemi.values()) {
            Button b = new Button(islem.getGorunenAd());
            b.setMaxWidth(Double.MAX_VALUE);
            b.getStyleClass().add(islem == IsEmriIslemi.IPTAL_ET ? "tehlike-buton" : "birincil-buton");
            if (islem == IsEmriIslemi.TAMAMLA) {
                b.setOnAction(e -> pencereliIslem(ie -> IsEmriGorunumu.tamamlamaFormu(ie, service),
                        "İş emri tamamlandı; servis geçmişine işlendi ve müşteriye bildirim gönderildi."));
            } else {
                IntFunction<IsEmri> servisCagrisi = islemler.get(islem);
                b.setOnAction(e -> gecisYap(islem, servisCagrisi));
            }
            islemButonlari.put(islem, b);
        }
        duzenleButon = new Button("İş Emrini Düzenle");
        duzenleButon.setMaxWidth(Double.MAX_VALUE);
        duzenleButon.getStyleClass().add("ikincil-buton");
        duzenleButon.setOnAction(e -> pencereliIslem(ie -> IsEmriGorunumu.duzenlemeFormu(ie, service),
                "İş emri güncellendi."));
    }

    // ---------- Listeleme ----------

    @FXML
    private void listele() {
        Integer seciliId = secili() == null ? null : secili().getId();
        try {
            List<IsEmri> liste = service.listele(durumCombo.getValue(), aramaField.getText(),
                    sadeceBanaKutusu.isSelected());
            isEmriTablosu.setItems(FXCollections.observableArrayList(liste));
            sonucLabel.setText(liste.size() + " iş emri");
            if (seciliId != null) {
                liste.stream().filter(ie -> ie.getId() == seciliId).findFirst()
                        .ifPresent(ie -> isEmriTablosu.getSelectionModel().select(ie));
            }
        } catch (YetkisizErisimException | VeriErisimException e) {
            MesajKutusu.hata(e.getMessage());
        }
    }

    @FXML
    private void filtreleriTemizle() {
        aramaField.clear();
        durumCombo.getSelectionModel().clearSelection();
        durumCombo.setValue(null);
        sadeceBanaKutusu.setSelected(false);
        listele();
    }

    // ---------- Detay ve işlemler ----------

    private void detayGoster(IsEmri ie) {
        islemAlani.getChildren().clear();
        if (ie == null) {
            Label bos = new Label("Ayrıntılarını görmek için listeden bir iş emri seçin.");
            bos.setWrapText(true);
            bos.getStyleClass().add("aciklama");
            detayAlani.getChildren().setAll(bos);
            return;
        }
        detayAlani.getChildren().setAll(IsEmriGorunumu.detayPaneli(ie));
        if (!yonetebilir) {
            return;
        }
        // STATE: yalnızca mevcut durumun izin verdiği işlemler gösterilir
        for (IsEmriIslemi islem : ie.getDurum().izinliIslemler()) {
            islemAlani.getChildren().add(islemButonlari.get(islem));
        }
        if (ie.duzenlenebilir()) {
            islemAlani.getChildren().add(duzenleButon);
        }
        if (islemAlani.getChildren().isEmpty()) {
            Label son = new Label("Bu iş emri son durumunda; başka işlem yapılamaz.");
            son.setWrapText(true);
            son.getStyleClass().add("ipucu");
            islemAlani.getChildren().add(son);
        }
    }

    private void gecisYap(IsEmriIslemi islem, IntFunction<IsEmri> servisCagrisi) {
        IsEmri ie = secili();
        if (ie == null) {
            return;
        }
        if (islem == IsEmriIslemi.IPTAL_ET
                && !MesajKutusu.onayla(ie.getNo() + " numaralı iş emri iptal edilsin mi? Bağlı randevu da iptal edilecek.")) {
            return;
        }
        try {
            IsEmri sonuc = servisCagrisi.apply(ie.getId());
            listele();
            MesajKutusu.bilgi(sonuc.getNo() + " yeni durum: " + sonuc.getDurumAdi()
                    + "\nMüşteriye bildirim gönderildi.");
        } catch (IsKuraliException | YetkisizErisimException | VeriErisimException e) {
            MesajKutusu.uyari(e.getMessage());
        }
    }

    private void pencereliIslem(java.util.function.Predicate<IsEmri> pencere, String basariMesaji) {
        IsEmri ie = secili();
        if (ie != null && pencere.test(ie)) {
            listele();
            MesajKutusu.bilgi(basariMesaji);
        }
    }

    private IsEmri secili() {
        return isEmriTablosu.getSelectionModel().getSelectedItem();
    }
}
