package com.queriosity.volunteergrplead.controller;

import com.gluonhq.charm.glisten.control.DropdownButton;
import com.queriosity.dao.ServicesDAO;
import com.queriosity.dao.VolunteerGroupDAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import com.queriosity.model.Volunteer;
import com.queriosity.model.Service;


import java.sql.Connection;
import java.sql.SQLException;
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
    public void handleCreateServiceType(ActionEvent event){

    }
    public void showAlert(String title, String message){
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
