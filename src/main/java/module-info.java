module cl.duoc.ecoprint {
    requires javafx.controls;
    requires javafx.fxml;


    opens cl.duoc.ecoprint to javafx.fxml;
    exports cl.duoc.ecoprint;
}