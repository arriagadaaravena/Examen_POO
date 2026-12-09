module cl.duoc.ecoprint {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;

    opens cl.duoc.ecoprint to javafx.fxml;
    opens cl.duoc.ecoprint.controller to javafx.fxml;
    exports cl.duoc.ecoprint;
}