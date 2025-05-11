package com.queriosity.application.controller.VolunteerGroupEdit;

import com.queriosity.application.controller.HomepageController;
import com.queriosity.application.model.Service;
import com.queriosity.application.model.VolunteerGroup;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;

public class EditVolunteerGroupServices {

    @FXML
    private Button addButton;

    @FXML
    private GridPane grid;

    @FXML
    private TextField searchBar;

    @FXML
    private Button searchButton;

    private ArrayList<Service> serviceArrayList = new ArrayList<>();

   private VolunteerGroup volunteerGroup;

   private HomepageController homepageController;

    public HomepageController getHomepageController() {
        return homepageController;
    }

    public void setHomepageController(HomepageController homepageController) {
        this.homepageController = homepageController;
    }

    public void setVolunteerGroup(VolunteerGroup volunteerGroup) {
        this.volunteerGroup = volunteerGroup;
    }

    public void setServiceArrayList(ArrayList<Service> serviceList) {
        serviceArrayList = serviceList;
    }

    public void loadServices(){
        grid.getChildren().clear(); // Clear previous items
        int column = 0;
        int row = 1;
        try {
            for (Service service : serviceArrayList) {
                System.out.println(service.getServiceName());
                FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/queriosity/volunteergrp/editVolunteerGroup-services-item.fxml"));
                AnchorPane anchorPane = fxmlLoader.load();

                EditVolunteerGroupServiceItemController itemController = fxmlLoader.getController();
                itemController.setHomepageController(homepageController);
                itemController.setVolunteerGroup(volunteerGroup);
                itemController.setItemData(service);

                grid.add(anchorPane, column, row++);

            }
        } catch (IOException e) {

            e.printStackTrace();
        }
    }


    @FXML
    void addService(ActionEvent event) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/queriosity/volunteergrp/AddService.fxml"));
            Parent popupRoot = fxmlLoader.load();

            // Get controller and pass data
            AddServiceController controller = fxmlLoader.getController();
            controller.setVolunteerGroup(volunteerGroup);

            Stage popupStage = new Stage();
            popupStage.initModality(Modality.APPLICATION_MODAL);
            popupStage.setTitle("Popup");
            popupStage.setScene(new Scene(popupRoot));
            popupStage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }

    }



    @FXML
    void searchGroupNameEnter(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            searchGroupName(null);
        }
    }



    @FXML
    void searchGroupName(ActionEvent event) {
        String keyword = searchBar.getText().trim().toLowerCase(); // Get search text

        grid.getChildren().clear(); // Clear previous items
        int column = 0;
        int row = 1;

        try {
            for (Service service : serviceArrayList) {
                if (service.getServiceName().toLowerCase().contains(keyword)) {

                    FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/queriosity/volunteergrp/editVolunteerGroup-services-item.fxml"));
                    AnchorPane anchorPane = fxmlLoader.load();

                    EditVolunteerGroupServiceItemController itemController = fxmlLoader.getController();
                    itemController.setItemData(service);
                    itemController.setHomepageController(homepageController);
                    itemController.setVolunteerGroup(volunteerGroup);
                    grid.add(anchorPane, column, row++);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
