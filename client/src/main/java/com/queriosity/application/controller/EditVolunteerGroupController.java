package com.queriosity.application.controller;

import com.queriosity.application.model.Service;
import com.queriosity.application.model.VolunteerGroup;
import javafx.fxml.FXML;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;

public class EditVolunteerGroupController {
    VolunteerGroup volunteerGroup;
    ArrayList<Service> services;
//    ArrayList<Membership> members;

    @FXML
    private Button cancelButton;

    @FXML
    private Button editBannerButton;

    @FXML
    private Button editGroupNameButton;

    @FXML
    private Button editGroupProfileButton;

    @FXML
    private Rectangle groupBannerImage;

    @FXML
    private Rectangle groupBannerProfileImage;

    @FXML
    private Button saveButton;

    public EditVolunteerGroupController(VolunteerGroup volunteerGroup) {
        this.volunteerGroup = volunteerGroup;
    }

    public void setVolunteerGroup(VolunteerGroup volunteerGroup) {
        this.volunteerGroup = volunteerGroup;
    }

    @FXML
    void cancelGroupEdit(ActionEvent event) {

    }

    @FXML
    void editBanner(ActionEvent event) {

    }

    @FXML
    void editGroupName(ActionEvent event) {

    }

    @FXML
    void editProfile(ActionEvent event) {

    }

    @FXML
    void saveGroupEdit(ActionEvent event) {

    }

    @FXML
    void switchToMembers(ActionEvent event) {

    }

    @FXML
    void switchToServices(ActionEvent event) {

    }

    public void loadData(){

    }

}


