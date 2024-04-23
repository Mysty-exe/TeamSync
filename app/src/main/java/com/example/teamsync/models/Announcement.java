package com.example.teamsync.models;

import java.util.UUID;

public class Announcement {
    private final String senderId, time;
    private String senderName, message, team, edited;

    public Announcement(String senderId, String senderName, String time, String message, String team, String edited) {
        this.senderId = senderId;
        this.senderName = senderName;
        this.time = time;
        this.message = message;
        this.team = team;
        this.edited = edited;
    }

    public String getSenderId() {
        return senderId;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String name) {
        this.senderName = name;
    }

    public String getTime() {
        return time;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getTeam() {
        return team;
    }

    public void setTeam(String team) {
        this.team = team;
    }

    public String isEdited() {
        return edited;
    }

    public void setEdited(String edited) {
        this.edited = edited;
    }
}
