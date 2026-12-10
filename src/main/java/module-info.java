module com.example.ironpeakgym {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.ironpeakgym to javafx.fxml;
    exports com.example.ironpeakgym;
}