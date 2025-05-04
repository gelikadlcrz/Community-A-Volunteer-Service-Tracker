package com.queriosity.application.controller;

import com.queriosity.application.model.Service;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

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
                FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com.queriosity/volunteergrp/editVolunteerGroup-services-item.fxml"));
                AnchorPane anchorPane = fxmlLoader.load();

                EditVolunteerGroupServiceItemController itemController = fxmlLoader.getController();
                itemController.setItemData(service);

                grid.add(anchorPane, column, row++);

            }
        } catch (IOException e) {

            e.printStackTrace();
        }
    }


    @FXML
    void addService(ActionEvent event) {

    }


    @FXML
    void searchGroupName(ActionEvent event) {

    }

}
