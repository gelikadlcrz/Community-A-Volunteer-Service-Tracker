package com.queriosity.application.controller;

import com.queriosity.application.model.Service;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class ServiceDetailsController {

    @FXML private Label servicenameLabel;
    @FXML private Label groupNameLabel;
    @FXML private Label serviceTypeLabel;
    @FXML private Label loactionLabel;
    @FXML private Label recipientLabel;
    @FXML private Label statusLabel;
    @FXML private Label dateStartLabel;
    @FXML private Label dateEndedLabel;


    public void setServiceDetails(Service service) {
        servicenameLabel.setText(service.getServiceName());
       // groupNameLabel.setText(service.getGroupName());
        serviceTypeLabel.setText(service.getServiceType());
        loactionLabel.setText(service.getLocation());
       // recipientLabel.setText(service.getRecipientName());
        statusLabel.setText(service.getService_status());
        dateStartLabel.setText(service.getStartDate().toString());
        dateEndedLabel.setText(service.getEndDate().toString());
    }
}
