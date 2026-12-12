package com.aracservis.controller;

import com.aracservis.exception.YetkisizErisimException;
import com.aracservis.model.Kullanici;
import com.aracservis.model.Yetki;
import com.aracservis.service.AuthService;
import com.aracservis.util.MesajKutusu;
import com.aracservis.util.SceneManager;
import com.aracservis.util.SessionManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Üç rolün ana ekranları için ortak controller (abstract).
 *
 * Ortak davranış: ekran açılırken rol yetkisini kontrol etme, üst bardaki kullanıcı
 * bilgisini doldurma, karşılama paneli, menü seçimi, orta alana alt ekran yükleme,
 * profil ekranı ve çıkış yapma. Rol ekranları yalnızca gerekli yetkiyi, karşılama
 * metnini ve kendi menü işlemlerini belirtir.
 */
public abstract class AnaEkranController {

    @FXML protected Label kullaniciAdiLabel;
    @FXML protected Label rolLabel;
    @FXML protected StackPane icerikAlani;
    @FXML protected VBox yanMenu;
    @FXML protected Button anaSayfaButon;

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
        ustBariGuncelle();
        menuyuIsaretle(anaSayfaButon);
        anaSayfaIcerigi();
    }

    // ---------- Menü işlemleri (tüm roller) ----------

    @FXML
    protected void anaSayfaGoster(ActionEvent e) {
        menuyuIsaretle(e.getSource());
        anaSayfaIcerigi();
    }

    @FXML
    protected void profilGoster(ActionEvent e) {
        ProfilController c = menuIcerigiAc(e, "profil.fxml");
        if (c != null) {
            c.setProfilGuncellendi(this::ustBariGuncelle);
        }
    }

    @FXML
    protected void cikisYap() {
        if (MesajKutusu.onayla("Oturumu kapatmak istediğinize emin misiniz?")) {
            authService.cikisYap();
            SceneManager.girisEkraninaGec();
        }
    }

    // ---------- Alt sınıfların kullandığı yardımcılar ----------

    /** Menü butonunu seçili gösterir ve FXML ekranını orta alana yükler; controller'ı döndürür. */
    protected <C> C menuIcerigiAc(ActionEvent e, String fxmlAdi) {
        try {
            SceneManager.Parca<C> parca = SceneManager.parcaYukle(fxmlAdi);
            menuyuIsaretle(e.getSource());
            icerikGoster(parca.kok());
            return parca.controller();
        } catch (YetkisizErisimException ex) {
            MesajKutusu.hata(ex.getMessage());
            return null;
        }
    }

    protected void icerikGoster(Node icerik) {
        icerikAlani.getChildren().setAll(icerik);
    }

    protected void ustBariGuncelle() {
        kullaniciAdiLabel.setText(kullanici.getAdSoyad());
        rolLabel.setText(kullanici.getRolAdi());
    }

    private void menuyuIsaretle(Object kaynak) {
        yanMenu.getChildren().forEach(n -> n.getStyleClass().remove("secili"));
        if (kaynak instanceof Node n) {
            n.getStyleClass().add("secili");
        }
    }

    private void anaSayfaIcerigi() {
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
}
