package com.queriosity.application.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class CreateServiceTypeController {

    @FXML TextField inputServiceTypeName;
    @FXML TextArea inputServiceDescription;
    @FXML Button cancelButton;
    @FXML Button addButton;



    @FXML
    public void handleCancel(ActionEvent event){

    }
    @FXML
    public void handleAddService(ActionEvent event){
        String serviceTypeName = inputServiceTypeName.getText().trim();
        String serviceDescription = inputServiceDescription.getText().trim();

        if(serviceTypeName.isEmpty()){
            showAlert("Error", "Service name cannot be empty");
        }

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }

    public void showAlert(String title, String message){
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
