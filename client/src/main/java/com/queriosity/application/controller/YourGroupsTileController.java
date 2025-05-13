package com.queriosity.application.controller;

import com.queriosity.application.model.Volunteer;
import com.queriosity.application.model.VolunteerGroup;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;


public class YourGroupsTileController {
    @FXML
    Label groupNameLabel;
    @FXML
    Button manageButton;

    private VolunteerGroup currentGroup;
    private Volunteer currentUser;
    private HomepageController homepageController;


    public void initialize(){
        manageButton.setOnAction(actionEvent -> {
            onbtnViewDetailsClick();
        });
    }
    public void setVolGroup(VolunteerGroup volunteerGroup) {
        this.currentGroup = volunteerGroup;

        if (volunteerGroup != null) {
            groupNameLabel.setText(volunteerGroup.getGroupName());
        }
    }
    public void setCurrentUser(Volunteer currUser){
        this.currentUser = currUser;
    }
    public void setHomepageController(HomepageController homepageController) {
        this.homepageController = homepageController;
    }

    public void onbtnViewDetailsClick() {
        try {
            try {
                // Instead of opening a new window, use the HomepageController to switch the view
                homepageController.toVolGrpDetailsPage(currentGroup);
            } catch (Exception e) {
                System.err.println("Error in onbtnViewDetailsClick: " + e.getMessage());
                e.printStackTrace();
            }
        } catch (Exception e) {
            System.err.println("Error in onbtnViewDetailsClick: " + e.getMessage());
            e.printStackTrace();
        }
    }

}
