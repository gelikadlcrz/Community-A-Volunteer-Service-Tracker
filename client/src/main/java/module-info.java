module client {
    requires java.sql;
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires javafx.base;
    requires java.rmi;
    requires mysql.connector.j;
    // requires java.datatransfer;
    requires java.desktop;

    opens com.queriosity.application to javafx.fxml, javafx.graphics;
    exports com.queriosity.application to javafx.fxml, javafx.graphics;

    opens com.queriosity.application.controller to javafx.fxml, javafx.graphics;
    exports com.queriosity.application.controller to javafx.fxml, javafx.graphics;
    exports com.queriosity.application.controller.VolunteerGroupTab to javafx.fxml, javafx.graphics;
    opens com.queriosity.application.controller.VolunteerGroupTab to javafx.fxml, javafx.graphics;

    exports com.queriosity.application.controller.VolunteerGroupEdit to javafx.fxml, javafx.graphics;
    opens com.queriosity.application.controller.VolunteerGroupEdit to javafx.fxml, javafx.graphics;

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