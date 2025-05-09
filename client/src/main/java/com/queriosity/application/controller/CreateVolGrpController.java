package com.queriosity.application.controller;

import com.queriosity.application.model.dao.ServicesDAO;
import com.queriosity.application.model.dao.VolunteerGroupDAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import com.queriosity.application.model.Volunteer;
import com.queriosity.application.model.Service;
import javafx.stage.Stage;


import java.io.IOException;
import java.sql.Connection;
import java.util.List;

public class CreateVolGrpController {
    @FXML private TextField inputGroupName;
    @FXML private ChoiceBox<Service> servicesChoiceBox;
    @FXML private Button createGroupButton;
    @FXML private Button createServiceTypeButton;
    @FXML private ImageView groupCoverImg;
    @FXML private ImageView groupProfileImg;

    private Connection connection;
    private Volunteer currentUser = new Volunteer("v123"); //for testing only, will update once login is implemented
    private List<Service> availableServices;
    private VolunteerGroupDAO volunteerGroupDAO = null; // for testing only
    private ServicesDAO servicesDAO = null;

    public void initialize(){

    }

    public void setCurrentUser(Volunteer currUser){
        this.currentUser = currUser;
    }

    public void loadServices(){
        List<Service> services = servicesDAO.getAllServices();
        ObservableList<Service> servicesObservableList = FXCollections.observableArrayList();

        servicesObservableList.setAll(services);

        servicesChoiceBox.setItems(servicesObservableList);
        //not finished?
    }

    @FXML
    public void handleCreateGroup(ActionEvent event){
        String groupname = inputGroupName.getText().trim();
        String selectedService = servicesChoiceBox.getValue().getService_id();
        String volunteerId = currentUser.getVolunteer_id();

        if(groupname.isEmpty()){
            showAlert("Error", "Group name cannot be empty");
        }
        if(selectedService == null || selectedService.isEmpty()){
            showAlert("Error", "Please select a service type");
        }
        try{
            volunteerGroupDAO.createVolGroup(groupname, selectedService, volunteerId);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    @FXML
    public void toCreateServiceTypeTile(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("com.queriosity/volunteergrplead/CreateServiceType.fxml"));
        Parent root = loader.load();

        Stage stage = new Stage();
        stage.setScene(new Scene(root));
        stage.setTitle("Create Service Type");

    }
    public void showAlert(String title, String message){
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

}
