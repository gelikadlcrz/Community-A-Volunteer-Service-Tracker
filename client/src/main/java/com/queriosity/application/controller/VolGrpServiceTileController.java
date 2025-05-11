package com.queriosity.application.controller;

import com.queriosity.application.model.Service;
import com.queriosity.application.model.Volunteer;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.io.IOException;

public class VolGrpServiceTileController {
    @FXML Label labelServiceName;
    @FXML Label labelServiceStatus;
    @FXML Label labelServiceLocation;
    @FXML Label labelServiceStartDate;
    @FXML Label labelNoOfParticipants;

    @FXML Button joinServiceButton;
    @FXML Button viewRecipientsButton;
    @FXML Button viewParticipantsButton;
    private Service service;
    private Volunteer currentUser;
    @FXML
    public void initialize() {
        // This method is automatically called after FXML fields are injected
        System.out.println("VolGrpServiceTileController initialized");

        // Verify FXML components are properly injected
        if (labelServiceName == null) {
            System.err.println("Warning: labelServiceName is null after FXML initialization");
        }
        if (labelServiceStatus == null) {
            System.err.println("Warning: labelServiceStatus is null after FXML initialization");
        }
        // Add similar checks for other controls
    }
    public void setCurrentUser(Volunteer currUser){
        this.currentUser = currUser;
    }

    public void setService(Service service) {
        this.service = service;
        System.out.println("Loaded service: " + service.getServiceName());

        // Check if labels are null before trying to set text
        if (labelServiceName == null) {
            System.err.println("labelServiceName is null. FXML field injection failed.");
            return;
        }

        String serviceStatus;
        String serviceDate = service.getStartDate().toString();
        String serviceName = service.getServiceName();
        String serviceLocation = service.getLocation();

        labelServiceName.setText(serviceName);

        if (labelServiceLocation != null) {
            labelServiceLocation.setText(serviceLocation);
        }

        if (labelServiceStartDate != null) {
            labelServiceStartDate.setText(serviceDate);
        }

        if (labelServiceStatus != null) {
            if (service.getService_status().equalsIgnoreCase("active")) {
                serviceStatus = "⚫ Active";
                labelServiceStatus.setTextFill(Color.FORESTGREEN);
                labelServiceStatus.setText(serviceStatus);
            } else if (service.getService_status().equalsIgnoreCase("pending")) {
                serviceStatus = "⚫ Pending";
                labelServiceStatus.setTextFill(Color.ORANGE);
                labelServiceStatus.setText(serviceStatus);
            } else if (service.getService_status().equalsIgnoreCase("cancelled")) {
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

    public void handleJoinService(ActionEvent event) {
//        String volunteerId = currentUser.getVolunteer_id();
//        String serviceId = selectedService.getServiceId(); // You'll need to get this from your UI
//
//        try {
//            if (volunteerGroupDAO.addVolunteerToService(volunteerId, serviceId)) {
//                showAlert("Success", "Successfully joined the service!");
//            } else {
//                showAlert("Info", "You're already participating in this service");
//            }
//        } catch (SQLException e) {
//            showAlert("Error", "Failed to join service: " + e.getMessage());
//        }
    }

    public void handleLeaveService(ActionEvent event) {
//        String volunteerId = currentUser.getVolunteer_id();
//        String serviceId = selectedService.getServiceId();
//
//        try {
//            if (volunteerGroupDAO.removeVolunteerFromService(volunteerId, serviceId)) {
//                showAlert("Success", "Successfully left the service");
//            } else {
//                showAlert("Info", "You weren't participating in this service");
//            }
//        } catch (SQLException e) {
//            showAlert("Error", "Failed to leave service: " + e.getMessage());
//        }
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

    public void handleJoin(ActionEvent event) {
    }
}
