package com.aracservis.controller;

import com.aracservis.exception.VeriErisimException;
import com.aracservis.model.OzetSatiri;
import com.aracservis.service.RaporService;
import com.aracservis.util.MesajKutusu;
import com.aracservis.util.ParaBicimi;
import com.aracservis.util.TabloYardimcisi;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.Tooltip;
import javafx.util.Duration;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/** Yönetici özet ekranı: servis yoğunluğu, tamamlanan iş emirleri ve personel performansı. */
public class YoneticiOzetController {

    @FXML private Label tarihLabel;
    @FXML private Label bugunRandevuLabel;
    @FXML private Label onayBekleyenLabel;
    @FXML private Label acikIsEmriLabel;
    @FXML private Label tamamlananLabel;
    @FXML private Label ciroLabel;

    @FXML private BarChart<Number, String> durumGrafigi;
    @FXML private BarChart<String, Number> yogunlukGrafigi;
    @FXML private BarChart<Number, String> servisTuruGrafigi;

    @FXML private TableView<OzetSatiri> personelTablosu;
    @FXML private TableColumn<OzetSatiri, String> personelSutunu;
    @FXML private TableColumn<OzetSatiri, Integer> isSayisiSutunu;
    @FXML private TableColumn<OzetSatiri, String> ciroSutunu;

    private final RaporService service = new RaporService();

    @FXML
    private void initialize() {
        TabloYardimcisi.bagla(personelSutunu, "etiket");
        TabloYardimcisi.bagla(isSayisiSutunu, "sayi");
        TabloYardimcisi.bagla(ciroSutunu, "tutarMetni");
        yenile();
    }

    @FXML
    private void yenile() {
        try {
            tarihLabel.setText(LocalDate.now().format(
                    DateTimeFormatter.ofPattern("d MMMM yyyy, EEEE", Locale.forLanguageTag("tr-TR"))));
            RaporService.Ozet o = service.ozet();
            bugunRandevuLabel.setText(String.valueOf(o.bugunkuRandevu()));
            onayBekleyenLabel.setText(String.valueOf(o.onayBekleyen()));
            acikIsEmriLabel.setText(String.valueOf(o.acikIsEmri()));
            tamamlananLabel.setText(String.valueOf(o.buAyTamamlanan()));
            ciroLabel.setText(ParaBicimi.bicimle(o.buAyCiro()));

            dikeyCubuklar(yogunlukGrafigi, service.haftalikRandevuYogunlugu(), "randevu");
            yatayCubuklar(durumGrafigi, service.isEmriDurumDagilimi(), "iş emri");
            yatayCubuklar(servisTuruGrafigi, service.servisTuruYogunlugu(), "randevu");
            personelTablosu.setItems(FXCollections.observableArrayList(service.personelPerformansi()));
        } catch (VeriErisimException e) {
            MesajKutusu.hata(e.getMessage());
        }
    }

    private void dikeyCubuklar(BarChart<String, Number> grafik, List<OzetSatiri> veri, String birim) {
        XYChart.Series<String, Number> seri = new XYChart.Series<>();
        for (OzetSatiri s : veri) {
            // Etiketler iki satıra bölünür ("İşleme\nAlındı") ki eksende dönmeden sığsın
            XYChart.Data<String, Number> d = new XYChart.Data<>(s.etiket().replaceFirst(" ", "\n"), s.sayi());
            ipucuEkle(d, s.etiket() + ": " + s.sayi() + " " + birim);
            seri.getData().add(d);
        }
        grafik.getData().setAll(List.of(seri));
        tamSayiEkseni((NumberAxis) grafik.getYAxis(), veri);
    }

    private void yatayCubuklar(BarChart<Number, String> grafik, List<OzetSatiri> veri, String birim) {
        XYChart.Series<Number, String> seri = new XYChart.Series<>();
        // Yatay grafikte ilk kategori en altta çizilir; listenin ilk elemanı üstte görünsün diye ters sırayla eklenir
        for (int i = veri.size() - 1; i >= 0; i--) {
            OzetSatiri s = veri.get(i);
            XYChart.Data<Number, String> d = new XYChart.Data<>(s.sayi(), s.etiket());
            ipucuEkle(d, s.etiket() + ": " + s.sayi() + " " + birim);
            seri.getData().add(d);
        }
        grafik.getData().setAll(List.of(seri));
        tamSayiEkseni((NumberAxis) grafik.getXAxis(), veri);
    }

    /** Sayılar adet olduğu için eksende yalnızca tam sayılar gösterilir. */
    private void tamSayiEkseni(NumberAxis eksen, List<OzetSatiri> veri) {
        int enBuyuk = veri.stream().mapToInt(OzetSatiri::sayi).max().orElse(0);
        eksen.setAutoRanging(false);
        eksen.setLowerBound(0);
        eksen.setUpperBound(Math.max(4, enBuyuk + 1));
        eksen.setTickUnit(Math.max(1, Math.ceil((enBuyuk + 1) / 5.0)));
        eksen.setMinorTickVisible(false);
    }

    /** Çubuğun üzerine gelince değer gösterilir. */
    private <X, Y> void ipucuEkle(XYChart.Data<X, Y> d, String metin) {
        d.nodeProperty().addListener((o, eski, dugum) -> {
            if (dugum != null) {
                Tooltip t = new Tooltip(metin);
                t.setShowDelay(Duration.millis(100));
                Tooltip.install(dugum, t);
            }
        });
    }
}
