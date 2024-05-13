package com.example.teamsync.models;

import android.os.Build;
import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import java.util.UUID;

/*
    Represents an announcement.

	Attributes
		senderId (String): id of the sender
		senderName (String): name of the sender
		time (String): time that the announcement was sent
		message (String): message of the announcement
		team (String): team id of the team the announcement was sent it
		edited (String): whether the announcement was edited or not
		specialAnnouncement (String): whether the announcement is special or not
*/

public class Announcement implements Parcelable {
    private final String senderId, time;
    private String senderName, message, team, edited, specialAnnouncement;

    public Announcement(String senderId, String senderName, String time, String message, String team, String edited, String specialAnnouncement) {
        this.senderId = senderId;
        this.senderName = senderName;
        this.time = time;
        this.message = message;
        this.team = team;
        this.edited = edited;
        this.specialAnnouncement = specialAnnouncement;
    }

    protected Announcement(Parcel in) {
        senderId = in.readString();
        time = in.readString();
        senderName = in.readString();
        message = in.readString();
        team = in.readString();
        edited = in.readString();
        specialAnnouncement = in.readString();
    }

    public static final Creator<Announcement> CREATOR = new Creator<Announcement>() {
        @Override
        public Announcement createFromParcel(Parcel in) {
            return new Announcement(in);
        }

        @Override
        public Announcement[] newArray(int size) {
            return new Announcement[size];
        }
    };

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

    public String isSpecialAnnouncement() {
        return specialAnnouncement;
    }

    public void setSpecialAnnouncement(String specialAnnouncement) {
        this.specialAnnouncement = specialAnnouncement;
    }

    public String print() {
        return this.senderId + "\n" +
                this.senderName + "\n" +
                this.time + "\n" +
                this.message + "\n" +
                this.team + "\n" +
                this.edited + "\n" +
                this.specialAnnouncement + "\n";
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(senderId);
        dest.writeString(time);
        dest.writeString(senderName);
        dest.writeString(message);
        dest.writeString(team);
        dest.writeString(edited);
        dest.writeString(specialAnnouncement);
    }
}
