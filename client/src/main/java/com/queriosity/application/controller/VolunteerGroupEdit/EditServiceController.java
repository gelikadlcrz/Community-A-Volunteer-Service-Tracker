package com.queriosity.application.controller.VolunteerGroupEdit;

import com.queriosity.application.controller.*;
import com.queriosity.application.model.Service;
import com.queriosity.application.model.Volunteer;
import com.queriosity.application.model.VolunteerGroup;
import com.queriosity.application.model.dao.ServicesDAO;
import com.queriosity.application.model.dao.impl.ServicesDAOImpl;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.TilePane;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.ByteArrayInputStream;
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
    @FXML private Button addRecipientButton;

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
        addRecipientButton.setOnAction(this::toAddRecipient);
        participantsTilePane.setVgap(5);
        recipientsTilePane.setVgap(5);
        connection = DataBaseConnectionController.getConnection();
        servicesDAO = new ServicesDAOImpl(connection);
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
        if (connection != null && service != null && service.getService_id() != null && !service.getService_id().isEmpty()) {
            participantsTilePane.getChildren().clear();
            List<Volunteer> participants = servicesDAO.getAllServiceParticipants(service.getService_id());

            for (Volunteer participant : participants) {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/participant-tile.fxml"));
                    AnchorPane participantTile = loader.load();
                    ServiceParticipantTileController controller = loader.getController();

                    controller.setParticipantName(participant.getFirstName() + " " + participant.getLastName());

                    String participantTitle = servicesDAO.getMembershipTitle(participant.getVolunteer_id(), service.getService_id());
                    controller.setParticipantTitle(participantTitle);

                    byte[] imageData = participant.getVolProfileimg();
                    if (imageData != null && imageData.length > 0) {
                        Image image = new Image(new ByteArrayInputStream(imageData));
                        controller.setParticipantImage(image);
                    } else {
                        Image defaultImage = new Image(getClass().getResourceAsStream("/images/member_icon.png"));
                        controller.setParticipantImage(defaultImage);
                    }
                    participantsTilePane.getChildren().add(participantTile);

                } catch (IOException ioe) {
                    showErrorDialog("Loading Error", "Error loading participant tile.",
                            "Unable to load tile: " + ioe.getMessage() + ". Please try again later.");
                }
            }
        }
    }

    public void populateRecipientsTilePane() {
        if (connection != null && service.getService_id() != null && !service.getService_id().isEmpty()) {
            recipientsTilePane.getChildren().clear();

            List<String> recipientNames = servicesDAO.getAllServiceRecipients(service.getService_id());

            for (String recipientName : recipientNames) {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/recipient-tile.fxml"));
                    AnchorPane recipientTile = loader.load();
                    ServiceRecipientTileController controller = loader.getController();

                    controller.setRecipientName(recipientName);

                    recipientsTilePane.getChildren().add(recipientTile);

                } catch (IOException ioe) {
                    showErrorDialog("Loading Error", "Error loading recipient tile.",
                            "Unable to load tile: " + ioe.getMessage() + ". Please try again later.");
                }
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
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/ParticipantsPage.fxml"));
            Parent participantsPage = loader.load();
            ParticipantsPageController participantsPageController = loader.getController();
            participantsPageController.setCurrentServiceId(service.getService_id());

            if (parentHBox != null) {
                parentHBox.getChildren().clear();
                parentHBox.getChildren().setAll(participantsPage);
            } else {
                showMessageDialog("Navigation Error", "Parent container not set.", "Unable to go back.");
            }
        } catch (IOException ioe) {
            showMessageDialog("Load Error", "Error loading participants view.",
                    "Please try again later. Error: " + ioe.getMessage());
        }
    }

    private void toRecipientsView(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/RecipientsPage.fxml"));
            Parent recipientsPage = loader.load();
            ParticipantsPageController participantsPageController = loader.getController();
            participantsPageController.setCurrentServiceId(service.getService_id());

            if (parentHBox != null) {
                parentHBox.getChildren().clear();
                parentHBox.getChildren().setAll(recipientsPage);
            } else {
                showMessageDialog("Navigation Error", "Parent container not set.", "Unable to go back.");
            }
        } catch (IOException ioe) {
            showMessageDialog("Load Error", "Error loading recipients view.",
                    "Please try again later. Error: " + ioe.getMessage());
        }    }

    @FXML
    public void toAddRecipient(ActionEvent event) {

        AddRecipientController addRecController = new AddRecipientController(service.getService_id());
        try {

            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(getClass().getResource("/com/queriosity/volunteergrp/AddRecipient.fxml"));
            loader.setController(addRecController);
            addRecController.setEditServiceController(this);

            Scene scene = new Scene(loader.load());
            Stage stage = new Stage();
            stage.setTitle("Add new recipient");
            stage.setScene(scene);

            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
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