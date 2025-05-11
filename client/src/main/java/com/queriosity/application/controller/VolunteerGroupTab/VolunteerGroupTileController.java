package com.queriosity.application.controller.VolunteerGroupTab;

import com.queriosity.application.controller.VolGrpDetailsPageController;
import com.queriosity.application.model.Service;
import com.queriosity.application.model.VolunteerGroup;
import com.queriosity.application.model.dao.VolunteerGroupDAO;
import com.queriosity.application.model.dao.impl.VolunteerGroupDAOImpl;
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

    private Connection connect() {
        try {
            String url = "jdbc:mysql://127.0.0.1:3306/Queriosity";
            String user = "root";
            String password = "";
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            System.err.println("ERROR: Failed to connect to database: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    public void setGroup(VolunteerGroup volunteerGroup) throws SQLException {
        System.out.println("Loaded vol group: " + volunteerGroup.getGroupName());

        Connection conn = connect();
        if (conn == null) {
            System.err.println("Failed to connect to database");
        }

        volunteerGroupService = new VolunteerGroupDAOImpl(conn);
        String groupName = volunteerGroup.getGroupName();

//        int totalMembers = volunteerGroupService.getTotalMembers(volunteerGroup.getGroup_id());

        groupNameTextD.setText(groupName);
//        TotalMemTextD.setText(String.valueOf(totalMembers) + " Total Members");

        //TODO Create a stored procedure that counts active members of this group

        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
        } catch (SQLException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }

}
