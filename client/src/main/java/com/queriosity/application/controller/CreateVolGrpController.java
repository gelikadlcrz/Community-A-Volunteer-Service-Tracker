package com.queriosity.application.controller;

import com.queriosity.application.model.ServiceType;
import com.queriosity.application.model.dao.ServicesDAO;
import com.queriosity.application.model.dao.VolunteerGroupDAO;
import com.queriosity.application.model.dao.impl.ServicesDAOImpl;
import com.queriosity.application.model.dao.impl.VolunteerGroupDAOImpl;
import javafx.application.Application;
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
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;


import java.io.IOException;
import java.sql.Connection;
import java.util.List;
import com.queriosity.application.controller.DataBaseConnectionController;

public class CreateVolGrpController extends Application {
    @FXML private TextField inputGroupName;
    @FXML private ChoiceBox<ServiceType> servicesChoiceBox;
    @FXML private Button createGroupButton;
    @FXML private Button createServiceTypeButton;
    @FXML private Rectangle groupCoverImg;
    @FXML private Rectangle groupProfileImg;
    @FXML private Button addProfileImgButton;
    @FXML private Button addCoverImgButton;

    private final Connection connection = DataBaseConnectionController.getConnection();
    private final ServicesDAO servicesDAO = new ServicesDAOImpl(connection);
    private final VolunteerGroupDAO volunteerGroupDAO = new VolunteerGroupDAOImpl(connection);

    private Volunteer currentUser = new Volunteer("v1"); //for testing only, will update once login is implemented
    private List<Service> availableServices;

    public void initialize(){
        inputGroupName.setStyle(
                        "-fx-border-color: transparent transparent black transparent; " +
                        "-fx-border-width: 0 0 1 0;"  +
                        "-fx-background-color: transparent"
        );
    }

    public void setCurrentUser(Volunteer currUser){
        this.currentUser = currUser;
    }

    @FXML
    public void loadServiceTypes() {
        List<ServiceType> serviceTypes = servicesDAO.getAllServiceTypes();

        if (serviceTypes != null && !serviceTypes.isEmpty()) {
            ObservableList<ServiceType> serviceTypesObservableList = FXCollections.observableArrayList(serviceTypes);
            servicesChoiceBox.setItems(serviceTypesObservableList);
        } else {
            servicesChoiceBox.setItems(FXCollections.observableArrayList()); // Optional: clear box if no data
            System.out.println("No services found or error occurred.");
        }
    }


    @FXML
    public void handleCreateGroup(ActionEvent event){
        String groupname = inputGroupName.getText().trim();

        ServiceType selectedServiceType = servicesChoiceBox.getValue();
        if (selectedServiceType == null && groupname.isEmpty()) {
            showAlert("Error", "Please select a service type and enter a group name");
            return;
        }
        if (selectedServiceType == null) {
            showAlert("Error", "Please select a service type");
            return;
        }

        String selectedServiceId = selectedServiceType.getServiceTypeId();
        String volunteerId = currentUser.getVolunteer_id();

        if(groupname.isEmpty()){
            showAlert("Error", "Please Enter a Group Name");
            return;
        }


        try{
            volunteerGroupDAO.createVolGroup(groupname, selectedServiceId, volunteerId);
            showAlert("Success", "Group created successfully");
            toVolGrpDetailsPage();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to create group: " + e.getMessage());
        }
    }
    @FXML
    public void toCreateServiceTypeTile(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/volunteergrplead/CreateServiceType.fxml"));
        Parent root = loader.load();

        Stage stage = new Stage();
        stage.setScene(new Scene(root));
        stage.setTitle("Create Service Type");
        stage.show();

    }
    public void toVolGrpDetailsPage() throws IOException{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/VolGrpDetailsPage.fxml"));
        Parent root = loader.load();

        Stage stage = new Stage();
        stage.setScene(new Scene(root));
        stage.setTitle("Volunteer Group Details Page");
        stage.show();
    }
    public void showAlert(String title, String message){
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @Override
    public void start(Stage stage) throws Exception {
        try {
            stage = new Stage();
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/queriosity/volunteergrplead/CreateVolGrp.fxml"));
            Scene scene = new Scene(fxmlLoader.load());
            stage.setTitle("SQL Connection");
            stage.setResizable(false);
            stage.setScene(scene);
            stage.show();
        } catch (IOException ioe) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText("Cannot display Server Connection Screen. Please try again later. Error: " + ioe.getMessage());
            alert.showAndWait();
        }

    }

}
