package com.queriosity.application.model;

import java.time.LocalDate;

public class Volunteer {
    private String volunteer_id;
    private String firstName;
    private String lastName;
    private String contactNum;
    private String homeAddress;
    private LocalDate birthDate;

    public Volunteer() {}

    public Volunteer(String volunteer_id, String firstName, String lastName, String contactNum, String homeAddress, LocalDate birthDate) {
        this.volunteer_id = volunteer_id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.contactNum = contactNum;
        this.homeAddress = homeAddress;
        this.birthDate = birthDate;
    }

    //for testing only will delete after imple of user login
    public Volunteer(String volunteer_id){
        this.volunteer_id = volunteer_id;
        this.firstName = "first name";
        this.lastName = "last name";
        //this.contactNum = 123;
        this.homeAddress = "address";
        this.birthDate = LocalDate.parse("2025-03-29");
    }

    public String getVolunteer_id() {
        return volunteer_id;
    }

    public void setVolunteer_id(String volunteer_id) {
        this.volunteer_id = volunteer_id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getContactNum() {
        return contactNum;
    }

    public void setContactNum(String contactNum) {
        this.contactNum = contactNum;
    }

    public String getHomeAddress() {
        return homeAddress;
    }

    public void setHomeAddress(String homeAddress) {
        this.homeAddress = homeAddress;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

}

