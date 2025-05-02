module server {
    requires common;
    requires java.sql;
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;

    opens com.queriosity to javafx.fxml, javafx.graphics;
    exports com.queriosity to javafx.fxml, javafx.graphics;

    exports com.queriosity.impl to javafx.fxml, javafx.graphics;
    opens com.queriosity.impl to javafx.fxml, javafx.graphics;


}