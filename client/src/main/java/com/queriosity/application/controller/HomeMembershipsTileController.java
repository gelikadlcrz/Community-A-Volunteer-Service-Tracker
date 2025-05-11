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

import java.io.IOException;

public class HomeMembershipsTileController {

    @FXML private Label groupNameLabel;
    @FXML private Label serviceTypeLabel;
    @FXML private Label memberTypeLabel;
    @FXML private Button ViewDetailsButton;

    private VolunteerGroup currentGroup;
    private Volunteer currentUser;

    public HomeMembershipsTileController() {
        System.out.println("HomeMembershipsTileController constructor called");
    }

    @FXML
    public void initialize() {
        try {
            System.out.println("HomeMembershipsTileController.initialize() called");

        } catch (Exception e) {
            System.err.println("EXCEPTION in HomeMembershipsTileController.initialize(): " + e);
            e.printStackTrace();
        }
    }
    //implement this
    public void setCurrentUser(Volunteer currentUser){
        this.currentUser = currentUser;
    }

    public void setVolGroup(VolunteerGroup volunteerGroup) {
        try {
            if (volunteerGroup == null) {
                System.err.println("VolunteerGroup is null in setVolGroup()");
                return;
            }

            this.currentGroup = volunteerGroup;
            System.out.println("Setting volunteer group: " + volunteerGroup.getGroupName());

            try {
                if (groupNameLabel != null) {
                    groupNameLabel.setText(volunteerGroup.getGroupName());
                    System.out.println("Set group name to: " + volunteerGroup.getGroupName());
                } else {
                    System.err.println("groupNameLabel is NULL");
                }
            } catch (Exception e) {
                System.err.println("Error setting groupNameLabel: " + e.getMessage());
            }

            try {
                if (serviceTypeLabel != null) {
                    serviceTypeLabel.setText(volunteerGroup.getGroupService());
                    System.out.println("Set service type to: " + volunteerGroup.getGroupService());
                } else {
                    System.err.println("serviceTypeLabel is NULL");
                }
            } catch (Exception e) {
                System.err.println("Error setting serviceTypeLabel: " + e.getMessage());
            }

            try {
                if (memberTypeLabel != null) {
                    memberTypeLabel.setText("Member"); // Default
                    System.out.println("Set member type to: Member");
                } else {
                    System.err.println("memberTypeLabel is NULL");
                }
            } catch (Exception e) {
                System.err.println("memberTypeLabel: " + e.getMessage());
            }

        } catch (Exception e) {
            System.err.println("EXCEPTION in setVolGroup: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void onbtnViewDetailsClick() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/VolGrpDetailsPage.fxml"));
            Parent root = loader.load();

            VolGrpDetailsPageController controller = loader.getController();
            controller.setCurrentUser(currentUser);
            controller.setCurrentVolunteerGroup(currentGroup);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Volunteer Group Details Page");
            stage.show();
        } catch (Exception e) {
            System.err.println("Error in onbtnViewDetailsClick: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
