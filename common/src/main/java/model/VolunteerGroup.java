package model;

import dao.VolunteerGroupDAO;

import java.util.List;

public class VolunteerGroup  {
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

}

