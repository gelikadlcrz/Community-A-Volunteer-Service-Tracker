package com.queriosity.application.controller;

import com.queriosity.application.model.Volunteer;
import com.queriosity.application.model.VolunteerGroup;
import com.queriosity.application.model.dao.impl.VolunteerDAOImpl;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Circle;

import java.io.ByteArrayInputStream;
import java.sql.Connection;
import java.sql.SQLException;

public class VolGrpMemberTileController {
    @FXML Label memberName;
    @FXML Label memberRole;
    @FXML ImageView memberImg;

    private Connection connection;
    private VolunteerDAOImpl volunteerDAO;

    private Volunteer currentUser;
    private VolunteerGroup currentVolunteerGroup;
    private Volunteer member;
    public void initialize(){
        connection = DataBaseConnectionController.getConnection();
        volunteerDAO = new VolunteerDAOImpl(connection);
        memberImg.setFitWidth(50);
        memberImg.setFitHeight(50);
    }

    public void setCurrentUser(Volunteer currUser){
        this.currentUser = currUser;
    }
    public void setCurrentVolunteerGroup(VolunteerGroup currVolunteerGroup) {
        this.currentVolunteerGroup = currVolunteerGroup;
    }
    public void setMember(Volunteer member){
        this.member = member;
    }
    public void loadMemberDetails() {
        if (member != null && currentVolunteerGroup != null) {
            memberName.setText(member.getFirstName() + " " + member.getLastName());

            try {
                String leaderId = volunteerDAO.getGroupLeaderId(currentVolunteerGroup.getGroup_id());
                if (member.getVolunteer_id().equals(leaderId)) {
                    memberRole.setText("Group Leader");
                } else {
                    memberRole.setText("Member");
                }
            } catch (SQLException e) { 
                memberRole.setText("Member");
                e.printStackTrace();
            }

            byte[] profileImg = member.getVolProfileimg();
            setMemberImage(convertByteArrayToImage(profileImg));
        }
    }

    private Image convertByteArrayToImage(byte[] imageData) {
        try {
            return new Image(new ByteArrayInputStream(imageData));
        } catch (Exception e) {
            System.err.println("Error loading image: " + e.getMessage());
            // Return default image if there's an error
            return new Image(getClass().getResourceAsStream("/com/queriosity/images/member_icon.png"));
        }
    }

    public void setMemberImage(Image image) {
        memberImg.setImage(image);
        Circle clip = new Circle(memberImg.getFitWidth() / 2,
                memberImg.getFitHeight() / 2,
                Math.min(memberImg.getFitWidth(), memberImg.getFitHeight()) / 2);
        memberImg.setClip(clip);
        memberImg.setPreserveRatio(true);
    }
}
