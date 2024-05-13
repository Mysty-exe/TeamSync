package com.example.teamsync.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.teamsync.Database;
import com.example.teamsync.Helpers;
import com.example.teamsync.R;
import com.example.teamsync.models.Event;
import com.example.teamsync.models.Team;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Objects;

public class EditEventActivity extends AppCompatActivity {
    Team team;
    private TextInputLayout eventNameInput, addressInput;
    private AutoCompleteTextView eventsChoice;
    private TextInputEditText eventNameInputTxt, addressInputTxt, notesInputTxt;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editevent);

//        Gets event object from the event fragment
        Intent intent = getIntent();
        Helpers.getLocalData(this);
        team = Helpers.getTeamLocalData();
        team.setEvents(Helpers.getEventsLocalData(), false);
        Event event = intent.getParcelableExtra("Event");

//        Resizes the window
        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);
        int width = dm.widthPixels;
        int height = dm.heightPixels;
        getWindow().setLayout((int)(width * 0.9), (int)(height * 0.7));

//        Set view objects in the layout with the id
        MaterialButton editEventBtn = findViewById(R.id.editEventBtn);
        ImageView exitBtn = findViewById(R.id.exitBtn);
        eventNameInput = findViewById(R.id.eventNameInput);
        eventNameInputTxt = findViewById(R.id.eventNameInputTxt);
        addressInput = findViewById(R.id.addressInput);
        addressInputTxt = findViewById(R.id.addressInputTxt);
        notesInputTxt = findViewById(R.id.notesInputTxt);
        eventsChoice = findViewById(R.id.eventChoice);

//        Sets the event values
        assert event != null;
        eventNameInputTxt.setText(event.getName());
        eventsChoice.setText(event.getType());
        addressInputTxt.setText(event.getPlace());
        notesInputTxt.setText(event.getNotes());

//        Adds the event types in the dropdown and sets the adapter
        ArrayList<String> eventTypes = new ArrayList<>();
        eventTypes.add("Meeting");
        eventTypes.add("Practice");
        eventTypes.add("Game");
        eventTypes.add("Other");
        ArrayAdapter<String> eventTypesAdapter = new ArrayAdapter<>(
                this, R.layout.item_adapter, eventTypes
        );
        eventsChoice.setAdapter(eventTypesAdapter);

        // Listener to check if exit button has been clicked and closes the window
        exitBtn.setOnClickListener(v -> finish());

        // Listener to check if the edit event button has been clicked
        editEventBtn.setOnClickListener(v -> editEventListener(event));
    }

    private void editEventListener(Event event) {

        /*
        Edits the event that has been passed into
        Args:
            event (Event)
        Returns:
            (void)
        */

        boolean error = false;
//            Ensures event name is not empty
        if (eventNameInputTxt.getText().toString().trim().isEmpty()) {
            eventNameInput.setError("You must enter an Event Name");
            error = true;
        } else {
            eventNameInput.setError(null);
        }

//            Ensures address is not empty
        if (addressInputTxt.getText().toString().trim().isEmpty()) {
            addressInput.setError("You must enter an Address");
            error = true;
        } else {
            addressInput.setError(null);
        }

//           Checks for an error
        if (!error) {
//           Edits event object and sets it
            event.setName(eventNameInputTxt.getText().toString().trim());
            event.setType(eventsChoice.getText().toString());
            event.setPlace(addressInputTxt.getText().toString().trim());
            event.setNotes(Objects.requireNonNull(notesInputTxt.getText()).toString().trim());
            ArrayList<Event> events = Event.editEvent(team.getEvents(), event);
            team.setEvents(events, true);
            Helpers.updateLocalEventsData(team.getEvents());
            Toast.makeText(EditEventActivity.this, "Event Edited", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}
