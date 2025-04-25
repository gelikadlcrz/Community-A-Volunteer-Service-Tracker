package com.queriosity;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.text.Text;

import java.net.InetAddress;
import java.net.UnknownHostException;

public class ServerController {

    @FXML private ImageView onlineUsersIcon;
    @FXML private Text activeusersText;
    @FXML private Button startServer;
    @FXML private Button stopServer;
    @FXML private Text ipAddressText;

    @FXML public void initialize() {
        onlineUsersIcon.setVisible(false);
        activeusersText.setVisible(false);
        ipAddressText.setVisible(false);

        startServer.setOnAction(this::start);
        stopServer.setOnAction(this::stop);
        disableButton(stopServer);
    }

    @FXML void start(ActionEvent event) {
        disableButton(startServer);
        enableButton(stopServer);

        //TODO: start server logic

        int activeUsers = 0; //TODO: set logic of getting number of users
        activeusersText.setText(activeUsers + " Active users");
        onlineUsersIcon.setVisible(true);
        activeusersText.setVisible(true);

        try {
            ipAddressText.setText("IP Address: " + InetAddress.getLocalHost().getHostAddress());
            ipAddressText.setVisible(true);
        } catch (UnknownHostException uhe) {
            showErrorDialog("UnknownHostException", "Could not resolve host: " + uhe.getMessage());
        }
    }

    @FXML void stop(ActionEvent event) {
        disableButton(stopServer);
        enableButton(startServer);

        onlineUsersIcon.setVisible(false);
        activeusersText.setVisible(false);
        ipAddressText.setVisible(false);

        //TODO: stop server logic
    }

    void disableButton(Button button) {
        button.setDisable(true);  // Disable the button
    }

    void enableButton(Button button) {
        button.setDisable(false);  // Enable the button
    }

    /**
     * Displays an error dialog with the specified title and message.
     *
     * @param title the title of the error dialog
     * @param message the message to display in the dialog
     */
    protected static void showErrorDialog(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

