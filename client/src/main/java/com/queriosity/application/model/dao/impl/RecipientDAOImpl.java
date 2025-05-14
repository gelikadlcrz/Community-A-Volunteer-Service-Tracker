package com.queriosity.application.model.dao.impl;
import com.queriosity.application.model.Recipient;
import com.queriosity.application.model.dao.RecipientDAO;
import javafx.scene.control.Alert;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RecipientDAOImpl implements RecipientDAO {

    private Connection con;

    public RecipientDAOImpl(Connection connection) {
        con = connection;
    }


    @Override
    public Recipient getRecipient(String contact) {

        Recipient recipient = null;
        String query = """
                SELECT * FROM recipients
                WHERE contact_num = ?
                """;

        try {
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, contact);
            ResultSet rs = ps.executeQuery();

            rs.next();
            recipient = new Recipient(rs.getString(1), rs.getString(3),
                    rs.getString(4), rs.getString(5), rs.getString(2),
                    rs.getString(6));

            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
            // recipient will return null
        }

        return recipient;
    }

    @Override
    public void addRecipient(Recipient recipient, String serviceID) {

        String updateRecipients, updateServiceDetails;
        String id = recipient.getRecipient_id();
        String type = recipient.getType();
        String name = recipient.getRecipientName();
        String loc = recipient.getLocation();
        String contact = recipient.getContactNum();
        String email = recipient.getEmail();

        /*UPDATE recipients table*/
        updateRecipients = "INSERT INTO recipients (recipient_id, recipient_type, recipient_name, location, contact_num, email_address) VALUES (?,?,?,?,?,?)";

        try {

            PreparedStatement ps = con.prepareStatement(updateRecipients);
            ps.setString(1, id);
            ps.setString(2, type);
            ps.setString(3, name);
            ps.setString(4, loc);
            ps.setString(5, contact);
            ps.setString(6, email);

            ps.execute();
        } catch (SQLException e) {

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("Could not add recipient to the database, contact number already in the database");
            alert.show();
            return;
        }

        /*UPDATE service_details table*/
        updateServiceDetails = "INSERT INTO service_details (service_id, recipient_id, recipient_type) VALUES (?, ?, ?)";

        try {

            PreparedStatement ps = con.prepareStatement(updateServiceDetails);
            ps.setString(1, serviceID);
            ps.setString(2, id);
            ps.setString(3, type);

            ps.execute();
        } catch (SQLException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("Could not update service_details");
            alert.show();
        }
    }

    public int countRecipients() {
        try {

            String query = "SELECT COUNT(*) FROM recipients";
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<String> getRecipientNames(String serviceId) throws SQLException {
        List<String> recipientNames = new ArrayList<>();
        String query = "SELECT r.recipient_name " +
                "FROM recipients r " +
                "JOIN service_details s ON r.recipient_id = s.recipient_id " +
                "WHERE s.service_id = ?";

        try (PreparedStatement stmt = con.prepareStatement(query)) {
            stmt.setString(1, serviceId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                recipientNames.add(rs.getString("recipient_name"));
            }
        }
        return recipientNames;
    }
}