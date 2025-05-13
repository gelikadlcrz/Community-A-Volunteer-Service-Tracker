package com.queriosity.application.controller.VolunteerGroupEdit;

import com.queriosity.application.controller.DataBaseConnectionController;
import com.queriosity.application.model.Recipient;
import com.queriosity.application.model.ServiceType;
import com.queriosity.application.model.dao.impl.RecipientDAOImpl;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

public class AddRecipientController {

    @FXML public Text serviceTitleLabel;
    @FXML public TextField nameTextField;
    @FXML public TextField locationField;
    @FXML public TextField cnumTextField;
    @FXML public TextField emailTextField;
    @FXML public ChoiceBox<String> typeChoiceBox;
    @FXML public Button cancelButton;
    @FXML public Button confirmButton;

    private RecipientDAOImpl recipDAO;

    private EditServiceController esc;

    public void confirm(MouseEvent event) {

        String recName = nameTextField.getText(),
        location = locationField.getText(),
        cnum = cnumTextField.getText(),
        email = emailTextField.getText(),
        type = typeChoiceBox.getValue(),
        id = "r" + recipDAO.countRecipients();
        Recipient recipient = new Recipient(id, recName, location, cnum, type, email);

        if (hasEmptyFields()) {

            /*Add recipient to the database*/
            recipDAO.addRecipient(recipient);
            System.out.println(recipient.getRecipientName() + " added");
        } else {

            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setContentText("Please fill up all the text fields");
            alert.show();
        }

        // Close the window
        Stage stage = (Stage) confirmButton.getScene().getWindow();
        stage.close();

    }

    public void cancel(MouseEvent event) {

        // Close the window
        Stage stage = (Stage) cancelButton.getScene().getWindow();
        stage.close();
    }

    public void initialize() {

        recipDAO = new RecipientDAOImpl(DataBaseConnectionController.getConnection());

        /*-----------CHOICE BOX-----------*/
        List<String> recipientTypes = new ArrayList<>();
        recipientTypes.add("Individual");
        recipientTypes.add("Family");
        recipientTypes.add("Organization");
        ObservableList<String> list = FXCollections.observableList(recipientTypes);
        typeChoiceBox.setItems(list);
        /*--------------------------------*/

        //get serviceHeader from EditService
    }

    private boolean hasEmptyFields() {
        return nameTextField.getText() == null ||
                nameTextField.getText().isEmpty()||
                locationField.getText() == null ||
                locationField.getText().isEmpty() ||
                cnumTextField.getText()==null||
                cnumTextField.getText().isEmpty()||
                emailTextField.getText().isEmpty()||
                emailTextField.getText() == null||
                typeChoiceBox.getValue().isEmpty()||
                typeChoiceBox.getValue() == null;
    }
}
