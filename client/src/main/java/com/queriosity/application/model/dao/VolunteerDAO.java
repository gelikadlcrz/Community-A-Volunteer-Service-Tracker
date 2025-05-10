package com.queriosity.application.model.dao;

import com.queriosity.application.model.Volunteer;

import java.rmi.Remote;
import java.util.List;

public interface VolunteerDAO extends Remote  {
    Volunteer getVolunteer(String volunteerID);

    List<Volunteer> getVolunteersOfGroup(String volunteerGrpName);

    List<Volunteer> getAllVolunteers();

    List<Volunteer> searchVolunteers();

    List<Volunteer> getVolunteersOfService();
}