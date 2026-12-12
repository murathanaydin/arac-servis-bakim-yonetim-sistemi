package com.aracservis.util;

import com.aracservis.MainApp;
import com.aracservis.controller.LoginController;
import com.aracservis.exception.YetkisizErisimException;
import com.aracservis.model.Kullanici;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * Ekranlar (FXML) arasında geçişi yönetir. Uygulamada tek pencere ve tek Scene vardır;
 * ekran değiştirirken yalnızca Scene'in kök düğümü değiştirilir, böylece pencere boyutu korunur.
 */
public final class SceneManager {

    private static final String VIEW_KLASORU = "/com/aracservis/view/";
    private static final String CSS = "/com/aracservis/css/style.css";
    private static final String UYGULAMA_ADI = "Araç Servis ve Bakım Yönetim Sistemi";

    private static Stage anaPencere;

    private SceneManager() { }

    public static void baslat(Stage pencere) {
        anaPencere = pencere;
        anaPencere.setMinWidth(900);
        anaPencere.setMinHeight(600);
    }

    public static Stage anaPencere() {
        return anaPencere;
    }

    /** Açılır pencerelerin de aynı görünümü kullanması için CSS adresi. */
    public static String cssAdresi() {
        return kaynak(CSS).toExternalForm();
    }

    public static LoginController girisEkraninaGec() {
        return ekranaGec("login.fxml", "Giriş");
    }

    /**
     * Hangi ana ekranın açılacağını kullanıcı nesnesinin kendisi söyler (çok biçimlilik):
     * Musteri → musteri-ana.fxml, ServisPersoneli → personel-ana.fxml, Yonetici → yonetici-ana.fxml
     */
    public static void anaEkranaGec(Kullanici kullanici) {
        ekranaGec(kullanici.getAnaEkranFxml(), kullanici.getRolAdi() + " Paneli");
    }

    /** FXML'i yükler, pencereye yerleştirir ve ekranın controller'ını döndürür. */
    public static <T> T ekranaGec(String fxmlAdi, String baslik) {
        try {
            FXMLLoader loader = loaderOlustur(fxmlAdi);
            Parent kok = loader.load();
            Scene sahne = anaPencere.getScene();
            if (sahne == null) {
                sahne = new Scene(kok, 1100, 700);
                sahne.getStylesheets().add(kaynak(CSS).toExternalForm());
                anaPencere.setScene(sahne);
            } else {
                sahne.setRoot(kok);
            }
            anaPencere.setTitle(UYGULAMA_ADI + " – " + baslik);
            return loader.getController();
        } catch (IOException | RuntimeException e) {
            YetkisizErisimException yetkiHatasi = yetkiHatasiBul(e);
            if (yetkiHatasi != null) {
                // Rolün erişemeyeceği bir ekran açılmaya çalışıldı: oturumu kapat, girişe dön
                MesajKutusu.hata(yetkiHatasi.getMessage());
                SessionManager.getInstance().oturumKapat();
                if (!"login.fxml".equals(fxmlAdi)) {
                    girisEkraninaGec();
                }
                return null;
            }
            throw new IllegalStateException("Ekran yüklenemedi: " + fxmlAdi, e);
        }
    }

    /** Yüklenen alt ekran: kök düğüm ve controller'ı. */
    public record Parca<C>(Parent kok, C controller) { }

    /** Ana ekranın orta alanına yerleştirilecek alt ekranları (ör. profil, araçlarım) yükler. */
    public static <C> Parca<C> parcaYukle(String fxmlAdi) {
        try {
            FXMLLoader loader = loaderOlustur(fxmlAdi);
            Parent kok = loader.load();
            return new Parca<>(kok, loader.getController());
        } catch (IOException | RuntimeException e) {
            YetkisizErisimException yetkiHatasi = yetkiHatasiBul(e);
            if (yetkiHatasi != null) {
                throw yetkiHatasi;
            }
            throw new IllegalStateException("Ekran yüklenemedi: " + fxmlAdi, e);
        }
    }

    private static FXMLLoader loaderOlustur(String fxmlAdi) {
        return new FXMLLoader(kaynak(VIEW_KLASORU + fxmlAdi));
    }

    private static URL kaynak(String yol) {
        URL url = MainApp.class.getResource(yol);
        if (url == null) {
            throw new IllegalStateException("Kaynak bulunamadı: " + yol);
        }
        return url;
    }

    private static YetkisizErisimException yetkiHatasiBul(Throwable t) {
        while (t != null) {
            if (t instanceof YetkisizErisimException y) {
                return y;
            }
            t = t.getCause();
        }
        return null;
    }
}
