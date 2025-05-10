package com.queriosity.application.controller.VolunteerGroupEdit;

import com.queriosity.application.model.Service;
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
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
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

    public void setParentHBox(HBox parentHBox) {this.parentHBox = parentHBox;}

    public void setConnection(Connection connection) {
        this.connection = connection;
    }

    public void setService(Service service) {
        this.service = service;
    }

    public void initialize() {
        toBackButton.setOnAction(this::toBackView);
        cancelButton.setOnAction(this::cancelChanges);
        saveButton.setOnAction(this::saveChanges);
        viewAllParticipantsButton.setOnAction(this::toParticipantsView);
        viewAllRecipientsButton.setOnAction(this::toRecipientsView);

        servicesDAO = new ServicesDAOImpl(connection);

        if (service == null) {
            showMessageDialog("Data Error", "Service data is not provided.",
                    "Going back to the previous view.");
            loadPreviousView();
        } else {
            loadServiceDataFromList();
        }
    }

    private void loadServiceDataFromList() {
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
            List<String> statuses = new ArrayList<>();

            String sql = "SELECT DISTINCT service_status FROM services";
            try (Statement stmt = connection.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
                statusField.getItems().clear();

                while (rs.next()) {
                    String statusOption = rs.getString("service_status");
                    statuses.add(statusOption);
                    MenuItem menuItem = new MenuItem(statusOption);
                    menuItem.setOnAction(_ -> statusField.setText(statusOption));
                    statusField.getItems().add(menuItem);
                }
            } catch (SQLException sqle) {
                showMessageDialog("Database Error", "Error loading statuses.", sqle.getMessage());
            }
        }
    }

    private void populateParticipantsTilePane() {
        if (connection != null && service.getService_id() != null && !service.getService_id().isEmpty()) {
            participantsTilePane.getChildren().clear();

            String sql = "SELECT CONCAT(firstname, ' ', lastname) AS full_name FROM volunteers JOIN participation_records USING (volunteer_id) JOIN services USING (service_id) WHERE service_id = ?";
            try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                pstmt.setString(1, service.getService_id());
                ResultSet rs = pstmt.executeQuery();

                while (rs.next()) {
                    String participantName = rs.getString("participant_name");
                    Label participantLabel = new Label(participantName);
                    participantsTilePane.getChildren().add(participantLabel);
                }
            } catch (SQLException sqle) {
                showMessageDialog("Database Error", "Error loading participants.", sqle.getMessage());
            }
        }
    }

    private void populateRecipientsTilePane() {
        if (connection != null && service.getService_id() != null && !service.getService_id().isEmpty()) {
            recipientsTilePane.getChildren().clear();

            String sql = "SELECT recipient_name FROM recipients JOIN service_details USING (recipient_id) JOIN services USING (service_id) WHERE service_id = ?";
            try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                pstmt.setString(1, service.getService_id());
                ResultSet rs = pstmt.executeQuery();

                while (rs.next()) {
                    //TODO: Update when recipient-tile is created
                    String recipientName = rs.getString("recipient_name");
                    Label recipientLabel = new Label(recipientName);
                    recipientsTilePane.getChildren().add(recipientLabel);
                }
            } catch (SQLException sqle) {
                showMessageDialog("Database Error", "Error loading recipients.", sqle.getMessage());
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
                showMessageDialog("Exceeded Length Limit", "The entered service name is too long:", currentServiceName);
                return;
            }

            String currentLocation = locationTextField.getText();
            if (currentLocation.length() > 255) {
                showMessageDialog("Exceeded Length Limit", "The entered service location is too long:", currentLocation);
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
                    showMessageDialog("Database Error", "Error saving changes.", sqle.getMessage());
                }
            } else {
                showMessageDialog("Error", "Could not retrieve current service details.", "Unable to update.");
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

    private void showMessageDialog(String title, String header, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void loadPreviousView() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/volunteergrp/editVolunteerGroup-services.fxml"));
            Parent editVolGrpServices = loader.load();
            EditVolunteerGroupServices prevController = loader.getController();

            if (parentHBox != null) {
                parentHBox.getChildren().setAll(editVolGrpServices);
            } else {
                showMessageDialog("Navigation Error", "Parent container not set.", "Unable to go back.");
            }
        } catch (IOException ioe) {
            showMessageDialog("Load Error", "Error loading previous view.", "Please try again later. Error: " + ioe.getMessage());
        }
    }
}