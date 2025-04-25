package com.queriosity.impl;

import com.queriosity.dao.VolunteerDAO;
import com.queriosity.model.Volunteer;

import java.util.List;

public class VolunteerDAOImpl implements VolunteerDAO {
    @Override
    public Volunteer getVolunteer(String volunteerID) {
        return null;
    }

    @Override
    public List<Volunteer> getVolunteersOfGroup(String volunteerGrpName) {
        return List.of();
    }

    @Override
    public List<Volunteer> getAllVolunteers() {
        return List.of();
    }

    @Override
    public List<Volunteer> searchVolunteers() {
        return List.of();
    }
}
