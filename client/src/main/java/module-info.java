module client {
    requires com.gluonhq.charm.glisten;
    requires java.sql;
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires common;

    opens com.queriosity.volunteer to javafx.fxml, javafx.graphics;
    exports com.queriosity.volunteer to javafx.fxml, javafx.graphics;

    opens com.queriosity.volunteergrplead to javafx.fxml, javafx.graphics;
    exports com.queriosity.volunteergrplead to javafx.fxml, javafx.graphics;
}