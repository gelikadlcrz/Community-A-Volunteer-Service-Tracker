package com.queriosity.application.controller;

import com.queriosity.application.model.Volunteer;
import com.queriosity.application.model.VolunteerGroup;
import com.queriosity.application.model.dao.ServicesDAO;
import com.queriosity.application.model.dao.VolunteerGroupDAO;
import com.queriosity.application.model.dao.impl.ServicesDAOImpl;
import com.queriosity.application.model.dao.impl.VolunteerGroupDAOImpl;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.Types;
import java.util.List;

public class VolGrpDetailsPageController {
    @FXML private ImageView groupCoverImg;
    @FXML private ImageView groupProfileImg;
    @FXML private TextField groupName;
    @FXML private Label noOfParticipants;
    @FXML private Label serviceStatus;
    @FXML private Button leaveLeaderButton;
    @FXML private Button editButton;
    @FXML private Button joinButton;
    @FXML private Button leaveButton;

    private Connection connection;
    private ServicesDAO servicesDAO;
    private VolunteerGroupDAO volunteerGroupDAO;

    private Volunteer currentUser = new Volunteer("v1"); //for testing only, will update once login is implemented
    private VolunteerGroup currentVolunteerGroup;

    public void initialize(){
        connection = DataBaseConnectionController.getConnection();
        servicesDAO = new ServicesDAOImpl(connection);
        volunteerGroupDAO = new VolunteerGroupDAOImpl(connection);
        loadGroupDetails();
    }

    public void setCurrentUser(Volunteer currUser){
        this.currentUser = currUser;
    }
    public void setCurrentVolunteerGroup(VolunteerGroup currVolunteerGroup){
        this.currentVolunteerGroup = currVolunteerGroup;
    }



    public void loadGroupDetails() {
        if (currentVolunteerGroup != null) {
            // Load basic group information
            groupName.setText(currentVolunteerGroup.getGroupName());
            //temp only
            //set to default
//            InputStream profileImgStream = getClass().getResourceAsStream("/com/queriosity/images/default_groupprofile.png");
//            if (profileImgStream != null) {
//                ps.setBlob(5, profileImgStream);
//            } else {
//                ps.setNull(5, Types.BLOB);
//                System.err.println("Default profile image not found");
//            }
//            // temp only
//            // set to default
//            InputStream headerImgStream = getClass().getResourceAsStream("/com/queriosity/images/default_groupcover.png");
//            if (headerImgStream != null) {
//                ps.setBlob(6, headerImgStream);
//            } else {
//                ps.setNull(6, Types.BLOB);
//                System.err.println("Default header image not found");
//            }

//            // Load group profile image if available
//            if (currentVolunteerGroup.getGrpProfileImg() != null) {
//                groupProfileImg.setImage(convertByteArrayToImage(currentVolunteerGroup.getGrpProfileImg()));
//            } else {
//                // Set a default image if no profile image exists
//                groupProfileImg.setImage(new Image("/com/queriosity/images/default_group_profile.png"));
//            }

//            // Load group cover image if available
//            if (currentVolunteerGroup.getGrpHeader() != null) {
//                groupCoverImg.setImage(convertByteArrayToImage(currentVolunteerGroup.getGrpHeader()));
//            } else {
//                // Set a default image if no cover image exists
//                groupCoverImg.setImage(new Image("/com/queriosity/images/default_group_cover.png"));
//            }

            // Set button visibility based on user's relationship with the group
//            updateButtonVisibility();
        }
    }

//    private Image convertByteArrayToImage(byte[] imageData) {
//        try {
//            return new Image(new ByteArrayInputStream(imageData));
//        } catch (Exception e) {
//            System.err.println("Error loading image: " + e.getMessage());
//            return null;
//        }
//    }

//    private void updateButtonVisibility() {
//        boolean isMember = volunteerGroupDAO.isVolunteerInGroup(currentUser.getVolunteer_id(),
//                currentVolunteerGroup.getGroup_id());
//        boolean isLeader = currentVolunteerGroup.getGroupLeader().equals(currentUser.getVolunteer_id());
//
//        // Default hide all buttons first
//        leaveLeaderButton.setVisible(false);
//        editButton.setVisible(false);
//        joinButton.setVisible(false);
//        leaveButton.setVisible(false);
//
//        if (isLeader) {
//            leaveLeaderButton.setVisible(true);
//            editButton.setVisible(true);
//        } else if (isMember) {
//            leaveButton.setVisible(true);
//        } else {
//            joinButton.setVisible(true);
//        }
//    }

    @FXML
    public void toEditPage(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/volunteergrplead/editVolunteerGroup.fxml"));
        Parent root = loader.load();

        Stage stage = new Stage();
        stage.setScene(new Scene(root));
        stage.setTitle("Edit Volunteer Group");
        stage.show();
    }

    @FXML
    public void handleLeaveLeader(ActionEvent event){

    }

    @FXML
    public void handleJoin(ActionEvent event){

    }

    @FXML
    public void handleLeave(ActionEvent event){

    }

}
