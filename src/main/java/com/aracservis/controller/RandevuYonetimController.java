package com.aracservis.controller;

import com.aracservis.exception.IsKuraliException;
import com.aracservis.exception.VeriErisimException;
import com.aracservis.exception.YetkisizErisimException;
import com.aracservis.model.Randevu;
import com.aracservis.model.RandevuDurumu;
import com.aracservis.model.RandevuFiltresi;
import com.aracservis.model.ServisTuru;
import com.aracservis.model.Yetki;
import com.aracservis.service.IsEmriService;
import com.aracservis.service.RandevuService;
import com.aracservis.util.FormYardimcisi;
import com.aracservis.util.MesajKutusu;
import com.aracservis.util.SessionManager;
import com.aracservis.util.TabloYardimcisi;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Locale;

/**
 * Servis randevularının listelendiği ekran.
 *  - Servis personeli: filtreler, onaylar, günceller, iptal eder.
 *  - Yönetici: yalnızca listeler ve filtreler (işlem butonları gizlenir).
 */
public class RandevuYonetimController {

    @FXML private DatePicker baslangicPicker;
    @FXML private DatePicker bitisPicker;
    @FXML private TextField aramaField;
    @FXML private ComboBox<ServisTuru> servisTuruCombo;
    @FXML private ComboBox<RandevuDurumu> durumCombo;
    @FXML private Label sonucLabel;

    @FXML private TableView<Randevu> randevuTablosu;
    @FXML private TableColumn<Randevu, String> tarihSutunu;
    @FXML private TableColumn<Randevu, String> saatSutunu;
    @FXML private TableColumn<Randevu, String> musteriSutunu;
    @FXML private TableColumn<Randevu, String> plakaSutunu;
    @FXML private TableColumn<Randevu, String> aracSutunu;
    @FXML private TableColumn<Randevu, String> servisSutunu;
    @FXML private TableColumn<Randevu, String> durumSutunu;

    @FXML private HBox islemButonlari;
    @FXML private Button detayButon;
    @FXML private Button onaylaButon;
    @FXML private Button guncelleButon;
    @FXML private Button iptalButon;
    @FXML private Button isEmriButon;

    private final RandevuService randevuService = new RandevuService();
    private final IsEmriService isEmriService = new IsEmriService();
    private boolean yonetebilir;

    @FXML
    private void initialize() {
        yonetebilir = SessionManager.getInstance().getAktifKullanici().yetkiliMi(Yetki.RANDEVU_YONET);
        islemButonlari.setVisible(yonetebilir);
        islemButonlari.setManaged(yonetebilir);

        TabloYardimcisi.bagla(tarihSutunu, "tarihMetni");
        TabloYardimcisi.bagla(saatSutunu, "saatMetni");
        TabloYardimcisi.bagla(musteriSutunu, "musteriAdSoyad");
        TabloYardimcisi.bagla(plakaSutunu, "plaka");
        TabloYardimcisi.bagla(aracSutunu, "aracMarkaModel");
        TabloYardimcisi.bagla(servisSutunu, "servisTuruAdi");
        TabloYardimcisi.bagla(durumSutunu, "durumMetni");
        TabloYardimcisi.rozetSutunu(durumSutunu, r -> "rozet-" + r.getDurum().name().toLowerCase(Locale.ROOT));
        TabloYardimcisi.ciftTiklama(randevuTablosu, this::detayGoster);

        servisTuruCombo.setItems(FXCollections.observableArrayList(randevuService.filtreIcinServisTurleri()));
        durumCombo.setItems(FXCollections.observableArrayList(RandevuDurumu.values()));
        baslangicPicker.setValue(LocalDate.now()); // varsayılan: bugünden itibaren

        randevuTablosu.getSelectionModel().selectedItemProperty().addListener((o, e, secili) -> butonlariAyarla(secili));
        butonlariAyarla(null);
        listele();
    }

    // ---------- Filtreleme ----------

    @FXML
    private void listele() {
        try {
            RandevuFiltresi filtre = new RandevuFiltresi(baslangicPicker.getValue(), bitisPicker.getValue(),
                    aramaField.getText(), servisTuruCombo.getValue(), durumCombo.getValue());
            List<Randevu> sonuc = randevuService.randevulariListele(filtre);
            randevuTablosu.setItems(FXCollections.observableArrayList(sonuc));
            sonucLabel.setText(sonuc.size() + " randevu");
        } catch (IsKuraliException | YetkisizErisimException | VeriErisimException e) {
            MesajKutusu.uyari(e.getMessage());
        }
    }

    @FXML
    private void bugun() {
        filtreleriSifirla();
        baslangicPicker.setValue(LocalDate.now());
        bitisPicker.setValue(LocalDate.now());
        listele();
    }

    @FXML
    private void buHafta() {
        filtreleriSifirla();
        LocalDate pazartesi = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        baslangicPicker.setValue(pazartesi);
        bitisPicker.setValue(pazartesi.plusDays(6));
        listele();
    }

    @FXML
    private void onayBekleyenler() {
        filtreleriSifirla();
        durumCombo.setValue(RandevuDurumu.BEKLIYOR);
        listele();
    }

    @FXML
    private void filtreleriTemizle() {
        filtreleriSifirla();
        listele();
    }

    private void filtreleriSifirla() {
        baslangicPicker.setValue(null);
        bitisPicker.setValue(null);
        aramaField.clear();
        servisTuruCombo.getSelectionModel().clearSelection();
        servisTuruCombo.setValue(null);
        durumCombo.getSelectionModel().clearSelection();
        durumCombo.setValue(null);
    }

