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

/** Müşteri kayıt ekranı. */
public class KayitController {

    @FXML private TextField adField;
    @FXML private TextField soyadField;
    @FXML private TextField emailField;
    @FXML private TextField telefonField;
    @FXML private PasswordField sifreField;
    @FXML private PasswordField sifreTekrarField;
    @FXML private Label hataLabel;

    private final AuthService authService = new AuthService();

    @FXML
    private void initialize() {
        hataGizle();
    }

    @FXML
    private void kayitOl() {
        hataGizle();
        try {
            Kullanici musteri = authService.musteriKaydet(
                    adField.getText(), soyadField.getText(), emailField.getText(),
                    telefonField.getText(), sifreField.getText(), sifreTekrarField.getText());
            LoginController login = SceneManager.girisEkraninaGec();
            if (login != null) {
                login.kayitSonrasiHazirla(musteri.getEmail());
            }
        } catch (IsKuraliException e) {
            hataLabel.setText(e.getMessage());
            hataLabel.setVisible(true);
            hataLabel.setManaged(true);
        } catch (VeriErisimException e) {
            MesajKutusu.hata("Kayıt sırasında veritabanı hatası oluştu: " + e.getMessage());
        }
    }

    @FXML
    private void giriseDon() {
        SceneManager.girisEkraninaGec();
    }

    private void hataGizle() {
        hataLabel.setVisible(false);
        hataLabel.setManaged(false);
    }
}
