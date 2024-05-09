package com.example.teamsync.fragments;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.os.Handler;
import android.os.Looper;
import android.text.format.DateFormat;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CalendarView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.teamsync.Database;
import com.example.teamsync.Helpers;
import com.example.teamsync.R;
import com.example.teamsync.activities.AddEventActivity;
import com.example.teamsync.activities.MainActivity;
import com.example.teamsync.adapters.EventsRecViewAdapter;
import com.example.teamsync.models.Announcement;
import com.example.teamsync.models.Event;
import com.example.teamsync.models.Team;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class eventsFragment extends Fragment {

    private View view;
    private EventsRecViewAdapter adapter;
    private RelativeLayout notFoundGroup;
    private TextView dateTxt, numEventsTxt;
    private SwipeRefreshLayout refreshLayout;
    private final Handler handler = new Handler();
    String currentCalDate;
    private Team team;
    private ArrayList<Announcement> announcements;
    private ArrayList<Event> events;
    private int currentYear = Calendar.getInstance().get(Calendar.YEAR);
    private int currentMonth = Calendar.getInstance().get(Calendar.MONTH);
    private int currentDay = Calendar.getInstance().get(Calendar.DAY_OF_MONTH);

    @SuppressLint("SetTextI18n")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_events, container, false);

        Helpers.getLocalData(getContext());
        team = Helpers.getTeamLocalData(); // Sets team based on team in Database list
        announcements = Helpers.getAnnouncementsLocalData();
        events = Helpers.getEventsLocalData();
        team.setAnnouncements(announcements, false);
        team.setEvents(events, false);

        // Gets calender objects
        Calendar calTd = Calendar.getInstance();
        Calendar calDate = Calendar.getInstance();
        currentCalDate = DateFormat.format("MMMM dd, yyyy", calDate).toString();

        // Sets views and layouts based on their ids
        RecyclerView eventsRecyclerView = view.findViewById(R.id.eventsRecyclerView);
        CalendarView calendarView = view.findViewById(R.id.calendar);
        dateTxt = view.findViewById(R.id.dateTxt);
        numEventsTxt = view.findViewById(R.id.numEventsTxt);
        notFoundGroup = view.findViewById(R.id.notFoundGroup);
        FloatingActionButton addEventFab = view.findViewById(R.id.addEventFab);
        refreshLayout = view.findViewById(R.id.swipeRefresh);

        // Sets Event adapter
        adapter = new EventsRecViewAdapter(getContext());
        updateRecycler(team);
        eventsRecyclerView.setAdapter(adapter);
        eventsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // Updates number of events
        checkEvents();
        String numEvents = Event.getEventsForDay(team.getEvents(), currentCalDate).size() + " Activities";
        numEventsTxt.setText(numEvents);

        if (!Database.currentAcc.getType().equals("Coach")) { // Checks if account type isn't a coach
            addEventFab.setVisibility(View.GONE);
        }

        // Listener to see if date was changed on the calendar
        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> calenderListener(calTd, calDate, year, month, dayOfMonth));

        // Listener to see if add event button was pressed
        addEventFab.setOnClickListener(v -> addEventListener(calTd, calDate));
        handler.post(runnable);

        refreshLayout.setOnRefreshListener(this::refreshListener);

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        Helpers.getLocalData(getContext());
        team = Helpers.getTeamLocalData(); // Updates team
        Helpers.updateLocalTeamData(team);
        Helpers.updateLocalEventsData(team.getEvents());
        assert team != null;
        updateRecycler(team);
    }

    private void calenderListener(Calendar calTd, Calendar calDate, int year, int month, int dayOfMonth) {
        // Set date text based on date chosen
        currentYear = year;
        currentMonth = month;
        currentDay = dayOfMonth;
        calDate.set(year, month, dayOfMonth);
        currentCalDate = DateFormat.format("MMMM dd, yyyy", calDate).toString();

        String date;
        int currentMonth = calTd.get(Calendar.MONTH);
        int currentDay = calTd.get(Calendar.DAY_OF_MONTH);
        int currentYear = calTd.get(Calendar.YEAR);

        // Checks what day it is
        if (currentMonth == month && currentDay == dayOfMonth && currentYear == year) {
            date = "Today";
        } else if (currentMonth == month && currentYear == year && currentDay == (dayOfMonth - 1)) {
            date = "Tomorrow";
        } else if (currentMonth == month && currentYear == year && currentDay == (dayOfMonth + 1)) {
            date = "Yesterday";
        } else if (currentYear != year) {
            date = currentCalDate;
        } else {
            date = DateFormat.format("MMMM dd", calDate).toString();
        }

        // Updates text
        dateTxt.setText(date);
        updateRecycler(team);
    }

    private void addEventListener(Calendar calTd, Calendar calDate) {
        if (calDate.before(calTd)) { // Checks if date is in the past
            Toast.makeText(getContext(), "Can't Create an Event in the Past", Toast.LENGTH_SHORT).show();
            return;
        }

        // Switches fragment to Add Event Activity and adds date as an argument
        Intent intent = new Intent(getActivity(), AddEventActivity.class);
        intent.putExtra("year", currentYear);
        intent.putExtra("month", currentMonth);
        intent.putExtra("day", currentDay);
        startActivity(intent);
    }

    private final Runnable runnable = new Runnable() {
        @Override
        public void run() {
            checkEvents();
            String numEvents = Event.getEventsForDay(team.getEvents(), currentCalDate).size() + " Activities";
            numEventsTxt.setText(numEvents);
            handler.postDelayed(runnable, 100);
        }
    };

    public void updateRecycler(Team team) {
        adapter.setEvents(Event.getEventsForDay(team.getEvents(), currentCalDate));
    }

    public void checkEvents() {
        notFoundGroup = view.findViewById(R.id.notFoundGroup);
        if (Database.getCurrentAcc() != null) {
            if (Event.getEventsForDay(team.getEvents(), currentCalDate).isEmpty()) {
                notFoundGroup.setVisibility(View.VISIBLE);
            } else {
                notFoundGroup.setVisibility(View.GONE);
            }
        }
    }

    private void refreshListener() {
        new Handler(Looper.getMainLooper()).post(() -> {
            Team newTeam = Database.getTeamFromDatabase(team.getId());
            if (newTeam != null) {
                Database.replaceTeam(newTeam);
                adapter.setEvents(Event.getEventsForDay(newTeam.getEvents(), currentCalDate));
                team = newTeam;
                Helpers.getLocalData(getContext());
                Helpers.updateLocalTeamData(team);
                Helpers.updateLocalEventsData(team.getEvents());

                refreshLayout.setRefreshing(false);
            } else {
                Toast.makeText(getContext(), "Couldn't find any events for this team", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(getActivity(), MainActivity.class);
                startActivity(intent);
            }
        });
    }
}
