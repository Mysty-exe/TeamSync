package com.example.teamsync.activities;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.example.teamsync.Database;
import com.example.teamsync.R;
import com.example.teamsync.models.Event;
import com.example.teamsync.models.Team;
import com.google.android.material.button.MaterialButton;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;

public class ViewEventActivity extends Activity {
    Team team;
    Event event;
    RelativeLayout notes, attendanceBtns;
    ImageView exitBtn;
    TextView eventTxt, typeTxt, timeTxt, attendanceTxt, addressTxt, notesTxt;
    MaterialButton participateBtn, declineBtn;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_viewevent);

        // Gets event from Event Activity
        Intent intent = getIntent();
        team = Database.getTeam(Database.getCurrentAcc().getActiveTeam());
        event = intent.getParcelableExtra("Event");

        // Resize the window
        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);
        int width = dm.widthPixels;
        int height = dm.heightPixels;
        getWindow().setLayout((int)(width * 0.9), (int)(height * 0.6));

        Event.checkAttendance(team.getPlayers(), event);

        // Sets view objects based on their ids
        exitBtn = findViewById(R.id.exitBtn);
        eventTxt = findViewById(R.id.eventNameTxt);
        typeTxt = findViewById(R.id.eventTypeTxt);
        timeTxt = findViewById(R.id.timeTxt);
        attendanceTxt = findViewById(R.id.attendanceTxt);
        addressTxt = findViewById(R.id.placeTxt);
        notes = findViewById(R.id.notes);
        notesTxt = findViewById(R.id.notesTxt);
        attendanceBtns = findViewById(R.id.attendanceBtns);
        participateBtn = findViewById(R.id.participateBtn);
        declineBtn = findViewById(R.id.declineBtn);

        // Sets texts for the text views
        eventTxt.setText(event.getName());
        typeTxt.setText(event.getType());
        timeTxt.setText(event.getTime());
        addressTxt.setText(event.getPlace());
        notesTxt.setText(event.getNotes());
        attendanceTxt.setText(event.getAttendance());

        if (event.getNotes().isEmpty()) {
            notesTxt.setVisibility(View.GONE);
        } else {
            notesTxt.setVisibility(View.VISIBLE);
        }

        String[] accepted = event.getAccepted().split(", ");
        String[] declined = event.getDeclined().split(", ");
        Log.d("Database", "Id: " + Database.getCurrentAcc().getUserId());
        Log.d("Database", "Accepted: " + Arrays.asList(accepted));
        Log.d("Database", "Declined: " + Arrays.asList(declined));
        if (Database.getCurrentAcc().getType().equals("Player") && !Arrays.asList(accepted).contains(Database.getCurrentAcc().getUserId()) && !Arrays.asList(declined).contains(Database.getCurrentAcc().getUserId())) {
            attendanceBtns.setVisibility(View.VISIBLE);
        } else {
            attendanceBtns.setVisibility(View.GONE);
        }

        exitBtn.setOnClickListener(v -> finish());
        participateBtn.setOnClickListener(v -> participateListener());
        declineBtn.setOnClickListener(v -> declineListener());
    }

    /*
        Updates event object with a participating player and sends it to the database

        Returns:
            (void)
    */

    private void participateListener() {
        String participatingPlayers = event.getAccepted();
        if (participatingPlayers.isEmpty()) {
            participatingPlayers = new StringBuilder(participatingPlayers).insert(participatingPlayers.length(), Database.getCurrentAcc().getUserId()).toString();
        } else {
            participatingPlayers = new StringBuilder(participatingPlayers).insert(participatingPlayers.length(), ", " + Database.getCurrentAcc().getUserId()).toString();
        }
        event.setAccepted(participatingPlayers);
        String[] listOfPlayers = participatingPlayers.split(", ");
        event.setAttendance(listOfPlayers.length + " / " + team.getPlayers().size() + " People Confirmed");
        attendanceTxt.setText(event.getAttendance());
        ArrayList<Event> events = Event.editEvent(team.getEvents(), event);
        team.setEvents(events, true);
        attendanceBtns.setVisibility(View.GONE);
    }

    /*
        Updates event object with a declining player and sends it to the database

        Returns:
            (void)
    */

    private void declineListener() {
        String decliningPlayers = event.getDeclined();
        if (decliningPlayers.isEmpty()) {
            decliningPlayers = new StringBuilder(decliningPlayers).insert(decliningPlayers.length(), Database.getCurrentAcc().getUserId()).toString();
        } else {
            decliningPlayers = new StringBuilder(decliningPlayers).insert(decliningPlayers.length(), ", " + Database.getCurrentAcc().getUserId()).toString();
        }
        event.setDeclined(decliningPlayers);
        ArrayList<Event> events = Event.editEvent(team.getEvents(), event);
        team.setEvents(events, true);
        attendanceBtns.setVisibility(View.GONE);
    }
}
