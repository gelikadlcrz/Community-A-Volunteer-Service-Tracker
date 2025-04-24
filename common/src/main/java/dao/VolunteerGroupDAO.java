package dao;

import model.VolunteerGroup;

import java.util.List;

public interface VolunteerGroupDAO {
    VolunteerGroup getVolunteerGroup(String volunteerGrpID);

    List<VolunteerGroup> getAllVolunteerGroups();

    List<VolunteerGroup> searchVolunteerGroups();
}

