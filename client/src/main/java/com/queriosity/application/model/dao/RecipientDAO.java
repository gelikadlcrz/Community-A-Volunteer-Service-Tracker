package com.queriosity.application.model.dao;

import com.queriosity.application.model.Recipient;

public interface RecipientDAO {

    Recipient getRecipient(String contact);

    Recipient addRecipient(Recipient recipient);


}
