package com.queriosity.application.model;

public class VolunteerGroup  {
    private String group_id;
    private String groupName;
    private Volunteer groupLeader;
    private String groupService;
    private byte[] grpProfileImg;
    private byte[] grpHeader;

    public VolunteerGroup() {}

    //for testing only
    public VolunteerGroup(String group_id) {
        this.group_id = group_id;
        this.groupName = "test group name";
        this.groupService = "test service";
        this.grpProfileImg = null;
        this.grpHeader = null;
    }

    public VolunteerGroup(String group_id, String groupName, Volunteer groupLeader, String groupService) {
        this.group_id = group_id;
        this.groupName = groupName;
        this.groupLeader = groupLeader;
        this.groupService = groupService;
        this.grpProfileImg = null;
        this.grpHeader = null;
    }

    public VolunteerGroup(String group_id, String groupName, Volunteer groupLeader, String groupService, byte[] grpProfileImg, byte[] grpHeader) {
        this.group_id = group_id;
        this.groupName = groupName;
        this.groupLeader = groupLeader;
        this.groupService = groupService;
        this.grpProfileImg = grpProfileImg;
        this.grpHeader = grpHeader;
    }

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

    public String getGroupLeader() {
        return groupLeader.getVolunteer_id();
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

    public byte[] getGrpProfileImg() {
        return grpProfileImg;
    }

    public void setGrpProfileImg(byte[] grpProfileImg) {
        this.grpProfileImg = grpProfileImg;
    }

    public byte[] getGrpHeader() {
        return grpHeader;
    }

    public void setGrpHeader(byte[] grpHeader) {
        this.grpHeader = grpHeader;
    }
}

