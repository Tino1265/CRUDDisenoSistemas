module com.mycompany.cruddisenosistemas {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires javafx.graphics;
    opens com.mycompany.cruddisenosistemas to javafx.fxml, javafx.base;
    exports com.mycompany.cruddisenosistemas;
}
