import model.Volunteer;

import java.sql.Connection;

import java.util.List;

public class DataVolunteerManagement {
    private Connection connection;

    public DataVolunteerManagement() {}

    public void setConnection() {}

    public List<Volunteer>getVolunteers() {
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

