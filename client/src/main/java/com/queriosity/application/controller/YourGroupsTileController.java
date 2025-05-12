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
