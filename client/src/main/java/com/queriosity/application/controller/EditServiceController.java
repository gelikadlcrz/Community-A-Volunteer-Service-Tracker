package com.queriosity.application.controller;

import com.queriosity.application.model.Service;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.TilePane;
import javafx.scene.text.Text;
import javafx.stage.Stage;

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

    private Connection connection;
    private List<Service> services;
    private String serviceID;
    private String dbServiceName;
    private String dbStatus;
    private String dbLocation;
    private LocalDate dbDate;

    public void setConnection(Connection connection) {
        this.connection = connection;
    }

    public void setServices(List<Service> services){
        this.services = services;
    }

    public void setServiceID(String serviceID) {
        this.serviceID = serviceID;
    }

    public void initialize() {
        toBackButton.setOnAction(this::toBackView);
        cancelButton.setOnAction(this::cancelChanges);
        saveButton.setOnAction(this::saveChanges);
        viewAllParticipantsButton.setOnAction(this::toParticipantsView);
        viewAllRecipientsButton.setOnAction(this::toRecipientsView);

        if (serviceID != null && !serviceID.isEmpty() && services != null) {
            loadServiceDataFromList();
        } else if (serviceID != null && !serviceID.isEmpty()) {
            showMessageDialog("Data Error", "Services list is not provided.",
                    "Going back to the previous view.");
            loadPreviousView();
        }
    }

    private void loadServiceDataFromList() {
        Service currentService = null;
        for (Service service : services) {
            if (service.getService_id().equals(serviceID)) {
                currentService = service;
                break;
            }
        }

        if (currentService != null) {
            dbServiceName = currentService.getServiceName();
            dbStatus = currentService.getService_status();
            dbLocation = currentService.getLocation();
            dbDate = currentService.getStartDate();

            serviceHeader.setText("Service: " + dbServiceName);
            serviceNameTextField.setText(dbServiceName);
            locationTextField.setText(dbLocation);
            dateField.setValue(dbDate);

            populateStatusMenuButton();
            statusField.setText(dbStatus);

            populateParticipantsTilePane();
            populateRecipientsTilePane();
        } else {
            showMessageDialog("Service Missing", "Service with ID '" + serviceID + "' not found in the database.",
                    "Going back to the previous view.");
            loadPreviousView();
        }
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
        if (connection != null && serviceID != null && !serviceID.isEmpty()) {
            participantsTilePane.getChildren().clear();

            String sql = "SELECT CONCAT(firstname, ' ', lastname) AS full_name FROM volunteers JOIN participation_records USING (volunteer_id) JOIN services USING (service_id) WHERE service_id = 's1'";
            try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                pstmt.setString(1, serviceID);
                ResultSet rs = pstmt.executeQuery();

                while (rs.next()) {
                    //TODO: Update when participant-tile is created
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
        if (connection != null && serviceID != null && !serviceID.isEmpty()) {
            recipientsTilePane.getChildren().clear();

            String sql = "SELECT recipient_name FROM recipients JOIN service_details USING (recipient_id) JOIN services USING (service_id) WHERE service_id = ?";
            try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                pstmt.setString(1, serviceID);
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
            String currentLocation = locationTextField.getText();
            LocalDate currentDate = dateField.getValue();
            String currentStatus = statusField.getText();
            Date updatedDate = currentDate != null ? Date.valueOf(currentDate) : null;

            String sql = "UPDATE services SET service_name = ?, service_status = ?, location = ?, startdate = ? WHERE service_id = ?";
            try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                pstmt.setString(1, currentServiceName);
                pstmt.setString(2, currentStatus);
                pstmt.setString(3, currentLocation);
                pstmt.setDate(4, updatedDate);
                pstmt.setString(5, serviceID);
                int affectedRows = pstmt.executeUpdate();
                if (affectedRows > 0) {
                    showMessageDialog("Changes Saved", "Your changes have been saved.", "Going back to the previous view.");
                    loadPreviousView();
                } else {
                    showMessageDialog("Error", "Failed to save changes.", "Please try again later.");
                }
            } catch (SQLException sqle) {
                showMessageDialog("Database Error", "Error saving changes.", sqle.getMessage());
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
        Stage stage = (Stage) toBackButton.getScene().getWindow();
        stage.close();
        //TODO: Implement view loading
    }
}