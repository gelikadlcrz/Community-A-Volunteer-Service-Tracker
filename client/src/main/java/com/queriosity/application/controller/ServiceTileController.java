package com.queriosity.application.controller;

import com.queriosity.application.model.Service;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;

public class ServiceTileController {

    @FXML Label labelServiceLocation;
    @FXML Label labelServiceDate;
    @FXML Label labelServiceStatus;
    @FXML Label labelGroupName;
    @FXML Label btnViewServiceDetails;
    @FXML Label labelServiceName;

    Service service = new Service();

    @FXML public void initialize(){
        //btnViewServiceDetails.setOnMouseClicked();


    }

    public void setLabelGroupName(){
        labelGroupName.setText("");
    }

    public void setLabelServiceName(){
        String serviceName = service.getServiceName();
        labelServiceName.setText(serviceName);
    }

    public void setLabelServiceLocation(){
        String serviceLocation = service.getLocation();
        labelServiceLocation.setText(serviceLocation);
    }

    public void setLabelServiceDate(){
        String serviceDate = service.getStartDate().toString();
        labelServiceDate.setText(serviceDate);
    }

    public void setLabelServiceStatus(){
        String serviceStatus;
        if (service.getEndDate() == null){
            serviceStatus = "⚫ active";
            labelServiceStatus.setTextFill(Color.FORESTGREEN);
            labelServiceStatus.setText(serviceStatus);

        } else {
            serviceStatus = "⚫ inactive";
            labelServiceStatus.setTextFill(Color.GRAY);
            labelServiceStatus.setText(serviceStatus);

        }
    }

}
