package com.aracservis.controller;

import com.aracservis.exception.IsKuraliException;
import com.aracservis.exception.VeriErisimException;
import com.aracservis.model.Kullanici;
import com.aracservis.service.AuthService;
import com.aracservis.util.MesajKutusu;
import com.aracservis.util.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/** Giriş ekranı. Başarılı girişte kullanıcı rolüne uygun ana ekrana yönlendirilir. */
public class LoginController {

    @FXML private TextField emailField;
    @FXML private PasswordField sifreField;
    @FXML private Label mesajLabel;

    private final AuthService authService = new AuthService();

    @FXML
    private void initialize() {
        mesajGizle();
    }

    @FXML
    private void girisYap() {
        mesajGizle();
        try {
            Kullanici kullanici = authService.girisYap(emailField.getText(), sifreField.getText());
            SceneManager.anaEkranaGec(kullanici);
        } catch (IsKuraliException e) {
            hataGoster(e.getMessage());
            sifreField.clear();
        } catch (VeriErisimException e) {
            MesajKutusu.hata("Veritabanı hatası: " + e.getMessage());
        }
    }

    @FXML
    private void kayitEkraninaGec() {
        SceneManager.ekranaGec("kayit.fxml", "Müşteri Kaydı");
    }

    /** Kayıttan sonra giriş ekranına dönüldüğünde çağrılır. */
    public void kayitSonrasiHazirla(String email) {
        emailField.setText(email);
        sifreField.requestFocus();
        mesajLabel.getStyleClass().setAll("label", "basari-mesaji");
        mesajLabel.setText("Kaydınız oluşturuldu. Şifrenizle giriş yapabilirsiniz.");
        mesajLabel.setVisible(true);
        mesajLabel.setManaged(true);
    }

    private void hataGoster(String mesaj) {
        mesajLabel.getStyleClass().setAll("label", "hata-mesaji");
        mesajLabel.setText(mesaj);
        mesajLabel.setVisible(true);
        mesajLabel.setManaged(true);
    }

    private void mesajGizle() {
        mesajLabel.setVisible(false);
        mesajLabel.setManaged(false);
    }
}
