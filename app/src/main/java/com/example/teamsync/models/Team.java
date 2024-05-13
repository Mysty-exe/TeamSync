package com.example.teamsync.models;

import android.os.Parcel;
import android.os.Parcelable;
import android.util.Log;

import androidx.annotation.NonNull;

import com.example.teamsync.Database;
import com.example.teamsync.Helpers;
import com.example.teamsync.R;

import org.bson.types.ObjectId;

import java.util.ArrayList;

/*
    Represents a team.

	Attributes
		name (String): name of the team
		sport (String): main sport of the team
		mainCoach (String): user id of the main coach
		age (String): general age of the team
		gender (String): general gender of the team
*/

public class Team implements Parcelable {
    private String id = new ObjectId().toString();
    private String joinCode = Helpers.randomString(6);
    private String name, sport, mainCoach, age, gender;
    private boolean postAnnouncements = false;
    private ArrayList<Announcement> announcements = new ArrayList<>();
    private ArrayList<Event> events = new ArrayList<>();
    private ArrayList<Account> users = new ArrayList<>();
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

    protected Team(Parcel in) {
        id = in.readString();
        joinCode = in.readString();
        name = in.readString();
        sport = in.readString();
        mainCoach = in.readString();
        age = in.readString();
        gender = in.readString();
        postAnnouncements = in.readByte() != 0;
        announcements = in.createTypedArrayList(Announcement.CREATOR);
        events = in.createTypedArrayList(Event.CREATOR);
        users = in.createTypedArrayList(Account.CREATOR);
        coaches = in.createStringArrayList();
        players = in.createStringArrayList();
        parents = in.createStringArrayList();
    }

    public static final Creator<Team> CREATOR = new Creator<Team>() {
        @Override
        public Team createFromParcel(Parcel in) {
            return new Team(in);
        }

        @Override
        public Team[] newArray(int size) {
            return new Team[size];
        }
    };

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

    public String getCoach() {
        return mainCoach;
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

    public void setMainCoach(String mainCoach) {
        this.mainCoach = mainCoach;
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

    public void addAnnouncement(Announcement announcement, Boolean update) {
        this.announcements.add(0, announcement);
        Log.d("Database", announcement.print());
        if (update) {
            Database.updateTeam(this);
        }
    }

    public void setAnnouncements(ArrayList<Announcement> announcements, Boolean update) {
        this.announcements = announcements;
        if (update) {
            Database.updateTeam(this);
        }
    }

    public ArrayList<Event> getEvents() {
        return events;
    }

    public void setEvents(ArrayList<Event> events, Boolean update) {
        this.events = events;
        if (update) {
            Database.updateTeam(this);
        }
    }

    public ArrayList<Account> getUsers() {
        return users;
    }

    public void setUsers(ArrayList<Account> users) {
        this.users = users;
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

    public static ArrayList<Team> searchTeams(ArrayList<Team> teams, String search) {
        ArrayList<Team> resultTeams = new ArrayList<>();
        for (Team t: teams) {
            if (t.getName().toLowerCase().contains(search.toLowerCase())) {
                resultTeams.add(t);
            }
        }
        return resultTeams;
    }

    public static ArrayList<String> getTeamIds(ArrayList<Team> teams) {
        ArrayList<String> teamids = new ArrayList<>();
        for (Team t: teams) {
            teamids.add(t.getId());
        }

        return teamids;
    }

    public String print() {
        return this.getId() + "\n" +
                this.getCoach() + "\n" +
                this.getJoinCode() + "\n" +
                this.getName() + "\n" +
                this.getSport() + "\n" +
                this.getAge() + "\n" +
                this.getGender() + "\n" +
                this.getCoaches() + "\n" +
                this.getPlayers() + "\n" +
                this.getParents() + "\n" +
                this.getAnnouncements() + "\n" +
                this.getEvents() + "\n" +
                this.getUsers();
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeString(joinCode);
        dest.writeString(name);
        dest.writeString(sport);
        dest.writeString(mainCoach);
        dest.writeString(age);
        dest.writeString(gender);
        dest.writeByte((byte) (postAnnouncements ? 1 : 0));
        dest.writeTypedList(announcements);
        dest.writeTypedList(events);
        dest.writeTypedList(users);
        dest.writeStringList(coaches);
        dest.writeStringList(players);
        dest.writeStringList(parents);
    }
}
