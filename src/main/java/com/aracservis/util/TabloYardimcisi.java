package com.aracservis.util;

import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.function.Consumer;
import java.util.function.Function;

/** TableView sütunlarını kurmak için ortak yardımcı metotlar. */
public final class TabloYardimcisi {

    private TabloYardimcisi() { }

    /** Model sınıfındaki getter'a bağlı basit sütun (ör. "plaka" → getPlaka()). */
    public static <S, T> void bagla(TableColumn<S, T> sutun, String ozellik) {
        sutun.setCellValueFactory(new PropertyValueFactory<>(ozellik));
    }

    /**
     * Durum sütununu renkli rozet olarak gösterir.
     * stilSecici, satırdaki nesneye göre CSS sınıfını (ör. "rozet-bekliyor") döndürür.
     */
    public static <S> void rozetSutunu(TableColumn<S, String> sutun, Function<S, String> stilSecici) {
        sutun.setCellFactory(kolon -> new TableCell<>() {
            @Override
            protected void updateItem(String metin, boolean bos) {
                super.updateItem(metin, bos);
                S satir = bos ? null : getTableRow().getItem();
                if (bos || metin == null || satir == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                Label rozet = new Label(metin);
                rozet.getStyleClass().addAll("rozet", stilSecici.apply(satir));
                setGraphic(rozet);
                setText(null);
            }
        });
    }

    /** Satıra çift tıklandığında işlem yapar (ör. detay göster). */
    public static <S> void ciftTiklama(TableView<S> tablo, Consumer<S> islem) {
        tablo.setRowFactory(t -> {
            TableRow<S> satir = new TableRow<>();
            satir.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !satir.isEmpty()) {
                    islem.accept(satir.getItem());
                }
            });
            return satir;
        });
    }
}
