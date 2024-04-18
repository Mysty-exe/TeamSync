package com.example.teamsync.activities;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.util.DisplayMetrics;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.teamsync.Database;
import com.example.teamsync.R;
import com.example.teamsync.models.Event;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Objects;

public class AddEventActivity extends AppCompatActivity {
    private MaterialButton setTimeBtn;
    private TextInputLayout eventNameInput, eventsDropdown, addressInput;
    private AutoCompleteTextView eventsChoice;
    private TextInputEditText eventNameInputTxt, addressInputTxt, notesInputTxt;
    private TextView timeHeaderTxt, timeTxt;

    @SuppressLint({"DefaultLocale", "SetTextI18n", "Deprecated"})
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_addevent);

//        Get Date from Event Fragment
        Intent intent = getIntent();
        String date = intent.getStringExtra("Date");

//        Change the size of the window
        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);
        int width = dm.widthPixels;
        int height = dm.heightPixels;
        getWindow().setLayout((int) (width * 0.9), (int) (height * 0.7));

//        Set view objects in the layout with the id
        ImageView exitBtn = findViewById(R.id.exitBtn);
        MaterialButton addEventBtn = findViewById(R.id.addEventBtn);
        eventNameInput = findViewById(R.id.eventNameInput);
        eventNameInputTxt = findViewById(R.id.eventNameInputTxt);
        addressInput = findViewById(R.id.addressInput);
        addressInputTxt = findViewById(R.id.addressInputTxt);
        timeHeaderTxt = findViewById(R.id.timeHeadingTxt);
        timeTxt = findViewById(R.id.timeTxt);
        notesInputTxt = findViewById(R.id.notesInputTxt);
        eventsDropdown = findViewById(R.id.eventsDropdown);
        eventsChoice = findViewById(R.id.eventChoice);
        setTimeBtn = findViewById(R.id.setTimeBtn);

//        Exit window by pressing exit button
        exitBtn.setOnClickListener(v -> finish());

//        Puts event types in dropdown and sets the adapter
        ArrayList<String> eventTypes = new ArrayList<>();
        eventTypes.add("Meeting");
        eventTypes.add("Practice");
        eventTypes.add("Game");
        eventTypes.add("Other");
        ArrayAdapter<String> eventTypesAdapter = new ArrayAdapter<>(
                this, R.layout.item_adapter, eventTypes
        );
        eventsChoice.setAdapter(eventTypesAdapter);

//        Listener that's listening to when you press the set time button
        setTimeBtn.setOnClickListener(v -> {
            Date currentTime = Calendar.getInstance().getTime(); // Gets current time
            MaterialTimePicker materialTimePicker = new MaterialTimePicker.Builder() // Opens up Time Picker
                    .setTimeFormat(TimeFormat.CLOCK_12H)
                    .setHour(currentTime.getHours())
                    .setMinute(currentTime.getMinutes())
                    .setInputMode(MaterialTimePicker.INPUT_MODE_CLOCK)
                    .setTitleText("Set Event Time")
                    .setTheme(R.style.TimePicker)
                    .build();

//            Listener to see if you pressed okay in the time picker
            materialTimePicker.addOnPositiveButtonClickListener(v1 -> {
                Calendar calendar = Calendar.getInstance();
                String currentDate = DateFormat.format("MMMM dd, yyyy", calendar).toString(); // Formats current date
                Date currentTime1 = Calendar.getInstance().getTime();
                Date chosenTime = new Date();
                int hourOfDay = materialTimePicker.getHour();
                int minute = materialTimePicker.getMinute();
                chosenTime.setHours(hourOfDay);
                chosenTime.setMinutes(minute);
                if (currentDate.equals(date) && chosenTime.before(currentTime1)) { // Checks if you chose a date in the past
                    Toast.makeText(AddEventActivity.this, "Can't Create an Event in the Past", Toast.LENGTH_SHORT).show();
                    return;
                }

                timeTxt.setVisibility(View.VISIBLE);
                setTimeBtn.setText("Change Time");
                boolean isPM = (hourOfDay >= 12);
//                Sets text to the date you changed
                timeTxt.setText(String.format("%02d:%02d %s", (hourOfDay == 12 || hourOfDay == 0) ? 12 : hourOfDay % 12, minute, isPM ? "PM" : "AM"));
            });

            materialTimePicker.show(getSupportFragmentManager(), "tag");
        });

//        Checks if the add event button has been pressed
        addEventBtn.setOnClickListener(v -> {
            boolean error = false;
//            Ensures you enter a valid event name
            if (Objects.requireNonNull(eventNameInputTxt.getText()).toString().trim().isEmpty()) {
                eventNameInput.setError("Enter Event Name");
                error = true;
            } else {
                eventNameInput.setError(null);
            }

//            Ensures you chose an event type
            if (eventsChoice.getText().toString().isEmpty()) {
                eventsDropdown.setError("Choose a type of Event");
                error = true;
            } else {
                eventsDropdown.setError(null);
            }

//            Ensures that you chose a time for the event
            if (timeTxt.getText().toString().isEmpty()) {
                timeHeaderTxt.setError("Set a time");
                error = true;
            } else {
                timeHeaderTxt.setError(null);
            }

//            Ensures that you didn't leave the address empty
            if (Objects.requireNonNull(addressInputTxt.getText()).toString().trim().isEmpty()) {
                addressInput.setError("Enter Address");
                error = true;
            } else {
                addressInput.setError(null);
            }

//            Checks if you made an error with either the name, type, time, or address
            if (!error) {
//                Creates event object and adds it
                Event event = new Event(date, eventNameInputTxt.getText().toString().trim(), eventsChoice.getText().toString().trim(), timeTxt.getText().toString(), addressInputTxt.getText().toString().trim(), notesInputTxt.getText().toString().trim(), "");
                event.setAttendance("0/" + Database.getTeam(Database.getCurrentAcc().getActiveTeam()).getParents().size());
                addEvent(event);
                Toast.makeText(AddEventActivity.this, "Event Added", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void addEvent(Event event) {
        ArrayList<Event> events = Database.getTeam(Database.getCurrentAcc().getActiveTeam()).getEvents();
        events.add(event);
        Database.getTeam(Database.getCurrentAcc().getActiveTeam()).setEvents(events, true);
    }
}