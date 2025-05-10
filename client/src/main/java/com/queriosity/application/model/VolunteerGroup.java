package com.queriosity.application.model;

public class VolunteerGroup  {
    private String group_id;
    private String groupName;
    private Volunteer groupLeader;
    private String groupService;
    private byte[] grpProfileImg;
    private byte[] grpHeader;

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

