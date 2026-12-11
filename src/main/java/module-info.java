module com.example.ironpeakgym {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.example.ironpeakgym to javafx.fxml;
    opens com.example.ironpeakgym.controller to javafx.fxml;
    opens com.example.ironpeakgym.modelo to javafx.base;
    exports com.example.ironpeakgym;
}
