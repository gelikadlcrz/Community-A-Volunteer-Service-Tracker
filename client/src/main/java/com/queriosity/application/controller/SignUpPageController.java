package com.queriosity.application.controller;
import com.queriosity.application.model.dao.impl.VolunteerDAOImpl;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import com.queriosity.application.model.*;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.DatePicker;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.io.IOException;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import java.sql.Connection;

public class SignUpPageController {

    @FXML public TextField fnameTextField;
    @FXML public TextField lnameTextField;
    @FXML public TextField conNumTextField;
    @FXML public DatePicker dateOfBirthPicker;
    @FXML public TextField addressTextField;
    @FXML public PasswordField pwTextField;
    @FXML public PasswordField confirmTextField;
    @FXML public HBox logSignContainer;

    private Connection connection;
    private VolunteerDAOImpl volDAO;

    /**
     * Goes back to Login page
     * @param event
     */
    @FXML
    public void goToLogin(MouseEvent event) {

        try {

            /* Switch scene */
            Parent root = FXMLLoader.load(getClass().getResource("/com/queriosity/login-page.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {

            System.err.println("Could not find FXML");
            throw new RuntimeException(e);
        }
    }

    /**
     * When button is clicked, insert new volunteer to the DB and move screen to login
     * @param event
     */
    @FXML
    public void createAccount(MouseEvent event) {

        if (!pwTextField.getText().equals(confirmTextField.getText())) {

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("Password and confirm password is not the same. Please try again");
            alert.show();
            return;
        }

        if (fieldsAreEmpty()) {

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("Please fill up the empty fields");
            alert.show();
            return;
        }

        if (volDAO.isAVolunteer(conNumTextField.getText())) {

            /*
            Because we have the volunteer's contact in the DB, there is supposed to be an input that would
            send the volunteer's password as a text message. That isn't possible right now.
             */
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setContentText("Are you sure you are a new volunteer? Contact the administrator in case you forgot your password.");
            alert.show();
            return;
        }

        String volid = "v" + (volDAO.countVolunteers()+1);
        Volunteer newVol = new Volunteer(volid, fnameTextField.getText(),
                lnameTextField.getText(), conNumTextField.getText(), addressTextField.getText(),
                dateOfBirthPicker.getValue());

        volDAO.insertVolunteer(newVol, pwTextField.getText());

        // go to login after inserting user
        goToLogin(event);
    }

    @FXML
    public void initialize() {

        try {

            volDAO = new VolunteerDAOImpl(DriverManager.getConnection("jdbc:mysql://localhost:3306/queriosity", "root", "password"));
        } catch (SQLException e) {

            System.err.println("Could not connect");
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }

        /* Change default mm/dd/yyyy to <pattern> */
        dateOfBirthPicker.setConverter(new StringConverter<LocalDate>() {

            final String pattern = "yyyy/MM/dd";
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern(pattern);

            // {dateOfBirthPicker.setPromptText(pattern);}

            @Override
            public String toString(LocalDate localDate) {
                if (localDate != null)
                    return dtf.format(localDate);
                else
                    return "";
            }

            @Override
            public LocalDate fromString(String s) {
                if (s != null && !s.isEmpty())
                    return LocalDate.parse(s);
                else
                    return null;
            }
        });
    }

    /**
     * Checks if one or more text fields are empty
     * @return true if there are empty fields, false if all fields are complete
     */
    private boolean fieldsAreEmpty() {
        return fnameTextField.getText() == null ||
                lnameTextField.getText() == null ||
                conNumTextField.getText() == null ||
                dateOfBirthPicker.getValue() == null ||
                addressTextField.getText() == null ||
                pwTextField.getText() == null ||
                confirmTextField == null ||
                fnameTextField.getText().isEmpty() ||
                lnameTextField.getText().isEmpty() ||
                conNumTextField.getText().isEmpty() ||
                addressTextField.getText().isEmpty() ||
                pwTextField.getText().isEmpty() ||
                confirmTextField.getText().isEmpty();
    }

    public void setConnection(Connection connection) {
        this.connection = connection;
    }
}
