module com.aracservis {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.xerial.sqlitejdbc;

    // FXML controller'larına JavaFX'in erişebilmesi için
    opens com.aracservis to javafx.fxml;
    // Not: controller ve model paketleri içine sınıf eklendikçe (Adım 2)
    // buraya "opens com.aracservis.controller to javafx.fxml;" ve
    // "opens com.aracservis.model to javafx.base;" satırları eklenecek.

    exports com.aracservis;
}
