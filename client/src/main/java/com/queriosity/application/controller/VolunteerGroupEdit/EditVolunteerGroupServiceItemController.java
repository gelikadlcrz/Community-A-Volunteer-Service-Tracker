package com.queriosity.application.controller.VolunteerGroupEdit;

import com.queriosity.application.controller.HomepageController;
import com.queriosity.application.model.Service;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;

import javafx.scene.control.Button;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import com.queriosity.application.controller.HomepageController;

import java.io.IOException;
import java.util.Objects;

public class EditVolunteerGroupServiceItemController {

    @FXML
    private Button editServiceButton;

    @FXML
    private Text endDateTextView;

    @FXML
    private Text locationTextView;
    @FXML
    private Text serviceIdTextView;

    @FXML
    private Text serviceNameTextView;

    @FXML
    private Text startDateTextView;

    @FXML
    private Text statusTextView;

    private Service service;

    private Stage stage;

    @FXML
    void toEditService(ActionEvent event) {
        // unsure how to update just the hbox
        // pass service
    }

    public void setItemData(Service service) {
        this.service = service;
        // sets text views and handles null values
        serviceIdTextView.setText(service.getService_id() != null ? service.getService_id() : "N/A");

        serviceNameTextView.setText(truncateText(service.getServiceName(), 25));

        startDateTextView.setText(service.getStartDate() != null ? service.getStartDate().toString() : "N/A");

        endDateTextView.setText(service.getEndDate() != null ? service.getEndDate().toString() : "N/A");

        locationTextView.setText(truncateText(service.getLocation(), 25));

        statusTextView.setText(service.getService_status() != null ? service.getService_status() : "N/A");
    }


    private String truncateText(String text, int maxLength) {
        if (text == null) return "";
        return text.length() > maxLength ? text.substring(0, maxLength - 3) + "..." : text;
    }




}
