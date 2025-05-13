package com.queriosity.application.controller;

import com.queriosity.application.model.Service;
import com.queriosity.application.model.Volunteer;
import com.queriosity.application.model.VolunteerGroup;
import com.queriosity.application.model.dao.ServicesDAO;
import com.queriosity.application.model.dao.VolunteerGroupDAO;
import com.queriosity.application.model.dao.impl.VolunteerGroupDAOImpl;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

public class ServiceTileController {

    @FXML Label labelServiceLocation;
    @FXML Label labelServiceDate;
    @FXML Label labelServiceStatus;
    @FXML Label labelGroupName;
    @FXML Button btnViewServiceDetails;
    @FXML Label labelServiceName;

    private Service service;
    private VolunteerGroupDAO volunteerGroupDAO = new VolunteerGroupDAOImpl();
    private VolunteerGroup volunteerGroup;
    public void setService(Service service){
        this.service = service;
        System.out.println("Group ID: " + service.getGroup_id());

        System.out.println("Loaded service: " + service.getServiceName());
        if (service == null) {
            System.err.println("Service passed to setService() is null");
            return;
        }
        this.service = service;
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
        btnViewServiceDetails.setOnAction(e -> openServiceDetailsWindow());
        volunteerGroup = volunteerGroupDAO.getVolunteerGroup(service.getGroup_id());
        labelGroupName.setText(volunteerGroup.getGroupName());
    }

    private void openServiceDetailsWindow() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/service-details.fxml"));
            Parent root = loader.load();

            ServiceDetailsController controller = loader.getController();
            controller.setServiceDetails(service);

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("Service Details");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            System.err.println("Failed to open service details window");
            e.printStackTrace();
        }
    }
}
