package com.queriosity.application.controller.VolunteerGroupEdit;

import com.queriosity.application.model.Service;
import com.queriosity.application.model.VolunteerGroup;
import com.queriosity.application.model.dao.impl.ServicesDAOImpl;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;

public class AddServiceController {

    @FXML
    private Button cancelButton;

    @FXML
    private Button confirmButton;

    @FXML
    private DatePicker datePicker;

    @FXML
    private Text groupTV;

    @FXML
    private TextField locationField;

    @FXML
    private TextField serviceNameFiled;

    @FXML
    private TextField serviceTypeField;

    @FXML
    private AnchorPane rootPane;


    VolunteerGroup volunteerGroup;

    public void setVolunteerGroup(VolunteerGroup volunteerGroup) {
        this.volunteerGroup = volunteerGroup;
//        groupTV.setText("Group: " + volunteerGroup.getGroupName());
    }

    @FXML
    void cancelAdd(ActionEvent event) {

        Platform.runLater(() -> {
            // Show confirmation popup
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Save New Service");
            alert.setHeaderText("Do you want to discard?");

            // Add custom buttons
            ButtonType saveButton = new ButtonType("Confirm");
            ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
            alert.getButtonTypes().setAll(saveButton, cancelButton);

            // Handle user response
            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == saveButton) {
                Stage stage = (Stage) rootPane.getScene().getWindow();
                stage.close();
            }
        });


    }



    @FXML
    void confirmAdd(ActionEvent event) {

        // Validate required inputs
        LocalDate date = datePicker.getValue();
        String location = locationField.getText();
        String serName = serviceNameFiled.getText();
        String serTypeInput = serviceTypeField.getText(); // currently not used

        if (serName == null || serName.isBlank() ||
                location == null || location.isBlank() ||
                date == null) {

            Alert errorAlert = new Alert(Alert.AlertType.ERROR);
            errorAlert.setTitle("Missing Input");
            errorAlert.setHeaderText("Required fields are empty.");
            errorAlert.setContentText("Please fill out service name, location, and start date.");
            errorAlert.showAndWait();
            return; // exit early
        }

        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirm");
            alert.setHeaderText("Save New Service");
            alert.setContentText("Would you like to save the new service?");

            ButtonType acceptButton = new ButtonType("Confirm");
            ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
            alert.getButtonTypes().setAll(acceptButton, cancelButton);

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == acceptButton) {
                // Setup DB connection (ideally should be injected, but for now ok)
                try (Connection connection = DriverManager.getConnection(
                        "jdbc:mysql://localhost:3306/queriosity", "root", "root")) {

                    ServicesDAOImpl servicesDAO = new ServicesDAOImpl(connection);

                    String serType = "t1"; // TODO: change or fetch dynamically
                    String serID = servicesDAO.generateNewServiceId();
                    String groupID = "g1"; // TODO: replace with actual group
                    String serStat = "Pending";

                    Service newService = new Service(
                            serID, serName, serType, location,
                            groupID, serStat, date, null
                    );

                    servicesDAO.createService(newService);

                    Stage stage = (Stage) rootPane.getScene().getWindow();
                    stage.close();

                } catch (SQLException e) {
                    e.printStackTrace();
                    Alert error = new Alert(Alert.AlertType.ERROR);
                    error.setHeaderText("Database Error");
                    error.setContentText("Could not save the service.");
                    error.showAndWait();
                }
            }
        });
    }


}
