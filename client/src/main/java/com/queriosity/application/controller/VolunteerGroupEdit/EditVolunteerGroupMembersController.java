package com.queriosity.application.controller.VolunteerGroupEdit;

import com.queriosity.application.controller.HomepageController;
import com.queriosity.application.model.Volunteer;
import com.queriosity.application.model.VolunteerGroup;
import com.queriosity.application.model.dao.impl.VolunteerDAOImpl;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;

import java.io.IOException;
import java.util.ArrayList;

public class EditVolunteerGroupMembersController {

    @FXML
    private GridPane grid;

    @FXML
    private TextField searchBar;

    @FXML
    private Button searchButton;

    private VolunteerGroup volunteerGroup;

    ArrayList<Volunteer> volunteers;

    private HomepageController homepageController;

    VolunteerDAOImpl volunteerDAO = new VolunteerDAOImpl();

    public EditVolunteerGroupMembersController() {
    }

    public EditVolunteerGroupMembersController(VolunteerGroup volunteerGroup) {
        this.volunteerGroup = volunteerGroup;
        loadMembers();
    }

    public void setHomepageController(HomepageController homepageController) {
        this.homepageController = homepageController;
    }

    public void setVolunteerGroup(VolunteerGroup volunteerGroup) {
        this.volunteerGroup = volunteerGroup;
        loadMembers();
    }

    public void loadMembers() {

        volunteers = (ArrayList<Volunteer>) volunteerDAO.getVolunteersOfGroup(volunteerGroup.getGroup_id());


        grid.getChildren().clear(); // Clear previous items
        int column = 0;
        int row = 1;

        try {
            for (Volunteer volunteer : volunteers) {
                FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/queriosity/volunteergrp/editVolunteerGroup-members-item.fxml"));
                AnchorPane anchorPane = fxmlLoader.load();

                EditVolunteerGroupMembersItemController itemController = fxmlLoader.getController();
                itemController.setVolunteer(volunteer);
                itemController.setVolunteerGroup(volunteerGroup);
                itemController.setHomepageController(homepageController);
                itemController.initialize(); // if you're manually setting the controller, call this

                grid.add(anchorPane, column, row++);
            }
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
        String keyword = searchBar.getText().trim().toLowerCase(); // Get search keyword

        grid.getChildren().clear(); // Clear previous items
        int column = 0;
        int row = 1;

        try {
            for (Volunteer volunteer : volunteers) {
                String fullName = (volunteer.getFirstName() + " " + volunteer.getLastName()).toLowerCase();

                if (fullName.contains(keyword)) {
                    FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/queriosity/volunteergrp/editVolunteerGroup-members-item.fxml"));
                    AnchorPane anchorPane = fxmlLoader.load();

                    EditVolunteerGroupMembersItemController itemController = fxmlLoader.getController();
                    itemController.setVolunteer(volunteer);
                    itemController.setVolunteerGroup(volunteerGroup);
                    itemController.setHomepageController(homepageController);
                    itemController.initialize();
                    // Call update UI method if needed
                    grid.add(anchorPane, column, row++);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }



}
