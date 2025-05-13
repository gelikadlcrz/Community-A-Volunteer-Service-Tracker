package com.queriosity.application.model.dao.impl;
import com.queriosity.application.model.Recipient;
import com.queriosity.application.model.dao.RecipientDAO;

import java.sql.*;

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
                    rs.getString(4),rs.getString(5),rs.getString(2),
                    rs.getString(6));

            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
            // recipient will return null
        }

        return recipient;
    }

    @Override
    public Recipient addRecipient(Recipient recipient) {

        String updateRecipients, updateServiceDetails;
        /*UPDATE recipients table*/


        /*UPDATE service_details table*/

        return null;
    }

    public int countRecipients() {

        return 0;
    }
}
