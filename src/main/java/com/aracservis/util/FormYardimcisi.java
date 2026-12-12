package com.aracservis.util;

import com.aracservis.exception.IsKuraliException;
import com.aracservis.exception.VeriErisimException;
import com.aracservis.exception.YetkisizErisimException;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.Optional;
import java.util.function.Function;

/** Açılır form pencereleri ve randevu takvimi için ortak yardımcılar. */
public final class FormYardimcisi {

    private FormYardimcisi() { }

    /** Etiket + alan satırlarından oluşan form ızgarası. */
    public static GridPane formIzgarasi() {
        GridPane g = new GridPane();
        g.setHgap(12);
        g.setVgap(8);
        ColumnConstraints etiket = new ColumnConstraints();
        etiket.setMinWidth(110);
        ColumnConstraints alan = new ColumnConstraints();
        alan.setHgrow(Priority.ALWAYS);
        alan.setPrefWidth(280);
        g.getColumnConstraints().addAll(etiket, alan);
        return g;
    }

    public static void satirEkle(GridPane g, String etiket, Node alan) {
        Label l = new Label(etiket);
        l.getStyleClass().add("alan-etiketi");
        int satir = g.getRowCount();
        g.add(l, 0, satir);
        g.add(alan, 1, satir);
    }

    /**
     * Kaydet / Vazgeç butonlu form penceresi açar.
     * Kaydet'e basıldığında kaydetIslemi çalışır; iş kuralı hatası olursa pencere KAPANMAZ,
     * hata mesajı formun altında gösterilir. Kayıt başarılıysa true döner.
     */
    public static boolean formPenceresi(String baslik, Node formIcerigi, String kaydetMetni, Runnable kaydetIslemi) {
        Dialog<ButtonType> d = new Dialog<>();
        d.setTitle(baslik);
        d.setHeaderText(baslik);
        if (SceneManager.anaPencere() != null) {
            d.initOwner(SceneManager.anaPencere());
        }
        d.getDialogPane().getStylesheets().add(SceneManager.cssAdresi());
        d.getDialogPane().getStyleClass().add("form-penceresi");

        Label hata = new Label();
        hata.setMaxWidth(420);
        FormMesaji.gizle(hata);
        VBox icerik = new VBox(12, formIcerigi, hata);
        d.getDialogPane().setContent(icerik);

        ButtonType kaydet = new ButtonType(kaydetMetni, ButtonBar.ButtonData.OK_DONE);
        ButtonType vazgec = new ButtonType("Vazgeç", ButtonBar.ButtonData.CANCEL_CLOSE);
        d.getDialogPane().getButtonTypes().addAll(vazgec, kaydet);
        Button kaydetButon = (Button) d.getDialogPane().lookupButton(kaydet);
        kaydetButon.getStyleClass().add("birincil-buton");

        kaydetButon.addEventFilter(ActionEvent.ACTION, olay -> {
            try {
                kaydetIslemi.run();
            } catch (IsKuraliException | YetkisizErisimException | VeriErisimException e) {
                FormMesaji.hata(hata, e.getMessage());
                d.getDialogPane().getScene().getWindow().sizeToScene();
                olay.consume(); // pencere kapanmasın
            }
        });

        Optional<ButtonType> sonuc = d.showAndWait();
        return sonuc.isPresent() && sonuc.get() == kaydet;
    }

    /** Randevu takvimi: kurala uymayan günler (geçmiş, Pazar, 60 günden sonrası) seçilemez. */
    public static void randevuTakvimi(DatePicker takvim, Function<LocalDate, String> uygunDegilMesaji) {
        takvim.setEditable(false);
        takvim.setDayCellFactory(p -> new DateCell() {
            @Override
            public void updateItem(LocalDate gun, boolean bos) {
                super.updateItem(gun, bos);
                if (!bos && gun != null && uygunDegilMesaji.apply(gun) != null) {
                    setDisable(true);
                    getStyleClass().add("kapali-gun");
                }
            }
        });
    }
}
