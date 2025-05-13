package com.queriosity.application.model;

public class Recipient {
    private String recipient_id;
    private String recipientName;
    private String location;
    private String contactNum;
    private String type;
    private String email;

    public Recipient() {}

    public Recipient(String recipient_id, String recipientName, String location, String contactNum, String type, String email) {
        this.recipient_id = recipient_id;
        this.recipientName = recipientName;
        this.location = location;
        this.contactNum = contactNum;
        this.type = type;
        this.email = email;
    }

    public String getRecipient_id() {
        return recipient_id;
    }

    public void setRecipient_id(String recipient_id) {
        this.recipient_id = recipient_id;
    }

    public String getRecipientName() {
        return recipientName;
    }

    public void setRecipientName(String recipientName) {
        this.recipientName = recipientName;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getContactNum() {
        return contactNum;
    }

    public void setContactNum(String contactNum) {
        this.contactNum = contactNum;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}

