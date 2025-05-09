package com.queriosity.application.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.io.IOException;

public class HomepageController {
    @FXML private HBox hBoxMainRight;
    @FXML private Button btnActiveService;

    @FXML public void initialize(){

    }

    public void onbtnActiveServiceClick(){

    }


    public void toCreateGroupView() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/volunteergrplead/CreateServiceType.fxml"));
        Parent root = loader.load();

        Stage stage = new Stage();
        stage.setScene(new Scene(root));
        stage.setTitle("Create Group");
        stage.show();
    }
}
