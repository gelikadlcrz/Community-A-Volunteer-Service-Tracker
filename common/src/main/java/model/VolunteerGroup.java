package model;

import dao.VolunteerGroupDAO;

import java.util.List;

public class VolunteerGroup implements VolunteerGroupDAO {
    private String group_id;
    private String groupName;
    private Volunteer groupLeader;
    private String groupService;

    public VolunteerGroup() {}

    public String getGroup_id() {
        return group_id;
    }

    public void setGroup_id(String group_id) {
        this.group_id = group_id;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public Volunteer getGroupLeader() {
        return groupLeader;
    }

    public void setGroupLeader(Volunteer groupLeader) {
        this.groupLeader = groupLeader;
    }

    public String getGroupService() {
        return groupService;
    }

    public void setGroupService(String groupService) {
        this.groupService = groupService;
    }

    @Override
    public VolunteerGroup getVolunteerGroup(String volunteerGrpID) {
        return null;
    }

    @Override
    public List<VolunteerGroup> getAllVolunteerGroups() {
        return List.of();
    }

    @Override
    public List<VolunteerGroup> searchVolunteerGroups() {
        return List.of();
    }
}

