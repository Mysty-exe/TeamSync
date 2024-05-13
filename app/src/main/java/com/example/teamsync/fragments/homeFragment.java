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

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.teamsync.Database;
import com.example.teamsync.Helpers;
import com.example.teamsync.R;
import com.example.teamsync.activities.MainActivity;
import com.example.teamsync.adapters.AnnouncementsRecViewAdapter;
import com.example.teamsync.models.Account;
import com.example.teamsync.models.Announcement;
import com.example.teamsync.models.Event;
import com.example.teamsync.models.Team;
import com.github.leandroborgesferreira.loadingbutton.customViews.CircularProgressButton;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.gson.JsonObject;

import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Objects;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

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
    private ArrayList<Announcement> announcements;
    private ArrayList<Event> events;
    private ArrayList<Account> users;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_home, container, false);

        Helpers.getLocalData(getContext());
        team = Helpers.getTeamLocalData(); // Sets team based on team in Database list
        announcements = Helpers.getAnnouncementsLocalData();
        events = Helpers.getEventsLocalData();
        users = Helpers.getUsersLocalData();
        team.setAnnouncements(announcements, false);
        team.setEvents(events, false);
        team.setUsers(users);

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
            Helpers.hideKeyboardFrom(getContext(), v);
            announcementInput.clearFocus();
        });

        // Listener to see if post button has been clicked
        postBtn.setOnClickListener(v -> {
            handler.post(addAnnouncement);
            Helpers.hideKeyboardFrom(getContext(), v);
        });
        handler.post(runnable);

        swipeRefresh.setOnRefreshListener(this::refreshListener);

        return view;
    }

    /*
        Sets up banner and other text in fragment

        Returns:
            (void)
    */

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

    /*
        Checks if there are any announcements every 0.1 seconds

        Returns:
            (void)
    */

    private final Runnable runnable = new Runnable() {
        @Override
        public void run() {
            checkAnnouncements();
            handler.postDelayed(runnable, 100);
        }
    };

    /*
        Asynchronous function that adds an announcement when one is enterec

        Returns:
            (void)
    */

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
            Announcement announcementToAdd = new Announcement(Database.getCurrentAcc().getUserId(), Database.getCurrentAcc().getFullName(), time, announcementTxt.getText().toString(), team.getId(), "False", "False");
            team.addAnnouncement(announcementToAdd, true);
            adapter.setAnnouncements(team.getAnnouncements());

            // Closes up announcement text field
            announcementTxt.setText("");
            announcementInput.clearFocus();
            announcementBtns.setVisibility(View.GONE);
            notFound.setVisibility(View.INVISIBLE);
            for (Account user: users) {
                if (!Objects.equals(user.getUserId(), Database.currentAcc.getUserId())) {
                    sendNotifications(announcementToAdd, user.getFcmToken());
                }
            }
        }
    };

    /*
        Sends notifications to the whole team when an announcement has been sent

        Args:
            announcement (Announcement Object)
            otherUserFCMToken (String)
        Returns:
            (void)
    */

    private void sendNotifications(Announcement announcement, String otherUserFCMToken) {
        try {
            JSONObject jsonObject = new JSONObject();
            JSONObject notificationObject = new JSONObject();
            JSONObject dataObject = new JSONObject();

            notificationObject.put("title", announcement.getSenderName() + " has sent an announcement.");
            notificationObject.put("body", announcement.getMessage());
            dataObject.put("type", "announcement");
            dataObject.put("team", Database.getCurrentAcc().getActiveTeam());

            jsonObject.put("notification", notificationObject);
            jsonObject.put("data", dataObject);
            jsonObject.put("to", otherUserFCMToken);

            Helpers.callApi(jsonObject);
        } catch (Exception e) {}
    }

    /*
        Refreshes announcements adapter straight from the database

        Returns:
            (void)
    */

    private void refreshListener() {
        new Handler(Looper.getMainLooper()).post(() -> {
            Team newTeam = Database.getTeamFromDatabase(team.getId());
            if (newTeam != null) {
                Database.replaceTeam(newTeam);
                adapter.setAnnouncements(newTeam.getAnnouncements());
                setUpLayout();
                team = newTeam;

                Helpers.getLocalData(getContext());
                Helpers.updateLocalTeamData(team);
                Helpers.updateLocalAnnouncementsData(team.getAnnouncements());

                swipeRefresh.setRefreshing(false);
            } else {
                Toast.makeText(getContext(), "Couldn't find the team for the announcements", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(getActivity(), MainActivity.class);
                startActivity(intent);
            }
        });
    }

    /*
        Checks if the announcements adapter is empty or not

        Args:
            context (Context Object)
            view (View Object)
        Returns:
            (void)
    */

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
}
