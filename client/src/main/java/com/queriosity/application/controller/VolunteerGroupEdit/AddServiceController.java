package com.queriosity.application.controller.VolunteerGroupEdit;

import com.queriosity.application.controller.HomepageController;
import com.queriosity.application.model.Service;
import com.queriosity.application.model.ServiceType;
import com.queriosity.application.model.VolunteerGroup;
import com.queriosity.application.model.dao.impl.ServicesDAOImpl;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static javax.swing.JOptionPane.showMessageDialog;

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
    private ChoiceBox<ServiceType> serviceTypeField;

    @FXML
    private AnchorPane rootPane;

    private EditVolunteerGroupController editGroupController;

    ServicesDAOImpl servicesDAO = new ServicesDAOImpl();

    VolunteerGroup volunteerGroup;

    HomepageController homepageController;


    public void setHomepageController(HomepageController homepageController) {
        this.homepageController = homepageController;
    }

    public void setEditGroupController(EditVolunteerGroupController editGroupController) {
        this.editGroupController = editGroupController;
    }

    public void setVolunteerGroup(VolunteerGroup volunteerGroup) {
        this.volunteerGroup = volunteerGroup;
        groupTV.setText("Group: " + volunteerGroup.getGroupName());

    }

    @FXML
    public void loadServiceTypes() {
        List<ServiceType> serviceTypes = servicesDAO.getAllServiceTypes();

        if (serviceTypes != null && !serviceTypes.isEmpty()) {
            ObservableList<ServiceType> serviceTypesObservableList = FXCollections.observableArrayList(serviceTypes);
            serviceTypeField.setItems(serviceTypesObservableList);
        } else {
            System.out.println("No services found or error occurred.");
        }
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
                ServiceType selectedServiceType = serviceTypeField.getValue();
                if (selectedServiceType == null) {
                    Alert errorAlert = new Alert(Alert.AlertType.ERROR);
                    errorAlert.setTitle("Missing Input");
                    errorAlert.setHeaderText("Service type is not selected.");
                    errorAlert.setContentText("Please choose a service type.");
                    errorAlert.showAndWait();
                    return;
                }
                String serType = selectedServiceType.getServiceTypeId();

                String serID = servicesDAO.generateNewServiceId();
                String groupID = volunteerGroup.getGroup_id();
                String serStat = "Pending";

                Service newService = new Service(
                        serID, serName, serType, location,
                        groupID, serStat, date, null
                );

                try {
                    servicesDAO.createService(newService);
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }

                Stage stage = (Stage) rootPane.getScene().getWindow();
                stage.close();

                refreshEditPage();

            }

        });
    }

    public void refreshEditPage(){
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/volunteergrp/editVolunteerGroup.fxml"));
        Parent editVolGrpServices = null;
        try {
            editVolGrpServices = loader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        EditVolunteerGroupController prevController = loader.getController();
        prevController.setHomepageController(homepageController);
        prevController.setVolunteerGroup(volunteerGroup);
        prevController.switchToServices(new ActionEvent());

        HBox parentHBox = homepageController.gethBoxMainRight();

        if (parentHBox != null) {
            parentHBox.getChildren().clear();
            parentHBox.getChildren().setAll(editVolGrpServices);
        } else {
            System.out.println();
        }
    }
}

