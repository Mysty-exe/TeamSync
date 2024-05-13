package com.example.teamsync.activities;

import android.app.Activity;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.example.teamsync.Database;
import com.example.teamsync.R;
import com.example.teamsync.models.Team;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Objects;

public class AddTeamActivity extends Activity {

    private TextInputEditText teamNameTxt;
    private TextInputLayout sportsDropdown;
    private AutoCompleteTextView sportChoice;
    private TextView ageTxt, genderTxt;
    private RadioGroup ageGroup, genderGroup;
    private final MainActivity mainActivity = new MainActivity();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_addteam);

//        Sets window size
        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);
        int width = dm.widthPixels;
        int height = dm.heightPixels;
        getWindow().setLayout((int)(width * 0.9), (int)(height * 0.8));

//        Set view objects in the layout with the id
        teamNameTxt = findViewById(R.id.teamNameInputTxt);
        sportsDropdown = findViewById(R.id.sportsDropdown);
        sportChoice = findViewById(R.id.sportChoice);
        ageTxt = findViewById(R.id.ageTxt);
        ageGroup = findViewById(R.id.ageRadioGroup);
        genderTxt = findViewById(R.id.genderTxt);
        genderGroup = findViewById(R.id.genderRadioGroup);
        MaterialButton addTeamBtn = findViewById(R.id.addTeamBtn);
        ImageView exitBtn = findViewById(R.id.exitBtn);

//        Exit window by pressing exit button
        exitBtn.setOnClickListener(v -> finish());

//        Sets sport dropdown choices and adapter
        ArrayList<String> sports = new ArrayList<>();
        sports.add("Running");
        sports.add("Hockey");
        sports.add("Ringette");
        sports.add("Football");
        ArrayAdapter<String> sportsAdapter = new ArrayAdapter<>(
                this, R.layout.item_adapter, sports
        );
        sportChoice.setAdapter(sportsAdapter);

//        Listens to see if the add team button has been presses
        addTeamBtn.setOnClickListener(v -> addTeam());
    }

    /*
        Adds team to the adapter and into the database

        Returns:
            (void)
        */

    private void addTeam() {
        boolean error = false;
//                Ensures the team name is valid
        if (Objects.requireNonNull(teamNameTxt.getText()).toString().trim().isEmpty()) {
            teamNameTxt.setError("Enter Team Name");
            error = true;
        } else {
            teamNameTxt.setError(null);
        }

//                Ensures the sport choice is not empty
        if (sportChoice.getText().toString().isEmpty()) {
            sportsDropdown.setError("Choose a Sport");
            error = true;
        } else {
            sportsDropdown.setError(null);
        }

//                Ensures you chose an age
        RadioButton ageChoice = findViewById(ageGroup.getCheckedRadioButtonId());
        if (ageChoice == null) {
            ageTxt.requestFocus();
            ageTxt.setError("Choose an Age");
            error = true;
        } else {
            ageTxt.setError(null);
        }

//                Ensures you chose a gender
        RadioButton genderChoice = findViewById(genderGroup.getCheckedRadioButtonId());
        if (genderChoice == null) {
            genderTxt.requestFocus();
            genderTxt.setError("Choose a Gender");
            error = true;
        } else {
            genderTxt.setError(null);
        }

//                Checks for an error in the form
        if (error) {
            return;
        }

//                Sets team object and adds it
        String teamName = teamNameTxt.getText().toString().trim();
        String sport = sportChoice.getText().toString();
        String age = ageChoice.getText().toString();
        String gender = genderChoice.getText().toString();
        Team team = new Team(teamName, sport, Database.getCurrentAcc().getUserId(), age, gender);
        mainActivity.addTeam(team);
        Toast.makeText(AddTeamActivity.this, "Team Created", Toast.LENGTH_SHORT).show();
        finish();
    }
}
