package com.aracservis.controller;

import com.aracservis.exception.IsKuraliException;
import com.aracservis.exception.VeriErisimException;
import com.aracservis.model.Kullanici;
import com.aracservis.service.ProfilService;
import com.aracservis.util.FormMesaji;
import com.aracservis.util.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/** Profil görüntüleme/güncelleme ve şifre değiştirme ekranı (tüm roller). */
public class ProfilController {

    @FXML private TextField adField;
    @FXML private TextField soyadField;
    @FXML private TextField emailField;
    @FXML private TextField telefonField;
    @FXML private Label rolLabel;
    @FXML private Label profilMesaj;

    @FXML private PasswordField mevcutSifreField;
    @FXML private PasswordField yeniSifreField;
    @FXML private PasswordField yeniSifreTekrarField;
    @FXML private Label sifreMesaj;

    private final ProfilService profilService = new ProfilService();
    private Runnable profilGuncellendi = () -> { };

    @FXML
    private void initialize() {
        FormMesaji.gizle(profilMesaj);
        FormMesaji.gizle(sifreMesaj);
        formuDoldur();
    }

    /** Ana ekran, üst bardaki ad-soyadı yenilemek için bunu verir. */
    public void setProfilGuncellendi(Runnable geriCagri) {
        this.profilGuncellendi = geriCagri;
    }

    @FXML
    private void profiliKaydet() {
        try {
            profilService.profilGuncelle(adField.getText(), soyadField.getText(),
                    emailField.getText(), telefonField.getText());
            formuDoldur();
            profilGuncellendi.run();
            FormMesaji.basari(profilMesaj, "Profil bilgileriniz güncellendi.");
        } catch (IsKuraliException | VeriErisimException e) {
            FormMesaji.hata(profilMesaj, e.getMessage());
        }
    }

    @FXML
    private void sifreyiDegistir() {
        try {
            profilService.sifreDegistir(mevcutSifreField.getText(), yeniSifreField.getText(),
                    yeniSifreTekrarField.getText());
            FormMesaji.basari(sifreMesaj, "Şifreniz değiştirildi.");
        } catch (IsKuraliException | VeriErisimException e) {
            FormMesaji.hata(sifreMesaj, e.getMessage());
        } finally {
            mevcutSifreField.clear();
            yeniSifreField.clear();
            yeniSifreTekrarField.clear();
        }
    }

    @FXML
    private void vazgec() {
        formuDoldur();
        FormMesaji.gizle(profilMesaj);
    }

    private void formuDoldur() {
        Kullanici k = SessionManager.getInstance().getAktifKullanici();
        adField.setText(k.getAd());
        soyadField.setText(k.getSoyad());
        emailField.setText(k.getEmail());
        telefonField.setText(k.getTelefon());
        rolLabel.setText(k.getRolAdi());
    }
}
