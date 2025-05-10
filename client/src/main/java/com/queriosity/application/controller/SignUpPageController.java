package com.queriosity.application.controller;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import com.queriosity.application.model.*;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.DatePicker;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.io.IOException;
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
     * When button is clicked, insert new volunteer to the DB and move screen to homepage
     * @param event
     */
    @FXML
    public void createAccount(MouseEvent event) {



    }

    @FXML
    public void initialize() {

        /* Change default mm/dd/yyyy to <pattern> */
        dateOfBirthPicker.setConverter(new StringConverter<LocalDate>() {

            final String pattern = "yyyy/mm/dd";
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

    public void setConnection(Connection connection) {
        this.connection = connection;
    }
}
