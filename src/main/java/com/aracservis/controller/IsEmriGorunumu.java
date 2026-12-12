package com.aracservis.controller;

import com.aracservis.model.IsEmri;
import com.aracservis.model.Kullanici;
import com.aracservis.model.Randevu;
import com.aracservis.service.IsEmriService;
import com.aracservis.state.BekliyorDurumu;
import com.aracservis.state.DevamEdiyorDurumu;
import com.aracservis.state.IptalEdildiDurumu;
import com.aracservis.state.IsEmriDurumu;
import com.aracservis.state.IslemeAlindiDurumu;
import com.aracservis.state.TamamlandiDurumu;
import com.aracservis.state.TeslimEdildiDurumu;
import com.aracservis.strategy.StandartUcretStratejisi;
import com.aracservis.strategy.UcretHesabi;
import com.aracservis.strategy.UcretHesaplamaStratejisi;
import com.aracservis.util.FormYardimcisi;
import com.aracservis.util.ParaBicimi;
import com.aracservis.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.util.List;
import java.util.Locale;

/**
 * İş emri ekranlarında ortak kullanılan görünüm parçaları ve form pencereleri:
 * detay paneli, durum akışı göstergesi, oluşturma / düzenleme / tamamlama formları.
 */
public final class IsEmriGorunumu {

    /** Durum akışı göstergesindeki ana adımlar (iptal hariç). */
    private static final List<IsEmriDurumu> AKIS = List.of(new BekliyorDurumu(), new IslemeAlindiDurumu(),
            new DevamEdiyorDurumu(), new TamamlandiDurumu(), new TeslimEdildiDurumu());

    private IsEmriGorunumu() { }

    public static String rozetStili(IsEmri ie) {
        return "rozet-" + ie.getDurum().getKod().toLowerCase(Locale.ROOT);
    }

    // ======================= Detay paneli =======================

    /** Seçili iş emrinin ayrıntılarını ve durum akışını gösteren panel. */
    public static VBox detayPaneli(IsEmri ie) {
        Label baslik = new Label("İş Emri " + ie.getNo());
        baslik.getStyleClass().add("kart-basligi");

        VBox kutu = new VBox(10, baslik, durumAkisi(ie.getDurum()));
        kutu.getChildren().add(bilgiSatiri("Müşteri", ie.getMusteriAdSoyad()));
        kutu.getChildren().add(bilgiSatiri("Araç", ie.getPlaka() + " – " + ie.getAracMarkaModel()));
        kutu.getChildren().add(bilgiSatiri("Randevu", ie.getRandevuMetni() + " · " + ie.getServisTuruAdi()));
        kutu.getChildren().add(bilgiSatiri("Atanan personel",
                ie.getPersonelAdSoyad() == null ? "-" : ie.getPersonelAdSoyad()));
        kutu.getChildren().add(bilgiSatiri("Yapılacak işlemler", "• " + String.join("\n• ", ie.getYapilacakIslemler())));
        if (ie.getAciklama() != null) {
            kutu.getChildren().add(bilgiSatiri("Açıklama", ie.getAciklama()));
        }
        kutu.getChildren().add(bilgiSatiri("Tahmini maliyet", ie.getTahminiMaliyetMetni()));
        if (ie.getNihaiUcret() != null) {
            UcretHesabi hesap = new UcretHesabi(ie.getIscilikUcreti() == null ? 0 : ie.getIscilikUcreti(),
                    ie.getParcaTutari() == null ? 0 : ie.getParcaTutari(), 0, 0, ie.getNihaiUcret(), "");
            kutu.getChildren().add(bilgiSatiri("Servis ücreti (" + ie.getUcretTuruAdi() + ")",
                    "İşçilik: " + ParaBicimi.bicimle(hesap.iscilik())
                            + "   Parça: " + ParaBicimi.bicimle(hesap.parca())
                            + "\nToplam (KDV dahil): " + ie.getUcretMetni()));
        }
        if (ie.getTamamlanma() != null) {
            kutu.getChildren().add(bilgiSatiri("Tamamlanma", ie.getTamamlanma().format(IsEmri.TARIH_SAAT)));
        }
        if (ie.getTeslimTarihi() != null) {
            kutu.getChildren().add(bilgiSatiri("Teslim", ie.getTeslimTarihi().format(IsEmri.TARIH_SAAT)));
        }
        return kutu;
    }

