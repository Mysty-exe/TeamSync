package com.example.teamsync.activities;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.example.teamsync.R;
import com.example.teamsync.models.Event;
import com.google.android.material.button.MaterialButton;

public class ViewEventActivity extends Activity {
    Event event;
    RelativeLayout notes;
    ImageView exitBtn;
    TextView eventTxt, typeTxt, timeTxt, attendanceTxt, addressTxt, notesTxt;
    MaterialButton participateBtn, declineBtn;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_viewevent);

        // Gets event from Event Activity
        Intent intent = getIntent();
        event = intent.getParcelableExtra("Event");

        // Resize the window
        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);
        int width = dm.widthPixels;
        int height = dm.heightPixels;
        getWindow().setLayout((int)(width * 0.9), (int)(height * 0.6));

        // Sets view objects based on their ids
        exitBtn = findViewById(R.id.exitBtn);
        eventTxt = findViewById(R.id.eventNameTxt);
        typeTxt = findViewById(R.id.eventTypeTxt);
        timeTxt = findViewById(R.id.timeTxt);
        attendanceTxt = findViewById(R.id.attendanceTxt);
        addressTxt = findViewById(R.id.placeTxt);
        notes = findViewById(R.id.notes);
        notesTxt = findViewById(R.id.notesTxt);
        participateBtn = findViewById(R.id.participateBtn);
        declineBtn = findViewById(R.id.declineBtn);

        // Sets texts for the text views
        eventTxt.setText(event.getName());
        typeTxt.setText(event.getType());
        timeTxt.setText(event.getTime());
        addressTxt.setText(event.getPlace());
        notesTxt.setText(event.getNotes());

        if (event.getNotes().isEmpty()) {
            notesTxt.setVisibility(View.GONE);
        } else {
            notesTxt.setVisibility(View.VISIBLE);
        }

        exitBtn.setOnClickListener(v -> finish());
        participateBtn.setOnClickListener(v -> {

        });
        declineBtn.setOnClickListener(v -> {

        });
    }

    private void participateListener() {
        String attendance = event.getAttendance();
        String[] fullAttendance = attendance.split("/");
    }

    private void declineListener() {

    }
}
