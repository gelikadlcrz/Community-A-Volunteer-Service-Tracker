package com.queriosity.application.controller.VolunteerGroupEdit;

import com.queriosity.application.controller.DataBaseConnectionController;
import com.queriosity.application.model.Recipient;
import com.queriosity.application.model.dao.ServicesDAO;
import com.queriosity.application.model.dao.impl.RecipientDAOImpl;
import com.queriosity.application.model.dao.impl.ServicesDAOImpl;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AddRecipientController {

    @FXML public Text serviceTitleLabel;
    @FXML public TextField nameTextField;
    @FXML public TextField locationField;
    @FXML public TextField cnumTextField;
    @FXML public TextField emailTextField;
    @FXML public ChoiceBox<String> typeChoiceBox;
    @FXML public Button cancelButton;
    @FXML public Button confirmButton;
    @FXML public AnchorPane rootPane;

    private RecipientDAOImpl recipDAO;
    private ServicesDAO servicesDAO;
    private EditServiceController editServiceController;

    private String serviceID;

    public void setEditServiceController(EditServiceController editServiceController) {
        this.editServiceController = editServiceController;
    }

    public AddRecipientController() {}

    public AddRecipientController(String serviceID) {
        System.out.println(serviceID);
        this.serviceID = serviceID;
    }

    public void confirm() {

        String recName = nameTextField.getText(),
        location = locationField.getText(),
        cnum = cnumTextField.getText(),
        email = emailTextField.getText(),
        type = typeChoiceBox.getValue(),
        id = "r" + (recipDAO.countRecipients()+1);
        Recipient recipient = new Recipient(id, recName, location, cnum, type, email);

        if (!hasEmptyFields()) {

            /*Add recipient to the database*/
            recipDAO.addRecipient(recipient, serviceID);
            System.out.println(recipient.getRecipientName() + " added");
        } else {

            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setContentText("Please fill up all the text fields");
            alert.show();
            return;
        }
        editServiceController.populateRecipientsTilePane();

        // Close the window
        Stage stage = (Stage) confirmButton.getScene().getWindow();
        stage.close();

    }

    public void cancel() {

        /* copied from AddNewService */
        Platform.runLater(() -> {
            // Show confirmation popup
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Save New Recipient");
            alert.setHeaderText("Do you want to discard?");

            // Add custom buttons
            ButtonType saveButton = new ButtonType("Confirm");
            ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
            alert.getButtonTypes().setAll(saveButton, cancelButton);

            // Handle user response
            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == saveButton) {
                Stage stage = (Stage) rootPane.getScene().getWindow();
                stage.close();
            }
        });
    }

    public void initialize() throws SQLException {

        recipDAO = new RecipientDAOImpl(DataBaseConnectionController.getConnection());
        servicesDAO = new ServicesDAOImpl(DataBaseConnectionController.getConnection());

        /*-----------CHOICE BOX-----------*/
        List<String> recipientTypes = new ArrayList<>();
        recipientTypes.add("Individual");
        recipientTypes.add("Family");
        recipientTypes.add("Organization");
        ObservableList<String> list = FXCollections.observableList(recipientTypes);
        typeChoiceBox.setItems(list);
        /*--------------------------------*/

        /*get serviceHeader from EditService*/
        serviceTitleLabel.setText(serviceTitleLabel.getText() + " " + servicesDAO.getServiceName(serviceID));


        /*On Action Buttons*/
        confirmButton.setOnAction(event -> confirm());
        cancelButton.setOnAction(event -> cancel());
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
