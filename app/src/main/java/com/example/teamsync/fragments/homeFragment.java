package com.example.teamsync.fragments;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.teamsync.Database;
import com.example.teamsync.R;
import com.example.teamsync.activities.MainActivity;
import com.example.teamsync.adapters.AnnouncementsRecViewAdapter;
import com.example.teamsync.models.Account;
import com.example.teamsync.models.Announcement;
import com.example.teamsync.models.Team;
import com.github.leandroborgesferreira.loadingbutton.customViews.CircularProgressButton;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Calendar;
import java.util.Date;

public class homeFragment extends Fragment {
    private TextView teamName, coachName, joinCode;
    private LinearLayout announcementBtns;
    private RelativeLayout announcement, notFound;
    private MaterialButton cancelBtn, postBtn;
    private TextInputLayout announcementInput;
    private TextInputEditText announcementTxt;
    private SwipeRefreshLayout swipeRefresh;
    private AnnouncementsRecViewAdapter adapter;
    public AnnouncementsRecViewAdapter getAdapter() {
        return adapter;
    }
    private final Handler handler = new Handler();
    private View view;
    private Team team;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_home, container, false);
        team = Database.getTeam(Database.getCurrentAcc().getActiveTeam()); // Sets team based on team in Database list

        // Sets view objects based on their ids
        RecyclerView announcementsRecView = view.findViewById(R.id.announcementsRecView);
        announcement = view.findViewById(R.id.announcement);
        cancelBtn = view.findViewById(R.id.cancelBtn);
        postBtn = view.findViewById(R.id.postBtn);
        teamName = view.findViewById(R.id.teamNameTxt);
        coachName = view.findViewById(R.id.coachTxt);
        joinCode = view.findViewById(R.id.joinCodeTxt);
        announcementInput = view.findViewById(R.id.announcementInput);
        announcementTxt = view.findViewById(R.id.announcementInputTxt);
        announcementBtns = view.findViewById(R.id.announcementBtns);
        swipeRefresh = view.findViewById(R.id.swipeRefresh);
        notFound = view.findViewById(R.id.notFoundGroup);

        setUpLayout();

        if (team.getAnnouncements().isEmpty()) { // Checks if there are any announcements
            notFound.setVisibility(View.VISIBLE);
        } else {
            notFound.setVisibility(View.INVISIBLE);
        }

        // Sets announcements adapter
        adapter = new AnnouncementsRecViewAdapter(getContext());
        adapter.setAnnouncements(team.getAnnouncements());
        announcementsRecView.setAdapter(adapter);
        announcementsRecView.setLayoutManager(new LinearLayoutManager(getContext()));

        // Listener to see if announcement text field has been pressed
        announcementTxt.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                announcementBtns.setVisibility(View.VISIBLE);
            }
        });

        // Listener to see if cancel button has been pressed
        cancelBtn.setOnClickListener(v -> {
            announcementBtns.setVisibility(View.GONE);
            announcementTxt.setText("");
            hideKeyboardFrom(getContext(), v);
            announcementInput.clearFocus();
        });

        // Listener to see if post button has been clicked
        postBtn.setOnClickListener(v -> {
            handler.post(addAnnouncement);
            hideKeyboardFrom(getContext(), v);
        });
        handler.post(runnable);

        swipeRefresh.setOnRefreshListener(this::refreshListener);

        return view;
    }

    private void setUpLayout() {
        teamName.setText(team.getName());
        coachName.setText(Database.getAccount(team.getCoach()).getFullName());
        String joinCodeTxt = "Join Code: " + team.getJoinCode();
        joinCode.setText(joinCodeTxt);
        // Checks if account isn't a coach or if the person isn't allowed to post announcements
        if ((!Database.currentAcc.getType().equals("Coach") && !team.isPostAnnouncements()) || Database.currentAcc.getType().equals("Parent")) {
            announcement.setVisibility(View.GONE);
        }
    }

    private final Runnable runnable = new Runnable() {
        @Override
        public void run() {
            checkAnnouncements();
            handler.postDelayed(runnable, 100);
        }
    };

    private final Runnable addAnnouncement = new Runnable() {
        @Override
        public void run() {
            if (announcementTxt.getText().toString().trim().isEmpty()) { // Checks to see if announcement is empty
                return;
            }

            // Gets current date
            Date currentTime = Calendar.getInstance().getTime();
            boolean isPM = (currentTime.getHours() >= 12);
            @SuppressLint("DefaultLocale") String time = String.format("%02d:%02d %s", (currentTime.getHours() == 12 || currentTime.getHours() == 0) ? 12 : currentTime.getHours() % 12, currentTime.getMinutes(), isPM ? "PM" : "AM");

            // Sets announcement object and updates adapter
            Announcement announcementToAdd = new Announcement(Database.getCurrentAcc().getUserId(), Database.getCurrentAcc().getFullName(), time, announcementTxt.getText().toString(), team.getId(), "False");
            team.addAnnouncement(announcementToAdd, true);
            adapter.setAnnouncements(team.getAnnouncements());

            // Closes up announcement text field
            announcementTxt.setText("");
            announcementInput.clearFocus();
            announcementBtns.setVisibility(View.GONE);
            notFound.setVisibility(View.INVISIBLE);
        }
    };

    private void refreshListener() {
        new Handler(Looper.getMainLooper()).post(() -> {
            Team newTeam = Database.getTeamFromDatabase(team.getId());
            if (newTeam != null) {
                Database.replaceTeam(newTeam);
                adapter.setAnnouncements(newTeam.getAnnouncements());
                setUpLayout();
                team = newTeam;
                swipeRefresh.setRefreshing(false);
            } else {
                Toast.makeText(getContext(), "Couldn't find the team for the announcements", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(getActivity(), MainActivity.class);
                startActivity(intent);
            }
        });
    }

    private void checkAnnouncements() {
        RelativeLayout notFoundGroup = view.findViewById(R.id.notFoundGroup);
        Account account = Database.getCurrentAcc();
        if (account != null) {
            if (team.getAnnouncements().isEmpty()) {
                notFoundGroup.setVisibility(View.VISIBLE);
            } else {
                notFoundGroup.setVisibility(View.GONE);
            }
        }
    }

    private static void hideKeyboardFrom(Context context, View view) {
        InputMethodManager imm = (InputMethodManager) context.getSystemService(Activity.INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }
}
