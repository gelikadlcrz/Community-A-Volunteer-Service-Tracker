package com.queriosity;

import com.queriosity.impl.VolunteerGroupDAOImpl;
import com.queriosity.model.Volunteer;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.*;

import java.util.List;


public class DataVolunteerManagement extends Application {
    private static Connection connection;

    public DataVolunteerManagement() {}

    public void setConnection() {
        try{
            connection = DriverManager.getConnection("jdbc:mysql://127.0.0.1:3306/Queriosity",
                    "root",
                    "queriosity123");

        } catch (SQLException e) {
            e.printStackTrace();
        }

    }

    public static void main(String[] args) throws SQLException {
        launch(args);

        //for testing
        DataVolunteerManagement manager = new DataVolunteerManagement();
        manager.setConnection();

        Statement statement = connection.createStatement();
        ResultSet resultSet = statement.executeQuery("SELECT * FROM membership");

        while (resultSet.next()){
            System.out.println(resultSet.getString("membership_status"));
            System.out.println(resultSet.getString("volunteer_id"));
        }

        System.out.println(connection.getMetaData().getURL());
        System.out.println(connection.getMetaData().getUserName());
        System.out.println(connection.getMetaData().getDatabaseProductName());
        System.out.println(connection.getMetaData().getDatabaseProductVersion());
        //testing if add grp works
        VolunteerGroupDAOImpl test = new VolunteerGroupDAOImpl(connection);
        test.createVolGroup("test", "t1", "v1");
    }

    public List<Volunteer>getVolunteers() {
        return null;
    }

    public List<Volunteer> getVolunteersByGroup(String groupName) {
        return null;
    }

    public void addVolunteer(Volunteer vol) {}

    public void updateVolunteer(Volunteer vol, String volunteer_id) {}

    public List<Volunteer> searchVolunteer(String volunteerName) {
        return null;
    }

    @Override
    public void start(Stage stage) {
        try {
            stage = new Stage();
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com.queriosity/Server.fxml"));
            Scene scene = new Scene(fxmlLoader.load());
            stage.setTitle("Server");
            stage.setResizable(false);
            stage.setScene(scene);
            stage.show();
        } catch (IOException ioe) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText("Cannot display Server Screen. Please try again later. Error: " + ioe.getMessage());
            alert.showAndWait();
        }
    }
}

