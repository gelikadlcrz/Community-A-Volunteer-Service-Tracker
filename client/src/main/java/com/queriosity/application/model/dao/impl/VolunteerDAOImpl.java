package com.queriosity.application.model.dao.impl;

import com.queriosity.application.model.dao.VolunteerDAO;
import com.queriosity.application.model.Volunteer;

import java.util.ArrayList;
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

    @Override
    public List<Volunteer> getVolunteersOfService() {
        List<Volunteer> volunteers = new ArrayList<>();


        return volunteers;
    }
}
