package com.queriosity.application.controller;

import com.queriosity.application.model.Volunteer;
import com.queriosity.application.model.VolunteerGroup;
import com.queriosity.application.model.dao.impl.VolunteerDAOImpl;
import com.queriosity.application.model.dao.impl.VolunteerGroupDAOImpl;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;

public class HomeMembershipsTileController {

    @FXML private Label groupNameLabel;
    @FXML private Label serviceTypeLabel;
    @FXML private Label memberGroupLabel;
    @FXML private Button viewDetailsButton;

    private VolunteerGroup currentGroup;
    private Connection connect() {
        return DataBaseConnectionController.getConnection();
    }
    private Volunteer currentUser;
    private HomepageController homepageController;
    private VolunteerDAOImpl volunteerDAO = new VolunteerDAOImpl(connect());
    private VolunteerGroupDAOImpl volunteerGroupDAO = new VolunteerGroupDAOImpl(connect());

    @FXML
    public void initialize() {
        viewDetailsButton.setOnAction(actionEvent -> {
            onbtnViewDetailsClick();
        });
    }

    public void setCurrentUser(Volunteer currUser){
        this.currentUser = currUser;
    }

    public void setHomepageController(HomepageController homepageController) {
        this.homepageController = homepageController;
    }

    public void setVolGroup(VolunteerGroup volunteerGroup, Volunteer currentUser) {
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
                String type = volunteerGroupDAO.getServiceType(volunteerGroup.getGroupService());
                if (serviceTypeLabel != null) {
                    serviceTypeLabel.setText(type);
                    System.out.println("Set service type to: " + volunteerGroup.getGroupService());
                } else {
                    System.err.println("serviceTypeLabel is NULL");
                }

            } catch (Exception e) {
                System.err.println("Error setting serviceTypeLabel: " + e.getMessage());
            }

            try {
                if (volunteerDAO.isVolunteerLeader(currentUser.getVolunteer_id(), currentGroup.getGroup_id())){
                    memberGroupLabel.setText("Leader");
                    System.out.println("Set as a leader");
                }
                else if (memberGroupLabel != null) {
                    memberGroupLabel.setText("Member"); // Default
                    System.out.println("Set member type to: Member");
                } else {
                    System.err.println("memberGroupLabel is NULL");
                }
            } catch (Exception e) {
                System.err.println("memberGroupLabel: " + e.getMessage());
            }

        } catch (Exception e) {
            System.err.println("EXCEPTION in setVolGroup: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void onbtnViewDetailsClick() {
        try {
            // Instead of opening a new window, use the HomepageController to switch the view
            homepageController.toVolGrpDetailsPage(currentGroup);
        } catch (Exception e) {
            System.err.println("Error in onbtnViewDetailsClick: " + e.getMessage());
            e.printStackTrace();
        }
    }
}