package com.queriosity.application.controller;

import com.queriosity.application.model.dao.ServicesDAO;
import com.queriosity.application.model.dao.impl.ServicesDAOImpl;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.Connection;

public class CreateServiceTypeController {

    @FXML TextField inputServiceTypeName;
    @FXML TextArea inputServiceDescription;
    @FXML Button cancelButton;
    @FXML Button addButton;

    private final Connection connection = DataBaseConnectionController.getConnection();
    private final ServicesDAO servicesDAO = new ServicesDAOImpl(connection);

    @FXML
    public void handleCancel(ActionEvent event){
        // Close the window
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }

    @FXML
    public void handleAddService(ActionEvent event){
        String serviceTypeName = inputServiceTypeName.getText().trim();
        String serviceDescription = inputServiceDescription.getText().trim();

        if (serviceTypeName.isEmpty()) {
            showAlert("Error", "Service name cannot be empty");
            return;
        }

        // If description is empty, pass null to match the table structure
        String descriptionToSave = serviceDescription.isEmpty() ? null : serviceDescription;

        boolean success = servicesDAO.createServiceType(serviceTypeName, descriptionToSave);

        if (success) {
            showAlert("Success", "Service type created successfully!");
            //TODO somehow refresh to load into choicebox

            // Close the window after successful creation
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.close();
        } else {
            showAlert("Error", "Failed to create service type. Please try again.");
        }
    }

    public void showAlert(String title, String message){
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
