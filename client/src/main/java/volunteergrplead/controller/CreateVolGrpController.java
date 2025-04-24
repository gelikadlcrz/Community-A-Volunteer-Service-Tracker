package volunteergrplead.controller;

import com.gluonhq.charm.glisten.control.DropdownButton;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import model.Service;
import model.Volunteer;

import java.sql.Connection;
import java.util.List;

public class CreateVolGrpController {
    @FXML private TextField inputGroupName;
    @FXML private DropdownButton servicesDropdown;
    @FXML private Button createGroupButton;
    @FXML private Button createServiceTypeButton;
    @FXML private ImageView groupCoverImg;
    @FXML private ImageView groupProfileImg;

    private Connection connection;
    private Volunteer currentUser;
    private List<Service> availableServices;

    public void initialize(){
    }
}
