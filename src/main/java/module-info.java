module com.example.teamqueriosityfinalproject {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.teamqueriosityfinalproject to javafx.fxml;
    exports com.example.teamqueriosityfinalproject;
}