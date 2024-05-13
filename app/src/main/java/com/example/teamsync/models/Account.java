package com.example.teamsync.models;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import com.example.teamsync.models.Team;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import io.realm.RealmObject;
import io.realm.annotations.PrimaryKey;

/*
    Represents an account.

	Attributes
		id (String): document id of the account
		userId (String): general user id of the account
		fcmToken (String): fcmToken of the account (used to send notifications)
		fullName (String): full name of the account
		email (String): email of the account
		activeTeam (String): team id of the team the user is currently browsing
		type (String): account type (coach, player, parent)
		teamIds (List<String>): list of team ids the user is currently in
		messages (List<String>): messages that the user has received
		children (List<String>): children the user has (only applicable for parent account type)
*/


public class Account implements Parcelable {
    @PrimaryKey
    private String id;
    private String userId;
    private String fcmToken;
    private String fullName;
    private String email;
    private String activeTeam;
    private String type;
    private List<String> teamIds = new ArrayList<>();
    private List<String> messages = new ArrayList<>();
    private List<String> children = new ArrayList<>();

    public Account(String name, String email) {
        this.fullName = name;
        this.email = email;
        this.type = "";
    }

    protected Account(Parcel in) {
        id = in.readString();
        userId = in.readString();
        fcmToken = in.readString();
        fullName = in.readString();
        email = in.readString();
        activeTeam = in.readString();
        type = in.readString();
        teamIds = in.createStringArrayList();
        messages = in.createStringArrayList();
        children = in.createStringArrayList();
    }

    public static final Creator<Account> CREATOR = new Creator<Account>() {
        @Override
        public Account createFromParcel(Parcel in) {
            return new Account(in);
        }

        @Override
        public Account[] newArray(int size) {
            return new Account[size];
        }
    };

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getFcmToken() {
        return fcmToken;
    }

    public void setFcmToken(String fcmToken) {
        this.fcmToken = fcmToken;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getActiveTeam() {
        return activeTeam;
    }

    public void setActiveTeam(String activeTeam) {
        this.activeTeam = activeTeam;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        if (type.equals("Parent") || type.equals("Coach") || type.equals("Player")) {
            this.type = type;
        }
    }

    public List<String> getTeamIds() {
        return teamIds;
    }

    public void setTeamIds(List<String> teamIds) {
        this.teamIds = teamIds;
    }

    public void removeTeamId(String id) {
        this.teamIds.remove(id);
    }

    public List<String> getMessages() {
        return messages;
    }

    public void setMessages(List<String> messagess) {
        this.messages = messagess;
    }

    public List<String> getChildren() {
        return children;
    }

    public void setChildren(List<String> children) {
        this.children = children;
    }

    public String print() {
        return this.getId() + "\n" +
                this.getUserId() + "\n" +
                this.getFcmToken() + "\n" +
                this.getFullName() + "\n" +
                this.getEmail() + "\n" +
                this.getActiveTeam() + "\n" +
                this.getTeamIds() + "\n" +
                this.getMessages() + "\n" +
                this.getChildren();
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeString(userId);
        dest.writeString(fcmToken);
        dest.writeString(fullName);
        dest.writeString(email);
        dest.writeString(activeTeam);
        dest.writeString(type);
        dest.writeList(teamIds);
        dest.writeList(messages);
        dest.writeList(children);
    }
}
