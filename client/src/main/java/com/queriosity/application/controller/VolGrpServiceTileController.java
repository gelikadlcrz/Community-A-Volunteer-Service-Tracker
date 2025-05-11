package com.queriosity.application.controller;

import com.queriosity.application.model.Service;
import com.queriosity.application.model.Volunteer;
import com.queriosity.application.model.VolunteerGroup;
import com.queriosity.application.model.dao.impl.ServicesDAOImpl;
import com.queriosity.application.model.dao.impl.VolunteerDAOImpl;
import com.queriosity.application.model.dao.impl.VolunteerGroupDAOImpl;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

public class VolGrpServiceTileController {
    @FXML Label labelServiceName;
    @FXML Label labelServiceStatus;
    @FXML Label labelServiceLocation;
    @FXML Label labelServiceStartDate;
    @FXML Label labelNoOfParticipants;

    @FXML Button joinServiceButton;
    @FXML Button leaveServiceButton;
    @FXML Button viewRecipientsButton;
    @FXML Button viewParticipantsButton;
    private Service currentService;
    private Volunteer currentUser;

    private Connection connection;
    private ServicesDAOImpl servicesDAO;
    private VolunteerDAOImpl volunteerDAO;

    public void initialize(){
        connection = DataBaseConnectionController.getConnection();
        servicesDAO = new ServicesDAOImpl(connection);
        volunteerDAO = new VolunteerDAOImpl(connection);
    }
    public void setCurrentUser(Volunteer currUser){
        this.currentUser = currUser;
    }

    public void setService(Service service){
        this.currentService = service;
        loadServiceDetails();
        updateButtonStates();
    }
    public void loadServiceDetails() {
        System.out.println("Loaded service: " + currentService.getServiceName());


        String serviceStatus;
        String serviceDate = currentService.getStartDate().toString();
        String serviceName = currentService.getServiceName();
        String serviceLocation = currentService.getLocation();
        String totalParticipants = String.valueOf(servicesDAO.countParticipantsByService(currentService.getService_id()));
        labelServiceName.setText(serviceName);
        labelNoOfParticipants.setText(totalParticipants);
        if (labelServiceLocation != null) {
            labelServiceLocation.setText(serviceLocation);
        }

        if (labelServiceStartDate != null) {
            labelServiceStartDate.setText(serviceDate);
        }

        if (labelServiceStatus != null) {
            if (currentService.getService_status().equalsIgnoreCase("active")) {
                serviceStatus = "⚫ Active";
                labelServiceStatus.setTextFill(Color.FORESTGREEN);
                labelServiceStatus.setText(serviceStatus);
            } else if (currentService.getService_status().equalsIgnoreCase("pending")) {
                serviceStatus = "⚫ Pending";
                labelServiceStatus.setTextFill(Color.ORANGE);
                labelServiceStatus.setText(serviceStatus);
            } else if (currentService.getService_status().equalsIgnoreCase("cancelled")) {
                serviceStatus = "⚫ Cancelled";
                labelServiceStatus.setTextFill(Color.RED);
                labelServiceStatus.setText(serviceStatus);
            } else {
                serviceStatus = "⚫ Inactive";
                labelServiceStatus.setTextFill(Color.GRAY);
                labelServiceStatus.setText(serviceStatus);
            }
        }
    }
    public void updateButtonStates(){
        if (currentUser == null || currentService == null) {
            return;
        }

        try {
            boolean isInGroup = volunteerDAO.isVolunteerInGroup(
                    currentUser.getVolunteer_id(),
                    currentService.getGroup_id()
            );

            boolean isInService = servicesDAO.isVolunteerInService(
                    currentUser.getVolunteer_id(),
                    currentService.getService_id()
            );

            // Reset all buttons first
            joinServiceButton.setVisible(false);
            joinServiceButton.setDisable(true);
            joinServiceButton.setMouseTransparent(true);

            leaveServiceButton.setVisible(false);
            leaveServiceButton.setDisable(true);
            leaveServiceButton.setMouseTransparent(true);

            viewRecipientsButton.setDisable(true);
            viewParticipantsButton.setDisable(true);

            // Set button states based on conditions
            if (isInGroup) {
                if (isInService) {
                    leaveServiceButton.setVisible(true);
                    leaveServiceButton.setDisable(false);
                    leaveServiceButton.setMouseTransparent(false);

                    viewRecipientsButton.setDisable(false);
                    viewParticipantsButton.setDisable(false);

                } else {
                    joinServiceButton.setVisible(true);
                    joinServiceButton.setDisable(false);
                    joinServiceButton.setMouseTransparent(false);
                }
            }else{
                joinServiceButton.setVisible(true);
                joinServiceButton.setMouseTransparent(false);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Error", "Failed to check participation status");
        }
    }

    @FXML
    public void handleJoinService(ActionEvent event) {
        String volunteerId = currentUser.getVolunteer_id();
        String serviceId = currentService.getService_id();

        try {
            if (servicesDAO.addVolunteerToService(volunteerId, serviceId)) {
                loadServiceDetails();
                updateButtonStates();
                showAlert("Success", "Successfully joined the service!");
            } else {
                showAlert("Info", "You're already participating in this service");
            }
        } catch (SQLException e) {
            showAlert("Error", "Failed to join service: " + e.getMessage());
        }
    }

    @FXML
    public void handleLeaveService(ActionEvent event) {
        String volunteerId = currentUser.getVolunteer_id();
        String serviceId = currentService.getService_id();

        try {
            if (servicesDAO.removeVolunteerFromService(volunteerId, serviceId)) {
                loadServiceDetails();
                updateButtonStates();
                showAlert("Success", "Successfully left the service");
            } else {
                showAlert("Info", "You weren't participating in this service");
            }
        } catch (SQLException e) {
            showAlert("Error", "Failed to leave service: " + e.getMessage());
        }
    }

    @FXML
    public void toRecipientsView() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(""));
        Parent root = loader.load();

        Stage stage = new Stage();
        stage.setScene(new Scene(root));
        stage.setTitle("Recipients");
        stage.show();
    }

    @FXML
    public void toParticipantsView() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(""));
        Parent root = loader.load();

        Stage stage = new Stage();
        stage.setScene(new Scene(root));
        stage.setTitle("Participants");
        stage.show();
    }


    public void showAlert(String title, String message){
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