    // ---------- Randevu işlemleri (servis personeli) ----------

    private void butonlariAyarla(Randevu r) {
        detayButon.setDisable(r == null);
        onaylaButon.setDisable(r == null || r.getDurum() != RandevuDurumu.BEKLIYOR);
        boolean degistirilebilir = r != null && r.getDurum().isAktif() && !r.isIsEmriVar();
        guncelleButon.setDisable(!degistirilebilir);
        iptalButon.setDisable(!degistirilebilir);
        // İş emri yalnızca onaylanmış ve henüz iş emri açılmamış randevu için oluşturulabilir
        isEmriButon.setDisable(r == null || r.getDurum() != RandevuDurumu.ONAYLANDI || r.isIsEmriVar());
    }

    @FXML
    private void isEmriOlustur() {
        Randevu r = secili();
        if (r != null && IsEmriGorunumu.olusturmaFormu(r, isEmriService)) {
            listele();
            MesajKutusu.bilgi("İş emri oluşturuldu ve müşteriye bildirim gönderildi.\n"
                    + "İş emrini \"İş Emirleri\" ekranından takip edebilirsiniz.");
        }
    }

    @FXML
    private void onayla() {
        Randevu r = secili();
        if (r == null) {
            return;
        }
        islemYap(() -> randevuService.onayla(r.getId()),
                r.getPlaka() + " plakalı aracın " + r.getTarihMetni() + " " + r.getSaatMetni() + " randevusu onaylandı.");
    }

    @FXML
    private void iptalEt() {
        Randevu r = secili();
        if (r == null || !MesajKutusu.onayla(r.getMusteriAdSoyad() + " adına " + r.getTarihMetni() + " "
                + r.getSaatMetni() + " tarihli randevu iptal edilsin mi?")) {
            return;
        }
        islemYap(() -> randevuService.personelIptal(r.getId()), "Randevu iptal edildi.");
    }

    @FXML
    private void guncelle() {
        Randevu r = secili();
        if (r == null) {
            return;
        }
        ComboBox<ServisTuru> tur = new ComboBox<>(FXCollections.observableArrayList(randevuService.aktifServisTurleri()));
        tur.setMaxWidth(Double.MAX_VALUE);
        tur.getItems().stream().filter(t -> t.getId() == r.getServisTuruId()).findFirst().ifPresent(tur::setValue);

        DatePicker tarih = new DatePicker();
        tarih.setMaxWidth(Double.MAX_VALUE);
        FormYardimcisi.randevuTakvimi(tarih, randevuService::gunUygunDegilMesaji);
        ComboBox<LocalTime> saat = new ComboBox<>();
        saat.setMaxWidth(Double.MAX_VALUE);
        tarih.valueProperty().addListener((o, e, gun) -> {
            LocalTime onceki = saat.getValue();
            List<LocalTime> bos = randevuService.musaitSaatler(gun, r.getId());
            saat.setItems(FXCollections.observableArrayList(bos));
            saat.setPromptText(bos.isEmpty() ? "Bu gün için boş saat yok" : "Saat seçiniz");
            if (bos.contains(onceki)) {
                saat.setValue(onceki);
            }
        });
        if (randevuService.gunUygunDegilMesaji(r.getTarihSaat().toLocalDate()) == null) {
            saat.setValue(r.getTarihSaat().toLocalTime());
            tarih.setValue(r.getTarihSaat().toLocalDate());
        }
        TextArea aciklama = new TextArea(r.getAciklama());
        aciklama.setPrefRowCount(3);
        aciklama.setWrapText(true);

        GridPane form = FormYardimcisi.formIzgarasi();
        FormYardimcisi.satirEkle(form, "Müşteri / Araç", new Label(r.getMusteriAdSoyad() + " – " + r.getPlaka()));
        FormYardimcisi.satirEkle(form, "Servis türü *", tur);
        FormYardimcisi.satirEkle(form, "Tarih *", tarih);
        FormYardimcisi.satirEkle(form, "Saat *", saat);
        FormYardimcisi.satirEkle(form, "Açıklama *", aciklama);

        if (FormYardimcisi.formPenceresi("Randevuyu Güncelle", form, "Kaydet",
                () -> randevuService.randevuGuncelle(r.getId(), tur.getValue(), tarih.getValue(),
                        saat.getValue(), aciklama.getText()))) {
            listele();
        }
    }

    @FXML
    private void seciliDetay() {
        Randevu r = secili();
        if (r != null) {
            detayGoster(r);
        }
    }

    private void detayGoster(Randevu r) {
        MesajKutusu.bilgi("Müşteri: " + r.getMusteriAdSoyad()
                + "\nAraç: " + r.getPlaka() + " (" + r.getAracMarkaModel() + ")"
                + "\nTarih: " + r.getTarihMetni() + "  " + r.getSaatMetni()
                + "\nServis türü: " + r.getServisTuruAdi()
                + "\nDurum: " + r.getDurumMetni()
                + "\nİş emri: " + (r.isIsEmriVar() ? "Oluşturuldu" : "Henüz oluşturulmadı")
                + "\n\nMüşteri açıklaması:\n" + r.getAciklama());
    }

    private Randevu secili() {
        return randevuTablosu.getSelectionModel().getSelectedItem();
    }

    private void islemYap(Runnable islem, String basariMesaji) {
        try {
            islem.run();
            listele();
            MesajKutusu.bilgi(basariMesaji);
        } catch (IsKuraliException | YetkisizErisimException | VeriErisimException e) {
            MesajKutusu.uyari(e.getMessage());
        }
    }
}
