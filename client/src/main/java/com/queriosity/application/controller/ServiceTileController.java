package com.queriosity.application.controller;

import com.queriosity.application.model.Service;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;

import java.io.IOException;

public class ServiceTileController {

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

        if (service.getService_status().toString().equalsIgnoreCase("ongoing")){
            serviceStatus = "⚫ ongoing";
            labelServiceStatus.setTextFill(Color.FORESTGREEN);
            labelServiceStatus.setText(serviceStatus);

        }
        else if (service.getService_status().toString().equalsIgnoreCase("pending")){
            serviceStatus = "⚫ pending";
            labelServiceStatus.setTextFill(Color.ORANGE);
            labelServiceStatus.setText(serviceStatus);
        }
        else if (service.getService_status().toString().equalsIgnoreCase("cancelled")){
            serviceStatus = "⚫ cancelled";
            labelServiceStatus.setTextFill(Color.RED);
            labelServiceStatus.setText(serviceStatus);
        }
        else {
            serviceStatus = "⚫ completed";
            labelServiceStatus.setTextFill(Color.GRAY);
            labelServiceStatus.setText(serviceStatus);

        }
        System.out.println(service.getService_status() + service.getServiceName());
    }

}
