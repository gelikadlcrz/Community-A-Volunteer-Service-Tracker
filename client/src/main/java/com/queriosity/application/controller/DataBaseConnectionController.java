package com.queriosity.application.controller;

import com.queriosity.application.controller.VolunteerGroupEdit.EditVolunteerGroupApp;
import com.queriosity.application.model.Volunteer;
import com.queriosity.application.model.VolunteerGroup;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.*;
import java.util.Properties;
import java.io.InputStream;

public class DataBaseConnectionController {
    @FXML private TextField usernameTextField;
    @FXML private TextField passwordTextField;
    @FXML private Button connectButton;
    private final Properties dbProperties = new Properties();
    private static Connection connection;

    //for testing
    private Volunteer currentUser = new Volunteer("v1"); //for testing only, will update once login is implemented
    private VolunteerGroup createdGroup = new VolunteerGroup("g4");
    @FXML
    public void initialize() {
        loadDatabaseProperties();
        usernameTextField.setOnKeyPressed(this::handleKeyPressed);
        passwordTextField.setOnKeyPressed(this::handleKeyPressed);
        connectButton.setOnAction(_ -> handleConnectButtonClick());
    }

    private void loadDatabaseProperties() {
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("db.properties")) {
            if (input == null) {
                showErrorDialog("Configuration Error", "Could not load db.properties file.");
                connectButton.setDisable(true);
                return;
            }
            dbProperties.load(input);
        } catch (IOException ioe) {
            showErrorDialog("Configuration Error", "Error loading db.properties: " + ioe.getMessage());
            connectButton.setDisable(true);
        }
    }

    private void handleConnectButtonClick() {
        String un = usernameTextField.getText();
        String pw = passwordTextField.getText();
        String username = dbProperties.getProperty("db.username");
        String password = dbProperties.getProperty("db.password");
        System.out.println(username);
        System.out.println(password);

        if (un == null || un.isEmpty() || pw == null || pw.isEmpty()) {
            showErrorDialog("Empty Fields", "Please enter both username and password.");
            return;
        }

        if (un.equals(username) && pw.equals(password)) {
            connectToDB(un, pw); // Use validated credentials to connect
        } else {
            showErrorDialog("Authentication Failed", "Incorrect username or password.");
        }
    }

    private void connectToDB(String username, String password) {
        String dbUrl = dbProperties.getProperty("db.url");

        if (dbUrl == null) {
            showErrorDialog("Configuration Error", "Database URL is missing in db.properties.");
            return;
        }

        try{
            connection = DriverManager.getConnection(dbUrl, username, password);
            toSignUp();
            Stage stage = (Stage) connectButton.getScene().getWindow();
            stage.close();
        } catch (SQLException e) {
            showErrorDialog("SQL Exception", "Failed to establish a SQL Connection: " + e.getMessage());
        }
    }

    private void handleKeyPressed(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            handleConnectButtonClick();
        }
    }

    private void toSignUp() {
        try {
            Stage stage = new Stage();
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/queriosity/signup-page.fxml"));
            Scene scene = new Scene(fxmlLoader.load());
            stage.setTitle("Volunteer Sign Up");
            stage.setResizable(false);
            stage.setScene(scene);
            stage.show();
        } catch (IOException ioe) {
            showErrorDialog("Error", "Cannot display Volunteer Sign Up Screen. Please try again later. Error: " + ioe.getMessage());
        }
//        for testing
//        try {
////            toCreateVolGroup();
//            toVolGrpDetailsPage();
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
    }

    protected static void showErrorDialog(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static Connection getConnection(){
        return connection;
    }
//        for testing
//    public void toCreateVolGroup() throws IOException {
//        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/volunteergrplead/CreateVolGrp.fxml"));
//        Parent root = loader.load();
//
//        Stage stage = new Stage();
//        stage.setScene(new Scene(root));
//        stage.setTitle("Create Service Type");
//        stage.show();
//
//    }
    public void toVolGrpDetailsPage() throws IOException{

        EditVolunteerGroupApp prog = new EditVolunteerGroupApp();
        try {
            prog.start(new Stage());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }


        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/VolGrpDetailsPage.fxml"));
        Parent root = loader.load();

        VolGrpDetailsPageController controller = loader.getController();
        controller.setCurrentUser(currentUser);
        controller.setCurrentVolunteerGroup(createdGroup);

        Stage stage = new Stage();
        stage.setScene(new Scene(root));
        stage.setTitle("Volunteer Group Details Page");
        stage.show();
    }
}