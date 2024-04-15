package com.example.teamsync.models;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import com.example.teamsync.Database;
import com.example.teamsync.Helpers;
import com.example.teamsync.R;

import org.bson.types.ObjectId;

import java.sql.Array;
import java.util.ArrayList;
import java.util.UUID;

public class Team {
    private String id = new ObjectId().toString();
    private String joinCode = Helpers.randomString(6);
    private String name, sport, mainCoach, age, gender;
    private boolean postAnnouncements = false;
    private ArrayList<Announcement> announcements = new ArrayList<>();
    private ArrayList<Event> events = new ArrayList<>();
    private ArrayList<String> coaches = new ArrayList<>();
    private ArrayList<String> players = new ArrayList<>();
    private ArrayList<String> parents = new ArrayList<>();

    public Team(String name, String sport, String mainCoach, String age, String gender) {
        this.name = name;
        this.sport = sport;
        this.mainCoach = mainCoach;
        this.age = age;
        this.gender = gender;
        this.coaches.add(mainCoach);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getJoinCode() {
        return joinCode;
    }

    public void setJoinCode(String joinCode) {
        this.joinCode = joinCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSport() {
        return sport;
    }

    public void setSport(String sport) {
        this.sport = sport;
    }

    public String getCoach() {
        return mainCoach;
    }

    public void setCoach(String coach) {
        this.mainCoach = mainCoach;
    }

    public ArrayList<String> getParents() {
        return parents;
    }

    public void setParents(ArrayList<String> parents) {
        this.parents = parents;
    }

    public String getAge() {
        return age;
    }

    public void setAge(String age) {
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public int getImage() {
        switch (this.sport) {
            case "Running":
                return R.mipmap.running;
            case "Ringette":
                return R.mipmap.ringette;
            case "Football":
                return R.mipmap.football;
            case "Hockey":
                return R.mipmap.hockey;
            default:
                return 0;
        }
    };

    public boolean isPostAnnouncements() {
        return postAnnouncements;
    }

    public void setPostAnnouncements(boolean postAnnouncements) {
        this.postAnnouncements = postAnnouncements;
    }

    public ArrayList<Announcement> getAnnouncements() {
        return announcements;
    }

    public void setAnnouncements(ArrayList<Announcement> announcements, Boolean update) {
        this.announcements = announcements;
        if (update) {
            Database.updateAnnouncementsOnDatabase(this);
        }
    }

    public ArrayList<Event> getEvents() {
        return events;
    }

    public void setEvents(ArrayList<Event> events, Boolean update) {
        this.events = events;
        if (update) {
            Database.updateEventsOnDatabase(this);
        }
    }

    public ArrayList<String> getCoaches() {
        return coaches;
    }

    public void setCoaches(ArrayList<String> coaches) {
        this.coaches = coaches;
    }

    public ArrayList<String> getPlayers() {
        return players;
    }

    public void setPlayers(ArrayList<String> players) {
        this.players = players;
    }
}
