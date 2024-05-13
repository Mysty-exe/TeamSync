package com.example.teamsync.models;

import android.os.Parcel;
import android.os.Parcelable;
import android.util.Log;

import androidx.annotation.NonNull;

import com.example.teamsync.Database;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.UUID;

/*
    Represents an event.

	Attributes
		id (String): id of the event
		date (String): date of the event
		name (String): name of the event
		type (String): type of event (meeting, practice, etc)
		time (String): time of the event
		place (String): place where the event will take place
		notes (String): optional notes of the event
		attendance (String): string of attendance
		accepted (String): string of players who have accepted the event
		declined (String): string of players who have declined the event
*/

public class Event implements Parcelable {
    private String id, date, name, type, time, place, notes, attendance, accepted, declined;

    public Event(String id, String date, String name, String type, String time, String place, String notes, String attendance) {
        this.id = id;
        this.date = date;
        this.name = name;
        this.type = type;
        this.time = time;
        this.place = place;
        this.notes = notes;
        this.attendance = attendance;
        this.accepted = "";
        this.declined = "";
    }

    protected Event(Parcel in) {
        id = in.readString();
        date = in.readString();
        name = in.readString();
        type = in.readString();
        time = in.readString();
        place = in.readString();
        notes = in.readString();
        attendance = in.readString();
        accepted = in.readString();
        declined = in.readString();
    }

    public static final Creator<Event> CREATOR = new Creator<Event>() {
        @Override
        public Event createFromParcel(Parcel in) {
            return new Event(in);
        }

        @Override
        public Event[] newArray(int size) {
            return new Event[size];
        }
    };

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getTime() {
        return time;
    }

    public String getPlace() {
        return place;
    }

    public void setPlace(String place) {
        this.place = place;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getAttendance() {
        return attendance;
    }

    public void setAttendance(String attendance) {
        this.attendance = attendance;
    }

    public String getAccepted() {
        return accepted;
    }

    public void setAccepted(String accepted) {
        this.accepted = accepted;
    }

    public String getDeclined() {
        return declined;
    }

    public void setDeclined(String declined) {
        this.declined = declined;
    }

    /*
        Takes list of events and sorts them by the current day

        Args:
            events (ArrayList<Event> Object)
            date (String)
        Returns:
            (ArrayList<Event>)
    */

    public static ArrayList<Event> getEventsForDay(ArrayList<Event> events, String date) {
        ArrayList<Event> resultEvents = new ArrayList<>();
        for (Event e: events) {
            if (e.getDate().equals(date)) {
                resultEvents.add(e);
            }
        }
        ArrayList<Event> sortedEvents = sortEvents(resultEvents);
        return sortedEvents;
    }

    /*
        Sorts events from earliest time to latest time

        Args:
            events (ArrayList<Event> Object)
        Returns:
            (ArrayList<Event>)
    */

    public static ArrayList<Event> sortEvents(ArrayList<Event> events) {
        int size = events.size();

        for (int i = 0; i < (size-1); i++) {
            boolean swapped = false;
            for (int j = 0; j < (size - i - 1); j++) {
                if (events.get(j).timeIsAfter(events.get(j + 1).getTime())) {
                    Collections.swap(events, j, j + 1);
                    swapped = true;
                }
            }
            if (!swapped)
                break;
        }
        return events;
    }

    /*
        Checks if a certain time is after another time

        Args:
            time (String)
        Returns:
            (Boolean)
    */

    public boolean timeIsAfter(String time) {
        String[] timeOneParts = time.split(" ");
        String[] timeTwoParts = time.split(" ");
        String timeOneTime = timeOneParts[0];
        String timeOneAMPM = timeOneParts[1];
        String timeTwoTime = timeTwoParts[0];
        String timeTwoAMPM = timeTwoParts[1];

        if (timeOneAMPM.equals(timeTwoAMPM)) {
            String[] timeOneTimeParts = timeOneTime.split(":");
            String[] timeTwoTimeParts = timeTwoTime.split(":");
            String timeOneHours = timeOneTimeParts[0];
            String timeOneMinutes = timeOneTimeParts[1];
            String timeTwoHours = timeTwoTimeParts[0];
            String timeTwoMinutes = timeTwoTimeParts[1];
            if (Integer.parseInt(timeOneHours) > Integer.parseInt(timeTwoHours)) {
                return true;
            } else if (Integer.parseInt(timeOneHours) < Integer.parseInt(timeTwoHours)) {
                return false;
            } else {
                if (Integer.parseInt(timeOneMinutes) > Integer.parseInt(timeTwoMinutes)) {
                    return true;
                } else if (Integer.parseInt(timeOneMinutes) < Integer.parseInt(timeTwoMinutes)) {
                    return false;
                } else {
                    return false;
                }
            }
        } else {
            return !timeOneAMPM.equals("AM");
        }
    }

    /*
        Checks the attendance to see if it's been updated

        Args:
            players (ArrayList<String> Object)
            event (Event Object)
        Returns:
            (void)
    */

    public static Event checkAttendance(ArrayList<String> players, Event event) {
        String[] accepted = event.getAccepted().split(", ");
        String[] declined = event.getDeclined().split(", ");

        for (String id: accepted) {
            if (!id.isEmpty()) {
                if (!players.contains(id)) {
                    String newAccepted;
                    if (accepted[0].equals(id)) {
                        if (accepted.length == 1) {
                            newAccepted = "";
                        } else {
                            newAccepted = String.join(", ", accepted).replaceFirst(id + ", ", "");
                        }
                    } else {
                        newAccepted = String.join(", ", accepted).replaceFirst(", " + id, "");
                    }
                    event.setAccepted(newAccepted);
                }
            }
        }

        for (String id: declined) {
            if (!id.isEmpty()) {
                if (!players.contains(id)) {
                    String newDeclined = String.join(", ", declined).replaceFirst(", " + id, "");
                    event.setDeclined(newDeclined);
                }
            }
        }

        String[] listOfPlayers = event.getAccepted().split(", ");
        int length = listOfPlayers.length;
        if (length == 1) {
            if (listOfPlayers[0].isEmpty()) {
                length = 0;
            }
        }
        event.setAttendance(length + " / " + players.size() + " People Confirmed");
        return event;
    }

    /*
        Removes event from arraylist and replaces it with another one from arguments passed in

        Args:
            events (ArrayList<Event> Object)
            event (Event Object)
        Returns:
            (ArrayList<Event>)
    */

    public static ArrayList<Event> editEvent(ArrayList<Event> events, Event event) {
        events.removeIf(e -> event.id.equals(e.id));
        events.add(event);
        return events;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeString(date);
        dest.writeString(name);
        dest.writeString(type);
        dest.writeString(time);
        dest.writeString(place);
        dest.writeString(notes);
        dest.writeString(attendance);
        dest.writeString(accepted);
        dest.writeString(declined);
    }
}
