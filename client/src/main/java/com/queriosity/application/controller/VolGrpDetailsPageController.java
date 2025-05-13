package com.queriosity.application.controller;

import com.queriosity.application.controller.VolunteerGroupEdit.EditVolunteerGroupController;
import com.queriosity.application.model.Service;
import com.queriosity.application.model.Volunteer;
import com.queriosity.application.model.VolunteerGroup;
import com.queriosity.application.model.dao.impl.ServicesDAOImpl;
import com.queriosity.application.model.dao.impl.VolunteerDAOImpl;
import com.queriosity.application.model.dao.impl.VolunteerGroupDAOImpl;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.ImagePattern;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import javafx.scene.shape.Rectangle;

import static javax.swing.JOptionPane.showMessageDialog;

public class VolGrpDetailsPageController {
    @FXML private ImageView groupCoverImg;
    @FXML private ImageView groupProfileImg;
    @FXML private Rectangle groupCoverRectangle;
    @FXML private Rectangle groupProfileRectangle;
    @FXML private TextField groupName;
    @FXML private Label noOfParticipants;
    @FXML private Label noOfActiveParticipants;
    @FXML private Button leaveLeaderButton;
    @FXML private Button editButton;
    @FXML private Button joinButton;
    @FXML private Button leaveButton;
    @FXML private GridPane gridForService;
    @FXML private GridPane gridForMember;


    private Connection connection;
    private ServicesDAOImpl servicesDAO;
    private VolunteerGroupDAOImpl volunteerGroupDAO;
    private VolunteerDAOImpl volunteerDAO;

    private Volunteer currentUser;
    private VolunteerGroup currentVolunteerGroup;
    private HomepageController homepageController;

    public void initialize(){
        connection = DataBaseConnectionController.getConnection();
        servicesDAO = new ServicesDAOImpl(connection);
        volunteerGroupDAO = new VolunteerGroupDAOImpl(connection);
        volunteerDAO = new VolunteerDAOImpl(connection);
        groupCoverRectangle.setVisible(false);
        groupProfileRectangle.setVisible(false);

        leaveLeaderButton.setVisible(false);
        leaveLeaderButton.setDisable(true);
        leaveLeaderButton.setMouseTransparent(true);

        editButton.setVisible(false);
        editButton.setDisable(true);
        editButton.setMouseTransparent(true);

        joinButton.setVisible(false);
        joinButton.setDisable(true);
        joinButton.setMouseTransparent(true);

        leaveButton.setVisible(false);
        leaveButton.setDisable(true);
        leaveButton.setMouseTransparent(true);
    }

    public void setCurrentUser(Volunteer currUser){
        this.currentUser = currUser;
        if(currentUser != null && currentVolunteerGroup != null){
            loadGroupDetails();
            updateButtonVisibility();
            loadMembersOfGroup();
        }
    }
    public void setCurrentVolunteerGroup(VolunteerGroup currVolunteerGroup) {
        this.currentVolunteerGroup = currVolunteerGroup;
        if (currentVolunteerGroup != null && currentUser !=null) {
            loadGroupDetails();
            updateButtonVisibility();
            loadMembersOfGroup();
        }
    }
    public void setHomepageController(HomepageController homepageController) {
        this.homepageController = homepageController;
    }

