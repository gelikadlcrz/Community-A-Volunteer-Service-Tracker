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

        String query = """
                SELECT * FROM recipients
                WHERE contact num = ?
                """;



        return null;
    }

    @Override
    public Recipient addRecipient(Recipient recipient) {

        /*UPDATE recipients table*/

        /*UPDATE service_details table*/

        return null;
    }

    private int countRecipients() {

        return 0;
    }
}
