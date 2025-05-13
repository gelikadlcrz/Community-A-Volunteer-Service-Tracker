package com.queriosity.application.controller;

import com.queriosity.application.model.Volunteer;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.event.Event;

import com.queriosity.application.model.dao.impl.VolunteerDAOImpl;

import java.io.IOException;
import java.sql.DriverManager;
import java.sql.SQLException;

public class LoginPageController {

    @FXML public TextField cnumTextField;
    @FXML public PasswordField pwTextField;
    @FXML public HBox logSignContainer;

    private Volunteer loggedInUser;
    private VolunteerDAOImpl volDAO;

    /**
     * Goes to sign-up page
     * @param event event of the input
     */
    @FXML
    public void goToSignup(MouseEvent event) {

        switchScene("signup-page", event);
    }

    /**
     * before going to the homepage, validate if user is in the db. If user is not in the db or password is wrong,
     * pass an alert or throw an exception
     * @param event event of the input
     */
    @FXML
    public void goToHomepage(MouseEvent event) {

        String cnum = cnumTextField.getText(), pw = pwTextField.getText();
        System.out.println(pw);

        /* Validation goes here */
        if (cnum.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setContentText("Please type your contact number");
            alert.show();
            return;
        }

        if (pw.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setContentText("Please type your password");
            alert.show();
            return;
        }

        loggedInUser = volDAO.getVolunteer(cnum);
        if (loggedInUser == null) {

            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setContentText("Contact number not found. Please sign-up");
            alert.show();
            return;
        }

        if (volDAO.passwordCorrect(cnum, pw)) {
            try {
                loadHomepage(event);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            System.out.println(loggedInUser.getFirstName() + " logged in");


            //switchScene("homepage", event);

        } else {

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("Incorrect password");
            alert.show();
        }
        System.out.println(loggedInUser.getFirstName() + "is logged in");
    }

    public void loadHomepage(MouseEvent event) throws IOException{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/homepage.fxml"));
        Parent root = loader.load();
        HomepageController homepageController = loader.getController();
        homepageController.setCurrentUser(loggedInUser);
        System.out.println("Loading homepage for user: " + loggedInUser.getFirstName());
        try {
            homepageController.loadTiles();
            System.out.println("Membership tiles loaded successfully");
        } catch (Exception e) {
            System.err.println("Error loading membership tiles: " + e.getMessage());
            e.printStackTrace();
        }
        try {
            homepageController.loadYourGroupTiles();
            System.out.println("Your group tiles loaded successfully");
        } catch (Exception e) {
            System.err.println("Error loading your group tiles: " + e.getMessage());
            e.printStackTrace();
        }
        try {
            homepageController.setLabels();
            System.out.println("Labels loaded successfully for " + loggedInUser);
        }catch (Exception e){
            System.err.println("Error loading label");
        }
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }
    @FXML
    public void initialize() throws SQLException {
        volDAO = new VolunteerDAOImpl(DataBaseConnectionController.getConnection());
    }

    /**
     * Export this controller from FXMLLoader to access this method.
     * @return user that was logged in
     */
    public Volunteer getLoggedInUser() {
        return loggedInUser;
    }

    /**
     * Takes the filename of the FXML and the event. The event is used to take the window of the input
     * @param fxmlFileName filename of the FXML
     * @param event event of the input
     */
    private void switchScene(String fxmlFileName, Event event) {

        try {

            Parent root = FXMLLoader.load(getClass().getResource("/com/queriosity/" + fxmlFileName + ".fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {

            System.err.println("Could not find " + fxmlFileName + ".fxml");
            throw new RuntimeException(e);
        }
    }


}
