package com.queriosity.application.controller.VolunteerGroupEdit;

import com.queriosity.application.controller.DataBaseConnectionController;
import com.queriosity.application.controller.HomepageController;
import com.queriosity.application.model.Service;
import com.queriosity.application.model.VolunteerGroup;
import com.queriosity.application.model.dao.ServicesDAO;
import com.queriosity.application.model.dao.impl.ServicesDAOImpl;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.TilePane;
import javafx.scene.text.Text;

import java.io.IOException;
import java.sql.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class EditServiceController {

    @FXML private Button toBackButton;
    @FXML private Button cancelButton;
    @FXML private DatePicker dateField;
    @FXML private TextField locationTextField;
    @FXML private TilePane participantsTilePane;
    @FXML private TilePane recipientsTilePane;
    @FXML private Button saveButton;
    @FXML private Text serviceHeader;
    @FXML private TextField serviceNameTextField;
    @FXML private MenuButton statusField;
    @FXML private Button viewAllParticipantsButton;
    @FXML private Button viewAllRecipientsButton;

    private HBox parentHBox;
    private Connection connection;
    private ServicesDAO servicesDAO;
    private Service service;
    private String dbServiceName;
    private String dbStatus;
    private String dbLocation;
    private LocalDate dbDate;
    private HomepageController homepageController;
    private VolunteerGroup volunteerGroup;

    public void setVolunteerGroup(VolunteerGroup volunteerGroup) {
        this.volunteerGroup = volunteerGroup;
    }

    public void setHomepageController(HomepageController homepageController) {
        this.homepageController = homepageController;
    }

    public void setParentHBox(HBox parentHBox) {this.parentHBox = parentHBox;}

    public void setService(Service service) {
        this.service = service;
    }

    public void initialize() {
        toBackButton.setOnAction(this::toBackView);
        cancelButton.setOnAction(this::cancelChanges);
        saveButton.setOnAction(this::saveChanges);
        viewAllParticipantsButton.setOnAction(this::toParticipantsView);
        viewAllRecipientsButton.setOnAction(this::toRecipientsView);

        connection = DataBaseConnectionController.getConnection();
        servicesDAO = new ServicesDAOImpl(connection);

//        if (service == null) {
//            showMessageDialog("Data Error", "Service data is not provided.",
//                    "Going back to the previous view.");
//            loadPreviousView();
//        } else {
//            loadServiceDataFromList();
//        }
    }

    public void loadServiceDataFromList() {
        dbServiceName = service.getServiceName();
        dbStatus = service.getService_status();
        dbLocation = service.getLocation();
        dbDate = service.getStartDate();

        serviceHeader.setText("Service: " + dbServiceName);
        serviceNameTextField.setText(dbServiceName);
        locationTextField.setText(dbLocation);
        dateField.setValue(dbDate);

        populateStatusMenuButton();
        statusField.setText(dbStatus);

        populateParticipantsTilePane();
        populateRecipientsTilePane();
    }

    private void populateStatusMenuButton() {
        if (connection != null) {
            statusField.getItems().clear();
            List<String> statuses = servicesDAO.getAllServiceStatuses();

            for (String status : statuses) {
                MenuItem menuItem = new MenuItem(status);
                menuItem.setOnAction(_ -> statusField.setText(status));
                statusField.getItems().add(menuItem);
            }
        }
    }

    private void populateParticipantsTilePane() {
        if (connection != null && service.getService_id() != null && !service.getService_id().isEmpty()) {
            participantsTilePane.getChildren().clear();
            List<String> participantNames = servicesDAO.getAllServiceParticipants(service.getService_id());

            for (String participantName : participantNames) {
                Label participantLabel = new Label(participantName);
                participantsTilePane.getChildren().add(participantLabel);
            }
        }
    }

    private void populateRecipientsTilePane() {
        if (connection != null && service.getService_id() != null && !service.getService_id().isEmpty()) {
            recipientsTilePane.getChildren().clear();

            List<String> recipientNames = servicesDAO.getAllServiceRecipients(service.getService_id());

            for (String recipientName : recipientNames) {
                Label recipientLabel = new Label(recipientName);
                recipientsTilePane.getChildren().add(recipientLabel);
            }
        }
    }

    private void toBackView(ActionEvent event) {
        if (isServiceEdited()) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Unsaved Changes");
            alert.setHeaderText("There are unsaved changes.");
            alert.setContentText("Are you sure you want to go back?");

            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    loadPreviousView();
                }
            });
        } else {
            loadPreviousView();
        }
    }

    private void cancelChanges(ActionEvent event) {
        showMessageDialog("Changes Cancelled", "Your changes have been cancelled.", "Going back to the previous view.");
        loadPreviousView();
    }

    private void saveChanges(ActionEvent event) {
        if (isServiceEdited()) {

            String currentServiceName = serviceNameTextField.getText();
            if (currentServiceName.length() > 100) {
                showWarningDialog("Exceeded Length Limit", "The entered service name is too long:", currentServiceName);
                return;
            }

            String currentLocation = locationTextField.getText();
            if (currentLocation.length() > 255) {
                showWarningDialog("Exceeded Length Limit", "The entered service location is too long:", currentLocation);
                return;
            }

            LocalDate currentDate = dateField.getValue();
            String currentStatus = statusField.getText();

            if (service != null) {
                service.setServiceName(currentServiceName);
                service.setStartDate(currentDate);
                service.setLocation(currentLocation);
                service.setService_status(currentStatus);

                try {
                    servicesDAO.updateService(service); // Use the DAO's updateService method
                    showMessageDialog("Changes Saved", "Your changes have been saved.", "Going back to the previous view.");
                    loadPreviousView();
                } catch (SQLException sqle) {
                    showErrorDialog("Database Error", "Error saving changes.", sqle.getMessage());
                }
            } else {
                showErrorDialog("Error", "Could not retrieve current service details.", "Unable to update.");
            }

        } else {
            showMessageDialog("No Changes", "No changes were made to this service.", "Please make changes before saving.");
        }
    }

    private void toParticipantsView(ActionEvent event) {
        //TODO: Implement participants view; pass connection and serviceID here
    }

    private void toRecipientsView(ActionEvent event) {
        //TODO: Implement recipients view; pass connection and serviceID here
    }

    private boolean isServiceEdited() {
        LocalDate currentDateValue = dateField.getValue();
        LocalDate originalDateValue = this.dbDate;

        return !serviceNameTextField.getText().equals(dbServiceName) ||
                !locationTextField.getText().equals(dbLocation) ||
                (!Objects.equals(currentDateValue, originalDateValue)) ||
                !statusField.getText().equals(dbStatus);
    }

    private void showErrorDialog(String title, String header, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showMessageDialog(String title, String header, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showWarningDialog(String title, String header, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void loadPreviousView() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/volunteergrp/editVolunteerGroup.fxml"));
            Parent editVolGrpServices = loader.load();
            EditVolunteerGroupController prevController = loader.getController();
            prevController.setHomepageController(homepageController);
            prevController.setVolunteerGroup(volunteerGroup);
            prevController.switchToServices(new ActionEvent());

            if (parentHBox != null) {
                parentHBox.getChildren().clear();
                parentHBox.getChildren().setAll(editVolGrpServices);
            } else {
                showMessageDialog("Navigation Error", "Parent container not set.", "Unable to go back.");
            }
        } catch (IOException ioe) {
            showMessageDialog("Load Error", "Error loading previous view.", "Please try again later. Error: " + ioe.getMessage());
        }
    }
}