module com.example.autodriveautomotora {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.example.autodriveautomotora to javafx.fxml;
    opens com.example.autodriveautomotora.controller to javafx.fxml;
    opens com.example.autodriveautomotora.model to javafx.base, javafx.fxml;

    exports com.example.autodriveautomotora;
    exports com.example.autodriveautomotora.controller;
    exports com.example.autodriveautomotora.model;
}