    /**
     * Durum akışı göstergesi: geçilen adımlar yeşil, mevcut adım mavi, sonrakiler gri.
     * Hangi adımda olunduğunu durum nesnesinin kendisi söyler (getSira()).
     */
    public static Node durumAkisi(IsEmriDurumu durum) {
        FlowPane akis = new FlowPane(4, 4);
        akis.setAlignment(Pos.CENTER_LEFT);
        if (durum instanceof IptalEdildiDurumu) {
            Label l = new Label("✕ İptal Edildi");
            l.getStyleClass().addAll("akis-adimi", "akis-iptal");
            akis.getChildren().add(l);
            return akis;
        }
        for (int i = 0; i < AKIS.size(); i++) {
            IsEmriDurumu adim = AKIS.get(i);
            Label l = new Label(adim.getSira() < durum.getSira() ? "✓ " + kisaAd(adim) : kisaAd(adim));
            l.getStyleClass().add("akis-adimi");
            if (adim.getSira() < durum.getSira()) {
                l.getStyleClass().add("akis-gecti");
            } else if (adim.equals(durum)) {
                l.getStyleClass().add("akis-simdi");
            } else {
                l.getStyleClass().add("akis-sonra");
            }
            akis.getChildren().add(l);
            if (i < AKIS.size() - 1) {
                Label ok = new Label("›");
                ok.getStyleClass().add("akis-ok");
                akis.getChildren().add(ok);
            }
        }
        return akis;
    }

    private static String kisaAd(IsEmriDurumu d) {
        return d.getKisaAd();
    }

    private static Node bilgiSatiri(String etiket, String deger) {
        Label e = new Label(etiket);
        e.setWrapText(true);
        e.getStyleClass().add("alan-etiketi");
        Label d = new Label(deger == null ? "-" : deger);
        d.setWrapText(true);
        return new VBox(2, e, d);
    }

    // ======================= Formlar =======================

    /** BUILDER ile iş emri oluşturma penceresi (randevu ekranından açılır). */
    public static boolean olusturmaFormu(Randevu r, IsEmriService service) {
        ComboBox<Kullanici> personel = personelSecici(service);
        Kullanici ben = SessionManager.getInstance().getAktifKullanici();
        personel.getItems().stream().filter(p -> p.getId() == ben.getId()).findFirst().ifPresent(personel::setValue);

        TextArea islemler = new TextArea(r.getServisTuruAdi());
        islemler.setPrefRowCount(4);
        islemler.setPromptText("Her satıra bir işlem yazın");
        TextArea aciklama = new TextArea(r.getAciklama() == null ? "" : "Müşteri şikâyeti: " + r.getAciklama());
        aciklama.setPrefRowCount(2);
        aciklama.setWrapText(true);
        TextField maliyet = new TextField();
        maliyet.setPromptText("ör. 1500 veya 1.500,00");

        GridPane form = FormYardimcisi.formIzgarasi();
        FormYardimcisi.satirEkle(form, "Randevu", new Label(r.getTarihMetni() + " " + r.getSaatMetni()
                + " · " + r.getMusteriAdSoyad() + " · " + r.getPlaka()));
        FormYardimcisi.satirEkle(form, "Atanan personel *", personel);
        FormYardimcisi.satirEkle(form, "Yapılacak işlemler *", islemler);
        FormYardimcisi.satirEkle(form, "Açıklama", aciklama);
        FormYardimcisi.satirEkle(form, "Tahmini maliyet *", maliyet);

        return FormYardimcisi.formPenceresi("İş Emri Oluştur", form, "Oluştur",
                () -> service.olustur(r.getId(), personel.getValue(), islemler.getText(),
                        aciklama.getText(), maliyet.getText()));
    }

