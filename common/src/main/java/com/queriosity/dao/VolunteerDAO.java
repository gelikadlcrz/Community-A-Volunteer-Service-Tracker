package com.queriosity.dao;

import com.queriosity.model.Volunteer;

import java.util.List;

public interface VolunteerDAO {
    Volunteer getVolunteer(String volunteerID);

    List<Volunteer> getVolunteersOfGroup(String volunteerGrpName);

    List<Volunteer> getAllVolunteers();

    List<Volunteer> searchVolunteers();
}