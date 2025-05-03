package com.queriosity.db;

import com.queriosity.application.model.Volunteer;
import java.sql.*;
import java.util.List;

public class DB {
    private static Connection connection;

    public DB() {}

    public static void main(String[] args) throws SQLException {}

    // methods from previous DataVolunteerManagement class
    public List<Volunteer> getVolunteers() {
        return null;
    }

    public List<Volunteer> getVolunteersByGroup(String groupName) {
        return null;
    }

    public void addVolunteer(Volunteer vol) {}

    public void updateVolunteer(Volunteer vol, String volunteer_id) {}

    public List<Volunteer> searchVolunteer(String volunteerName) {
        return null;
    }
}
