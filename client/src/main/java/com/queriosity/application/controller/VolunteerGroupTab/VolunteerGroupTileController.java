package com.queriosity.application.controller.VolunteerGroupTab;

import com.queriosity.application.controller.DataBaseConnectionController;
import com.queriosity.application.controller.HomepageController;
import com.queriosity.application.controller.VolGrpDetailsPageController;
import com.queriosity.application.model.Service;
import com.queriosity.application.model.VolunteerGroup;
import com.queriosity.application.model.dao.VolunteerGroupDAO;
import com.queriosity.application.model.dao.impl.VolunteerDAOImpl;
import com.queriosity.application.model.dao.impl.VolunteerGroupDAOImpl;
import javafx.event.ActionEvent;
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
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// TODO Number of Active Members, Search function, Active Services
public class VolunteerGroupTileController {

    @FXML Text groupNameTextD;
    @FXML Text ActiveMemTextD;
    @FXML Text TotalMemTextD;
    @FXML ImageView groupImageViewD;
    @FXML Button VolunteerGroupDetailsButton;

    VolunteerGroupDAOImpl volunteerGroupService = new VolunteerGroupDAOImpl();
    private HomepageController homepageController;
    private VolunteerGroup volunteerGroup;

    public void initialize(){

    }

    public void loadDetailsButton(){
        VolunteerGroupDetailsButton.setOnAction(actionEvent -> {
            try {
                // Instead of opening a new window, use the HomepageController to switch the view
                homepageController.toVolGrpDetailsPage(volunteerGroup);
            } catch (Exception e) {
                System.err.println("Error in onbtnViewDetailsClick: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }

    private Connection connect() {
        return DataBaseConnectionController.getConnection();
    }
    public void setHomepageController(HomepageController homepageController){
        this.homepageController = homepageController;
    }
    public void setVolunteerGroup(VolunteerGroup volunteerGroup){
        this.volunteerGroup = volunteerGroup;
    }

    public void setGroup(VolunteerGroup volunteerGroup) throws SQLException {
        System.out.println("Loaded vol group: " + volunteerGroup.getGroupName());

        Connection conn = connect();
        if (conn == null) {
            System.err.println("Failed to connect to database");
        }

        volunteerGroupService = new VolunteerGroupDAOImpl(conn);
        String groupName = volunteerGroup.getGroupName();
        ActiveMemTextD.setFill(Color.FORESTGREEN);
        ActiveMemTextD.setText(volunteerGroupService.getTotalActiveMembers(volunteerGroup.getGroup_id()) + " Active Members");


        groupNameTextD.setText(groupName);
        TotalMemTextD.setText(volunteerGroupService.getTotalMembers(volunteerGroup.getGroup_id()) + " Total Members");
        System.out.println(volunteerGroupService.getTotalMembers(volunteerGroup.getGroup_id()));
        System.out.println(volunteerGroupService.getTotalActiveMembers(volunteerGroup.getGroup_id()));

    }

    @FXML
    void toDetailsPage(ActionEvent event) {
        try {
            homepageController.toVolGrpDetailsPage(volunteerGroup);
            System.out.println(volunteerGroup.getGroupName());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

}
