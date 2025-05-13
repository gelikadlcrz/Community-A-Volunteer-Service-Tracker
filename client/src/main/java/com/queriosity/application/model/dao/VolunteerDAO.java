package com.queriosity.application.model.dao;

import com.queriosity.application.model.Volunteer;

import java.rmi.Remote;
import java.sql.SQLException;
import java.util.List;

public interface VolunteerDAO extends Remote  {
    Volunteer getVolunteer(String contact);

    List<Volunteer> getVolunteersOfGroup(String volunteerGrpName);

    List<Volunteer> getAllVolunteers();

    List<Volunteer> searchVolunteers();

    void insertVolunteer(Volunteer vol, String password);

    boolean isAVolunteer(String contactNum);

    boolean passwordCorrect(String contact, String password);

    List<Volunteer> getVolunteersOfService();

    byte[] getProfileImage(String volunteerId) throws SQLException;

    boolean updateProfileImage(String volunteerId, byte[] imageBytes) throws SQLException;
}