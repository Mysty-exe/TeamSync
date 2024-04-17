package com.example.teamsync.models;

import java.util.UUID;

public class Announcement {
    private String id = UUID.randomUUID().toString();
    private final String senderId;
    private final String time;
    private String message;
    private String team;
    private String edited;

    public Announcement(String senderId, String time, String message, String team, String edited) {
        this.senderId = senderId;
        this.time = time;
        this.message = message;
        this.team = team;
        this.edited = edited;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSenderId() {
        return senderId;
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
