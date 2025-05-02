module client {
    requires java.sql;
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires common;

    opens com.queriosity.volunteer to javafx.fxml, javafx.graphics;
    exports com.queriosity.volunteer to javafx.fxml, javafx.graphics;

    opens com.queriosity.volunteergrplead to javafx.fxml, javafx.graphics;
    exports com.queriosity.volunteergrplead to javafx.fxml, javafx.graphics;

    opens com.queriosity.controller to javafx.fxml, javafx.graphics;
    exports com.queriosity.controller to javafx.fxml, javafx.graphics;

    opens com.queriosity.volunteergrplead.controller to javafx.fxml, javafx.graphics;
    exports com.queriosity.volunteergrplead.controller to javafx.fxml, javafx.graphics;

//    uncomment if naglagay kayo ng laman sa directories na to
//    opens com.queriosity.volunteer.controller to javafx.fxml, javafx.graphics;
//    exports com.queriosity.volunteer.controller to javafx.fxml, javafx.graphics;
//
//    opens com.queriosity.volunteer.view to javafx.fxml, javafx.graphics;
//    exports com.queriosity.volunteer.view to javafx.fxml, javafx.graphics;
//
//    opens com.queriosity.volunteer.view to javafx.fxml, javafx.graphics;
//    exports com.queriosity.volunteer.view to javafx.fxml, javafx.graphics;

}