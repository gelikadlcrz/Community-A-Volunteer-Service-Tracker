package com.queriosity.application.controller.VolunteerGroupEdit;

import com.queriosity.application.model.Service;
import com.queriosity.application.model.VolunteerGroup;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.text.Text;
import javafx.stage.Stage;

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

        Platform.runLater(() -> {
            // Show confirmation popup
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirm");
            alert.setHeaderText("Save New Service");
            alert.setContentText("Would you like to save the new service?");

            // Add buttons
            ButtonType acceptButton = new ButtonType("Confirm");
            ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
            alert.getButtonTypes().setAll(acceptButton, cancelButton);

            // Handle button click
            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == acceptButton) {
                Service newService = new Service();

                Stage stage = (Stage) rootPane.getScene().getWindow();
                stage.close();
            }
        });

    }

}
