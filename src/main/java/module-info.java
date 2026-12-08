module cl.duoc.ecoprint {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens cl.duoc.ecoprint to javafx.fxml;
    exports cl.duoc.ecoprint;
}