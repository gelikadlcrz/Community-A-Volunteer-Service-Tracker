package com.queriosity.application.controller;

import com.queriosity.application.model.Service;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.paint.Color;

import java.io.IOException;

public class ServiceTileController {

    @FXML Label labelServiceLocation;
    @FXML Label labelServiceDate;
    @FXML Label labelServiceStatus;
    @FXML Label labelGroupName;
    @FXML
    Button btnViewServiceDetails;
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
            serviceStatus = "⚫ active";
            labelServiceStatus.setTextFill(Color.FORESTGREEN);
            labelServiceStatus.setText(serviceStatus);

        }
        if (service.getService_status().equalsIgnoreCase("pending")){
            serviceStatus = "⚫ pending";
            labelServiceStatus.setTextFill(Color.ORANGE);
            labelServiceStatus.setText(serviceStatus);
        }
        if (service.getService_status().equalsIgnoreCase("cancelled")){
            serviceStatus = "⚫ cancelled";
            labelServiceStatus.setTextFill(Color.RED);
            labelServiceStatus.setText(serviceStatus);
        }
        else {
            serviceStatus = "⚫ inactive";
            labelServiceStatus.setTextFill(Color.GRAY);
            labelServiceStatus.setText(serviceStatus);

        }
    }

}
