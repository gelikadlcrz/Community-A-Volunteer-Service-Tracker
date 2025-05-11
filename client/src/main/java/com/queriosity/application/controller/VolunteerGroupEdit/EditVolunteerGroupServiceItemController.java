package com.queriosity.application.controller.VolunteerGroupEdit;

import com.queriosity.application.controller.HomepageController;
import com.queriosity.application.model.Service;
import com.queriosity.application.model.VolunteerGroup;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;

import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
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

    private HBox hBoxMainRight;

    private Service service;

    private Stage stage;

    private HomepageController homepageController;

    private VolunteerGroup volunteerGroup;

    public void setVolunteerGroup(VolunteerGroup volunteerGroup) {
        this.volunteerGroup = volunteerGroup;
    }

    public HomepageController getHomepageController() {
        return homepageController;
    }

    public void setHomepageController(HomepageController homepageController) {
        this.homepageController = homepageController;
        hBoxMainRight = homepageController.gethBoxMainRight();
    }

    @FXML
    void toEditService(ActionEvent event) {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/volunteergrp/editService.fxml"));
        Parent content = null;
        try {
            content = loader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        EditServiceController editService = loader.getController();
        System.out.println(service.getServiceName());
        editService.setService(service);
        editService.loadServiceDataFromList();
        editService.setVolunteerGroup(volunteerGroup);
        System.out.println(service.getServiceName());
        editService.setHomepageController(homepageController);
        editService.setParentHBox(hBoxMainRight);
        hBoxMainRight.getChildren().clear();
        hBoxMainRight.getChildren().add(content);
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
