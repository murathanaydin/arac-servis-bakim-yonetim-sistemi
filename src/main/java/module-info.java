module com.aracservis {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.xerial.sqlitejdbc;

    // FXML controller'larına JavaFX'in erişebilmesi için
    opens com.aracservis to javafx.fxml;
    opens com.aracservis.controller to javafx.fxml;
    // TableView'in model alanlarını okuyabilmesi için (sonraki adımlar)
    opens com.aracservis.model to javafx.base;

    exports com.aracservis;
}
