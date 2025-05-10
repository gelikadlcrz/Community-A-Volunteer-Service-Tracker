package com.queriosity.application.controller;

import com.queriosity.application.model.Service;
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
    @FXML Label serviceName;
    @FXML Label serviceStatus;
    @FXML Label serviceLocation;
    @FXML Label serviceStartDate;
    @FXML Button joinServiceButton;
    @FXML Button viewRecipientsButton;
    @FXML Button viewParticipantsButton;


    @FXML Label labelServiceLocation;
    @FXML Label labelServiceDate;
    @FXML Label labelServiceStatus;
    @FXML Label labelGroupName;
    @FXML Button btnViewServiceDetails;
    @FXML Label labelServiceName;

    public void setService(Service service){
        System.out.println("Loaded service: " + service.getServiceName());
        String serviceStatus;
        String serviceDate = service.getStartDate().toString();
        String serviceName = service.getServiceName();
        String serviceLocation = service.getLocation();

        labelServiceName.setText(serviceName);
        labelServiceLocation.setText(serviceLocation);
        labelServiceDate.setText(serviceDate);

        if (service.getService_status().equalsIgnoreCase("active")){
            serviceStatus = "⚫ Active";
            labelServiceStatus.setTextFill(Color.FORESTGREEN);
            labelServiceStatus.setText(serviceStatus);

        }
        if (service.getService_status().equalsIgnoreCase("pending")){
            serviceStatus = "⚫ Pending";
            labelServiceStatus.setTextFill(Color.ORANGE);
            labelServiceStatus.setText(serviceStatus);
        }
        if (service.getService_status().equalsIgnoreCase("cancelled")){
            serviceStatus = "⚫ Cancelled";
            labelServiceStatus.setTextFill(Color.RED);
            labelServiceStatus.setText(serviceStatus);
        }
        else {
            serviceStatus = "⚫ Inactive";
            labelServiceStatus.setTextFill(Color.GRAY);
            labelServiceStatus.setText(serviceStatus);

        }
    }

    public void handleJoin(ActionEvent event){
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

}
