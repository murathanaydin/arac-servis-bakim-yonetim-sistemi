package com.aracservis.controller;

import com.aracservis.model.Kullanici;
import com.aracservis.model.Yetki;
import com.aracservis.service.AuthService;
import com.aracservis.util.MesajKutusu;
import com.aracservis.util.SceneManager;
import com.aracservis.util.SessionManager;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Üç rolün ana ekranları için ortak controller (abstract).
 *
 * Ortak davranış: ekran açılırken rol yetkisini kontrol etme, üst bardaki kullanıcı
 * bilgisini doldurma, karşılama paneli, orta alana alt ekran yükleme ve çıkış yapma.
 * Rol ekranları yalnızca gerekli yetkiyi ve karşılama metnini belirtir.
 */
public abstract class AnaEkranController {

    @FXML protected Label kullaniciAdiLabel;
    @FXML protected Label rolLabel;
    @FXML protected StackPane icerikAlani;

    protected Kullanici kullanici;
    private final AuthService authService = new AuthService();

    /** Bu ana ekranı açabilmek için gereken yetki (rol bazlı erişim kontrolü). */
    protected abstract Yetki getGerekliYetki();

    /** Karşılama panelinde role özel gösterilecek açıklama. */
    protected abstract String getKarsilamaMetni();

    @FXML
    public final void initialize() {
        // Yetkisi yoksa YetkisizErisimException fırlar, SceneManager girişe yönlendirir.
        kullanici = SessionManager.getInstance().yetkiGerektir(getGerekliYetki());
        kullaniciAdiLabel.setText(kullanici.getAdSoyad());
        rolLabel.setText(kullanici.getRolAdi());
        anaSayfaGoster();
    }

    @FXML
    protected void anaSayfaGoster() {
        Label baslik = new Label("Hoş geldiniz, " + kullanici.getAd() + "!");
        baslik.getStyleClass().add("sayfa-basligi");

        Label aciklama = new Label(getKarsilamaMetni());
        aciklama.setWrapText(true);
        aciklama.getStyleClass().add("aciklama");

        Label bilgi = new Label("E-posta: " + kullanici.getEmail()
                + "\nTelefon: " + kullanici.getTelefon()
                + "\nRol: " + kullanici.getRolAdi());
        bilgi.getStyleClass().add("bilgi-metni");

        VBox kart = new VBox(14, baslik, aciklama, bilgi);
        kart.getStyleClass().add("kart");
        kart.setMaxWidth(640);
        kart.setMaxHeight(Double.NEGATIVE_INFINITY);
        StackPane.setAlignment(kart, Pos.TOP_LEFT);

        icerikGoster(kart);
    }

    /** Orta alana FXML'den yüklenen bir alt ekran yerleştirir (sonraki adımlarda kullanılacak). */
    protected void icerikYukle(String fxmlAdi) {
        icerikGoster(SceneManager.parcaYukle(fxmlAdi));
    }

    protected void icerikGoster(Node icerik) {
        icerikAlani.getChildren().setAll(icerik);
    }

    @FXML
    protected void cikisYap() {
        if (MesajKutusu.onayla("Oturumu kapatmak istediğinize emin misiniz?")) {
            authService.cikisYap();
            SceneManager.girisEkraninaGec();
        }
    }
}
