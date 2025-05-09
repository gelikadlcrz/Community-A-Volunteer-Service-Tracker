package com.queriosity.application.controller.VolunteerGroupTab;

import com.queriosity.application.controller.VolGrpDetailsPageController;
import com.queriosity.application.model.Service;
import com.queriosity.application.model.VolunteerGroup;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Display top 3 latest volunteer groups with their corresponding active members and total members
 */
public class VolunteerGroupTileController {

    @FXML Text groupNameTextD;
    @FXML Text ActiveMemTextD;
    @FXML Text TotalMemTextD;
    @FXML ImageView groupImageViewD;
    @FXML Button VolunteerGroupDetailsButton;

    private VolunteerGroup volunteerGroup;

    public void initialize(){
        VolunteerGroupDetailsButton.setOnAction(actionEvent -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/VolGrpDetailsPage.fxml"));
                AnchorPane root = loader.load();
                VolGrpDetailsPageController controller = loader.getController();
                //controller setVolunteerGroup(volunteerGroup) or something
                // There should be a way to pass current to group details
                Scene secondScene = new Scene(root);
                Stage secondStage = new Stage();
                secondStage.setScene(secondScene);
                secondStage.show();



            } catch (IOException e) {
                e.printStackTrace();
            }
        });

    }

    public void setGroup(VolunteerGroup volunteerGroup){
        System.out.println("Loaded vol group: " + volunteerGroup.getGroupName());

        String groupName = volunteerGroup.getGroupName();
        //TODO Create a stored procedure that counts the number of members and active ones, Image for group
        //String activeMem = volunteerGroup...
        //String totalMem = volunteerGroup...
        //Image image = volunteerGroup.getImage if meron
        groupNameTextD.setText(groupName);
//        ActiveMemTextD.setText(activeMem);
//        TotalMemTextD.setText(totalMem);
    }

}