    public void loadGroupDetails() {
        if (currentVolunteerGroup != null) {
            groupName.setText(currentVolunteerGroup.getGroupName());
            try {
                noOfParticipants.setText(String.valueOf(volunteerGroupDAO.getTotalMembers(currentVolunteerGroup.getGroup_id())));
                noOfActiveParticipants.setText(String.valueOf(volunteerGroupDAO.getTotalActiveMembers(currentVolunteerGroup.getGroup_id())));

                // Load services for this group
                loadServicesOfGroup();
            } catch (SQLException e) {
                e.printStackTrace();
            }
            // Load group profile image if available
            if (currentVolunteerGroup.getGrpProfileImg() != null) {
                groupProfileRectangle.setVisible(true);
                groupProfileImg.setVisible(false);
                groupProfileRectangle.setFill(new ImagePattern(convertByteArrayToImage(currentVolunteerGroup.getGrpProfileImg())));

            } else {
                // Set a default image if no profile image exists
                groupProfileImg.setImage(new Image(getClass().getResourceAsStream("/com/queriosity/images/default_groupprofile.png")));
            }

            // Load group cover image if available
            if (currentVolunteerGroup.getGrpHeader() != null) {
                groupCoverRectangle.setVisible(true);
                groupCoverImg.setVisible(false);
                groupCoverRectangle.setFill(new ImagePattern(convertbyteArrayToCoverImage(currentVolunteerGroup.getGrpHeader())));
            } else {
                // Set a default image if no cover image exists
                groupCoverImg.setImage(new Image(getClass().getResourceAsStream("/com/queriosity/images/default_groupcover.png")));
            }
        }
    }
    private void loadServicesOfGroup() throws SQLException {
        gridForService.getChildren().clear(); // Clear existing services

        List<Service> services = null;
        try {
            services = servicesDAO.getAllServicesByGroup(currentVolunteerGroup.getGroup_id());
        } catch (Exception e) {
            showAlert("Error", "Failed to load services");
            e.printStackTrace();
        }

        int row = 1;
        int col = 0;

        for (Service service : services) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/VolGrpServiceTile.fxml"));
                FlowPane serviceTile = loader.load();

                VolGrpServiceTileController controller = loader.getController();
                controller.setCurrentUser(currentUser);
                controller.setService(service);

                // Add to grid
                gridForService.add(serviceTile, col, row++);


            } catch (IOException e) {
                e.printStackTrace();
                System.err.println("Failed to load service tile for: " + service.getServiceName());
            }
        }
    }
    public void loadMembersOfGroup() {
        gridForMember.getChildren().clear(); // Clear existing members

        try {
            List<Volunteer> members = volunteerDAO.getVolunteersOfGroup(currentVolunteerGroup.getGroup_id());

            int row = 1;
            int col = 0;

            for (Volunteer member : members) {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/VolGrpMemberTile.fxml"));
                    AnchorPane memberTile = loader.load();

                    VolGrpMemberTileController controller = loader.getController();
                    controller.setCurrentUser(currentUser);
                    controller.setCurrentVolunteerGroup(currentVolunteerGroup);
                    controller.setMember(member);
                    controller.loadMemberDetails();
                    // Add to grid
                    gridForMember.add(memberTile, col, row++);

                } catch (IOException e) {
                    e.printStackTrace();
                    System.err.println("Failed to load member tile for: " + member.getFirstName());
                }
            }
        } catch (Exception e) {
            showAlert("Error", "Failed to load group members");
            e.printStackTrace();
        }
    }
    private Image convertByteArrayToImage(byte[] imageData) {
        try {
            if (imageData == null || imageData.length == 0) {
                return new Image(getClass().getResourceAsStream("/com/queriosity/images/default_groupprofile.png"));
            }
            Image img = new Image(new ByteArrayInputStream(imageData));
            if (img.isError()) {
                throw new Exception("Image loading error");
            }
            return img;
        } catch (Exception e) {
            System.err.println("Error loading image: " + e.getMessage());
            return new Image(getClass().getResourceAsStream("/com/queriosity/images/default_groupprofile.png"));
        }
    }
    private Image convertbyteArrayToCoverImage(byte[] imageData) {
        try {
            if (imageData == null || imageData.length == 0) {
                return new Image(getClass().getResourceAsStream("/com/queriosity/images/default_groupcover.png"));
            }
            Image img = new Image(new ByteArrayInputStream(imageData));
            if (img.isError()) {
                throw new Exception("Image loading error");
            }
            return img;
        } catch (Exception e) {
            System.err.println("Error loading image: " + e.getMessage());
            return new Image(getClass().getResourceAsStream("/com/queriosity/images/default_groupcover.png"));
        }
    }

    private void updateButtonVisibility() {
        boolean isMember = isCurrentUserMember();
        boolean isLeader = isCurrentUserLeader();

        // Hide and disable all buttons
        leaveLeaderButton.setVisible(false);
        leaveLeaderButton.setDisable(true);
        leaveLeaderButton.setMouseTransparent(true);

        editButton.setVisible(false);
        editButton.setDisable(true);
        editButton.setMouseTransparent(true);

        joinButton.setVisible(false);
        joinButton.setDisable(true);
        joinButton.setMouseTransparent(true);

        leaveButton.setVisible(false);
        leaveButton.setDisable(true);
        leaveButton.setMouseTransparent(true);

        if (isLeader) {
            leaveLeaderButton.setVisible(true);
            leaveLeaderButton.setDisable(false);
            leaveLeaderButton.setMouseTransparent(false);

            editButton.setVisible(true);
            editButton.setDisable(false);
            editButton.setMouseTransparent(false);

        } else if (isMember) {
            leaveButton.setVisible(true);
            leaveButton.setDisable(false);
            leaveButton.setMouseTransparent(false);
        } else {
            joinButton.setVisible(true);
            joinButton.setDisable(false);
            joinButton.setMouseTransparent(false);
        }
    }

    @FXML
    public void toEditPage(ActionEvent event) throws IOException {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/volunteergrp/editVolunteerGroup.fxml"));
            Parent editVolGrpServices = null;
            try {
                editVolGrpServices = loader.load();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            EditVolunteerGroupController prevController = loader.getController();
            prevController.setHomepageController(homepageController);
            prevController.setVolunteerGroup(currentVolunteerGroup);
            prevController.switchToServices(new ActionEvent());

            HBox parentHBox = homepageController.gethBoxMainRight();

            if (parentHBox != null) {
                parentHBox.getChildren().clear();
                parentHBox.getChildren().setAll(editVolGrpServices);
            } else {
                System.out.println();
            }
    }
    @FXML
    public void toViewAllMembersView() {
        try {
            // Load the ParticipantsPage.fxml
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/members-page.fxml"));
            Parent membersPage = loader.load();

            // Get the controller and set necessary data
            MembersPageController membersPageController = loader.getController();
            membersPageController.setCurrentGroupId(this.currentVolunteerGroup.getGroup_id());
            membersPageController.setCurrentUser(this.currentUser);
            membersPageController.setHomepageController(homepageController);
            membersPageController.setVolunteerGroup(currentVolunteerGroup);

            HBox parentHBox = homepageController.gethBoxMainRight();
            // Inject the loaded page into the parent HBox
            if (parentHBox != null) {
                parentHBox.getChildren().clear();
                parentHBox.getChildren().add(membersPage);
            } else {
                showAlert("Navigation Error", "Parent container not set.");
            }
        } catch (IOException ioe) {
            ioe.printStackTrace(); // Optional for debugging
            showAlert("Error loading participants view.", ioe.getMessage());
            ioe.printStackTrace();
        }
    }




    private boolean isCurrentUserLeader() {
        try {
            return volunteerDAO.isVolunteerLeader(
                    currentUser.getVolunteer_id(),
                    currentVolunteerGroup.getGroup_id()
            );
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private boolean isCurrentUserMember() {
        try {
            return volunteerDAO.isVolunteerInGroup(
                    currentUser.getVolunteer_id(),
                    currentVolunteerGroup.getGroup_id()
            );
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @FXML
    public void handleLeaveLeader(ActionEvent event) {
        if (isCurrentUserLeader()) {
            showAlert("Cannot Leave Group",
                    "You cannot leave the group as you are the leader. " +
                            "Please assign a new leader before leaving.");
        }
    }

    @FXML
    public void handleJoin(ActionEvent event){
        try {
            if (volunteerGroupDAO.addVolunteerToGroup(currentUser.getVolunteer_id(), currentVolunteerGroup.getGroup_id(), "active")) {
                updateButtonVisibility();
                loadGroupDetails();
                loadMembersOfGroup();
                showAlert("Success", "Successfully joined the group!");
            } else {
                showAlert("Error", "You are already a member of this group");
            }
        } catch (SQLException e) {
            showAlert("Error", "Failed to join group: " + e.getMessage());
        }

    }

    @FXML
    public void handleLeave(ActionEvent event){
        try {
            if (volunteerGroupDAO.removeVolunteerFromGroup(currentUser.getVolunteer_id(), currentVolunteerGroup.getGroup_id())) {
                List<Service> serviceList = servicesDAO.getAllServicesByGroup(currentVolunteerGroup.getGroup_id());
                for(Service service: serviceList){
                    servicesDAO.removeVolunteerFromService(currentUser.getVolunteer_id(), service.getService_id());
                }
                updateButtonVisibility();
                loadGroupDetails();
                loadMembersOfGroup();
                showAlert("Success", "Successfully left the group");
            } else {
                showAlert("Error", "You weren't a member of this group");
            }
        } catch (SQLException e) {
            showAlert("Error", "Failed to leave group: " + e.getMessage());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void showAlert(String title, String message){
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

}