    /** İş emri düzenleme (yalnızca durumu izin veriyorsa). */
    public static boolean duzenlemeFormu(IsEmri ie, IsEmriService service) {
        ComboBox<Kullanici> personel = personelSecici(service);
        personel.getItems().stream().filter(p -> ie.getPersonelId() != null && p.getId() == ie.getPersonelId())
                .findFirst().ifPresent(personel::setValue);
        TextArea islemler = new TextArea(ie.getIslemlerMetni());
        islemler.setPrefRowCount(4);
        TextArea aciklama = new TextArea(ie.getAciklama() == null ? "" : ie.getAciklama());
        aciklama.setPrefRowCount(2);
        aciklama.setWrapText(true);
        TextField maliyet = new TextField(String.format(Locale.forLanguageTag("tr-TR"), "%.2f", ie.getTahminiMaliyet()));

        GridPane form = FormYardimcisi.formIzgarasi();
        FormYardimcisi.satirEkle(form, "İş emri", new Label(ie.getNo() + " · " + ie.getPlaka() + " · " + ie.getDurumAdi()));
        FormYardimcisi.satirEkle(form, "Atanan personel *", personel);
        FormYardimcisi.satirEkle(form, "Yapılacak işlemler *", islemler);
        FormYardimcisi.satirEkle(form, "Açıklama", aciklama);
        FormYardimcisi.satirEkle(form, "Tahmini maliyet *", maliyet);

        return FormYardimcisi.formPenceresi("İş Emrini Düzenle", form, "Kaydet",
                () -> service.guncelle(ie.getId(), personel.getValue(), islemler.getText(),
                        aciklama.getText(), maliyet.getText()));
    }

    /** STRATEGY: ücretlendirme türü seçilerek tamamlama; tutar canlı olarak önizlenir. */
    public static boolean tamamlamaFormu(IsEmri ie, IsEmriService service) {
        ComboBox<UcretHesaplamaStratejisi> strateji = new ComboBox<>(
                FXCollections.observableArrayList(service.ucretStratejileri()));
        strateji.setMaxWidth(Double.MAX_VALUE);
        strateji.getItems().stream().filter(s -> s instanceof StandartUcretStratejisi).findFirst()
                .ifPresent(strateji::setValue);
        TextField iscilik = new TextField();
        iscilik.setPromptText("ör. 1000");
        TextField parca = new TextField("0");
        String bosOnizleme = "İşçilik: -\nParça/malzeme: -\nİndirim: -\nKDV (%20): -\nTOPLAM: -";
        Label onizleme = new Label(bosOnizleme);
        onizleme.getStyleClass().add("ucret-onizleme");
        onizleme.setMaxWidth(Double.MAX_VALUE);
        onizleme.setMinHeight(Region.USE_PREF_SIZE);

        Runnable guncelle = () -> {
            UcretHesabi h = service.ucretOnizle(strateji.getValue(), iscilik.getText(), parca.getText());
            onizleme.setText(h == null ? bosOnizleme : h.dokum());
            if (onizleme.getScene() != null && onizleme.getScene().getWindow() != null) {
                onizleme.getScene().getWindow().sizeToScene();
            }
        };
        strateji.valueProperty().addListener((o, e, y) -> guncelle.run());
        iscilik.textProperty().addListener((o, e, y) -> guncelle.run());
        parca.textProperty().addListener((o, e, y) -> guncelle.run());

        GridPane form = FormYardimcisi.formIzgarasi();
        FormYardimcisi.satirEkle(form, "İş emri", new Label(ie.getNo() + " · " + ie.getPlaka()
                + " · tahmini " + ie.getTahminiMaliyetMetni()));
        FormYardimcisi.satirEkle(form, "Ücretlendirme *", strateji);
        FormYardimcisi.satirEkle(form, "İşçilik ücreti *", iscilik);
        FormYardimcisi.satirEkle(form, "Parça / malzeme *", parca);
        FormYardimcisi.satirEkle(form, "Hesaplanan", onizleme);

        return FormYardimcisi.formPenceresi("İş Emrini Tamamla", form, "Tamamla",
                () -> service.tamamla(ie.getId(), strateji.getValue(), iscilik.getText(), parca.getText()));
    }

    private static ComboBox<Kullanici> personelSecici(IsEmriService service) {
        ComboBox<Kullanici> c = new ComboBox<>(FXCollections.observableArrayList(service.atanabilirPersonel()));
        c.setMaxWidth(Double.MAX_VALUE);
        c.setPromptText("Personel seçiniz");
        c.setConverter(new StringConverter<>() {
            @Override public String toString(Kullanici k) { return k == null ? "" : k.getAdSoyad(); }
            @Override public Kullanici fromString(String s) { return null; }
        });
        return c;
    }
}
