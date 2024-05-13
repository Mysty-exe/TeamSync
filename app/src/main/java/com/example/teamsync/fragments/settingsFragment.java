package com.example.teamsync.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.example.teamsync.Database;
import com.example.teamsync.Helpers;
import com.example.teamsync.R;
import com.example.teamsync.models.Account;
import com.example.teamsync.models.Announcement;
import com.example.teamsync.models.Event;
import com.example.teamsync.models.Team;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;

public class settingsFragment extends Fragment {
    View view;
    private TextInputEditText teamNameTxt;
    private RadioGroup ageGroup;
    private RadioGroup genderGroup;
    private MaterialButton editTeamBtn;
    private SwitchMaterial announcementSwitch;
    private Team team;
    private ArrayList<Announcement> announcements;
    private ArrayList<Event> events;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_settings, container, false);
        team = Helpers.getTeamLocalData(); // Sets team based on team in Database list
        announcements = Helpers.getAnnouncementsLocalData();
        events = Helpers.getEventsLocalData();
        team.setAnnouncements(announcements, false);
        team.setEvents(events, false);

        // Sets view objects by their ids
        teamNameTxt = view.findViewById(R.id.teamNameInputTxtEdit);
        ageGroup = view.findViewById(R.id.ageRadioGroupEdit);
        genderGroup = view.findViewById(R.id.genderRadioGroupEdit);
        editTeamBtn = view.findViewById(R.id.editTeamBtn);
        announcementSwitch = view.findViewById(R.id.announcementSwitch);

        // Presets views
        announcementSwitch.setChecked(team.isPostAnnouncements());
        teamNameTxt.setText(team.getName());
        RadioButton ageBtn = getAge(view, team);
        RadioButton genderBtn = getGender(view, team);
        ageBtn.setChecked(true);
        genderBtn.setChecked(true);

        // Text change listener to see if team name has been changed
        teamNameTxt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (!team.getName().equals(teamNameTxt.getText().toString())) {
                    editTeamBtn.setVisibility(View.VISIBLE);
                } else {
                    if (ageBtn.getId() == ageGroup.getCheckedRadioButtonId() && genderBtn.getId() == genderGroup.getCheckedRadioButtonId() && announcementSwitch.isChecked() == team.isPostAnnouncements()) {
                        editTeamBtn.setVisibility(View.GONE);
                    }
                }
            }
        });

        // Listener to see if age has been changed
        ageGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (ageBtn.getId() != checkedId) {
                editTeamBtn.setVisibility(View.VISIBLE);
            } else {
                if (team.getName().equals(teamNameTxt.getText().toString()) && genderBtn.getId() == genderGroup.getCheckedRadioButtonId() && announcementSwitch.isChecked() == team.isPostAnnouncements()) {
                    editTeamBtn.setVisibility(View.GONE);
                }
            }
        });

        // Listener to see if gender has been changed
        genderGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (genderBtn.getId() != checkedId) {
                editTeamBtn.setVisibility(View.VISIBLE);
            } else {
                if (ageBtn.getId() == ageGroup.getCheckedRadioButtonId() && team.getName().equals(teamNameTxt.getText().toString()) && announcementSwitch.isChecked() == team.isPostAnnouncements()) {
                    editTeamBtn.setVisibility(View.GONE);
                }
            }
        });

        // Listener to see if post announcements switch has been changed
        announcementSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (announcementSwitch.isChecked() != team.isPostAnnouncements()) {
                editTeamBtn.setVisibility(View.VISIBLE);
            } else {
                if (genderBtn.getId() == genderGroup.getCheckedRadioButtonId() && ageBtn.getId() == ageGroup.getCheckedRadioButtonId() && team.getName().equals(teamNameTxt.getText().toString())) {
                    editTeamBtn.setVisibility(View.GONE);
                }
            }
        });

        // Edit Team Button Listener to see if the button has been clicked
        editTeamBtn.setOnClickListener(v -> editTeamListener(team));

        return view;
    }

    /*
        Edits team based on information changed

        Args:
            team (Team Object)
        Returns:
            (void)
    */

    private void editTeamListener(Team team) {
        boolean error = false;
        if (teamNameTxt.getText().toString().isEmpty()) { // Makes sure team name is valid
            teamNameTxt.setError("Enter Team Name");
            error = true;
        } else {
            teamNameTxt.setError(null);
        }

        if (error) {
            return;
        }

        // Sets radiobutton view objects by their id
        RadioButton age = view.findViewById(ageGroup.getCheckedRadioButtonId());
        RadioButton gender = view.findViewById(genderGroup.getCheckedRadioButtonId());

        // Changes team object based on changes made
        team.setName(teamNameTxt.getText().toString());
        team.setAge(age.getText().toString());
        team.setGender(gender.getText().toString());
        team.setPostAnnouncements(announcementSwitch.isChecked());
        editTeamBtn.setVisibility(View.GONE);
        Database.updateTeam(team);

        Helpers.getLocalData(getContext());
        Helpers.updateLocalTeamData(team);

        Toast.makeText(getContext(), "Changes Saved", Toast.LENGTH_SHORT).show();
    }

    /*
        returns age button based on argument

        Args:
            view (View Object)
            team (Team Object)
        Returns:
            (RadioButton)
    */

    private RadioButton getAge(View view, Team team) {
        RadioButton juniors = view.findViewById(R.id.junioursChoiceEdit);
        RadioButton seniors = view.findViewById(R.id.senioursChoiceEdit);

        if (juniors.getText().toString().equals(team.getAge())) {
            return juniors;
        } else {
            return seniors;
        }
    }

    /*
        Returns gender button based on arguments

        Args:
            view (View Object)
            team (Team Object)
        Returns:
            (RadioButton)
    */

    private RadioButton getGender(View view, Team team) {
        RadioButton male = view.findViewById(R.id.maleChoiceEdit);
        RadioButton female = view.findViewById(R.id.femaleChoiceEdit);
        RadioButton mixed = view.findViewById(R.id.mixedChoiceEdit);

        if (male.getText().toString().equals(team.getGender())) {
            return male;
        } else if (female.getText().toString().equals(team.getGender())) {
            return female;
        } else {
            return mixed;
        }
    }

}