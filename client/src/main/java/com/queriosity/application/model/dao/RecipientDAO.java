package com.queriosity.application.model.dao;

import com.queriosity.application.model.Recipient;

import java.sql.SQLException;
import java.util.List;

public interface RecipientDAO {

    Recipient getRecipient(String contact);

    void addRecipient(Recipient recipient, String serviceID);


    List<String> getRecipientNames(String serviceId) throws SQLException;
}
