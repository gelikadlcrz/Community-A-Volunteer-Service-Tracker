package com.queriosity.application.controller.VolunteerGroupEdit;

import com.queriosity.application.controller.HomepageController;
import com.queriosity.application.controller.VolGrpDetailsPageController;
import com.queriosity.application.model.Volunteer;
import com.queriosity.application.model.VolunteerGroup;
import com.queriosity.application.model.dao.impl.MembershipDAOImpl;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.shape.Circle;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.sql.SQLException;

public class EditVolunteerGroupMembersItemController {

    @FXML
    private ChoiceBox<String> choiceBox;

    @FXML
    private Label nameLabel;

    @FXML
    private ImageView profileImageView;

    @FXML
    private Circle statusCircle;

    @FXML
    private Label statusLabel;

    @FXML
    private AnchorPane tileRoot;

    private HomepageController homepageController;

    MembershipDAOImpl membershipDAO = new MembershipDAOImpl();

    private Volunteer volunteer;
    private VolunteerGroup volunteerGroup;

    public EditVolunteerGroupMembersItemController(Volunteer volunteer, VolunteerGroup volunteerGroup) {
        this.volunteer = volunteer;
        this.volunteerGroup = volunteerGroup;
    }

    public EditVolunteerGroupMembersItemController() {
    }

    public void setHomepageController(HomepageController homepageController) {
        this.homepageController = homepageController;
    }

    public void initialize() {
        // Set volunteer info
        if (volunteer != null) {
            nameLabel.setText(volunteer.getFirstName() + " " + volunteer.getLastName());

            if (volunteer.getVolProfileimg() != null) {
                ByteArrayInputStream bis = new ByteArrayInputStream(volunteer.getVolProfileimg());
                Image img = new Image(bis);
                profileImageView.setImage(img);
            }
        }

        // Initialize ChoiceBox
        choiceBox.getItems().addAll("Remove from Group", "Set as Leader");
        choiceBox.setOnAction(event -> {
            handleChoiceAction(choiceBox.getValue());
            choiceBox.getSelectionModel().clearSelection(); // Clear selection to hide text
        });
    }

    private void handleChoiceAction(String choice) {
        if (choice == null) return;

        String message = switch (choice) {
            case "Remove from Group" -> "Are you sure you want to remove this member from the group?";
            case "Set as Leader" -> "Are you sure you want to set this member as the leader?";
            default -> null;
        };

        if (message != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmation");
            alert.setHeaderText(null);
            alert.setContentText(message);

            alert.showAndWait().ifPresent(response -> {
                switch (choice) {
                    case "Remove from Group" -> handleRemoveVolunteer();
                    case "Set as Leader" -> handleSetLeader();
                }
            });
        }
    }

    private void handleRemoveVolunteer() {
        membershipDAO.removeMembership(volunteer.getVolunteer_id(), volunteerGroup.getGroup_id());
        System.out.println("Removing volunteer: " + volunteer.getVolunteer_id());
    }

    private void handleSetLeader() {
        try {
            membershipDAO.setNewLeader(volunteerGroup.getGroup_id(), volunteer.getVolunteer_id());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        toGroupDetails();

        System.out.println("Setting volunteer as leader: " + volunteer.getVolunteer_id());
        toGroupDetails();


    }

    public void setVolunteer(Volunteer volunteer) {
        this.volunteer = volunteer;
    }

    public void setVolunteerGroup(VolunteerGroup volunteerGroup) {
        this.volunteerGroup = volunteerGroup;
    }

    public void toGroupDetails(){
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/VolGrpDetailsPage.fxml"));
        Parent content = null;
        try {
            content = loader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


        VolGrpDetailsPageController detailsPageController = loader.getController();
        HBox hBoxMainRight = homepageController.gethBoxMainRight();

        detailsPageController.setCurrentVolunteerGroup(volunteerGroup);
        detailsPageController.setCurrentUser(homepageController.getCurrentUser());
        detailsPageController.setHomepageController(homepageController);
        hBoxMainRight.getChildren().clear();
        hBoxMainRight.getChildren().add(content);
    }
}
