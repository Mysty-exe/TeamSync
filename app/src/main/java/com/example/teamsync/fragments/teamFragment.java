package com.example.teamsync.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.teamsync.Database;
import com.example.teamsync.Helpers;
import com.example.teamsync.R;
import com.example.teamsync.activities.MainActivity;
import com.example.teamsync.adapters.CoachesRecViewAdapter;
import com.example.teamsync.adapters.ParentsRecViewAdapter;
import com.example.teamsync.adapters.PlayersRecViewAdapter;
import com.example.teamsync.models.Account;
import com.example.teamsync.models.Announcement;
import com.example.teamsync.models.Event;
import com.example.teamsync.models.Team;

import java.util.ArrayList;

public class teamFragment extends Fragment {

    RelativeLayout people, coachesGroup, playersGroup, parentsGroup;
    private CoachesRecViewAdapter coachesAdapter;
    private PlayersRecViewAdapter playersAdapter;
    private ParentsRecViewAdapter parentsAdapter;
    SwipeRefreshLayout swipeRefresh;
    private Team team;
    private ArrayList<Announcement> announcements;
    private ArrayList<Event> events;
    private ArrayList<Account> users;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_team, container, false);

        team = Helpers.getTeamLocalData(); // Sets team based on team in Database list
        announcements = Helpers.getAnnouncementsLocalData();
        events = Helpers.getEventsLocalData();
        users = Helpers.getUsersLocalData();
        team.setAnnouncements(announcements, false);
        team.setEvents(events, false);
        team.setUsers(users);

        // Sets layout and recycler view objects based on their id
        people = view.findViewById(R.id.people);
        coachesGroup = view.findViewById(R.id.coaches);
        playersGroup = view.findViewById(R.id.players);
        parentsGroup = view.findViewById(R.id.parents);
        RecyclerView coachesRecView = view.findViewById(R.id.coachesRecView);
        RecyclerView playersRecView = view.findViewById(R.id.playersRecView);
        RecyclerView parentsRecView = view.findViewById(R.id.parentsRecView);
        swipeRefresh = view.findViewById(R.id.swipeRefresh);

        // Sets coaches adapter
        coachesAdapter = new CoachesRecViewAdapter(getContext(), users);
        coachesAdapter.setCoaches(team.getCoaches());
        coachesAdapter.setUsers(users);
        coachesRecView.setAdapter(coachesAdapter);
        coachesRecView.setLayoutManager(new LinearLayoutManager(getContext()));

        // Sets players adapter
        playersAdapter = new PlayersRecViewAdapter(getContext(), users);
        playersAdapter.setPlayers(team.getPlayers());
        playersAdapter.setUsers(users);
        playersRecView.setAdapter(playersAdapter);
        playersRecView.setLayoutManager(new LinearLayoutManager(getContext()));

        // Sets parent adapter
        parentsAdapter = new ParentsRecViewAdapter(getContext(), users);
        parentsAdapter.setParents(team.getParents());
        parentsAdapter.setUsers(users);
        parentsRecView.setAdapter(parentsAdapter);
        parentsRecView.setLayoutManager(new LinearLayoutManager(getContext()));

        // Checks if any of the lists are empty
        if (team.getCoaches().isEmpty()) {
            coachesGroup.setVisibility(View.GONE);
        } if (team.getPlayers().isEmpty()) {
            playersGroup.setVisibility(View.GONE);
        } if (team.getParents().isEmpty()) {
            parentsGroup.setVisibility(View.GONE);
        }

        swipeRefresh.setOnRefreshListener(this::refreshListener);

        return view;
    }

    /*
        Checks if any of the three (Coaches, Players, Parents) adapters are empty

        Args:
            context (Context Object)
            view (View Object)
        Returns:
            (void)
    */

    private void checkPeople() {
        if (team.getCoaches().isEmpty()) {
            coachesGroup.setVisibility(View.GONE);
        } else {
            coachesGroup.setVisibility(View.VISIBLE);
        }

        if (team.getPlayers().isEmpty()) {
            playersGroup.setVisibility(View.GONE);
        } else {
            playersGroup.setVisibility(View.VISIBLE);
        }

        if (team.getParents().isEmpty()) {
            parentsGroup.setVisibility(View.GONE);
        } else {
            parentsGroup.setVisibility(View.VISIBLE);
        }
    }

    /*
        Refreshes people in team from database

        Args:
            context (Context Object)
            view (View Object)
        Returns:
            (void)
    */

    private void refreshListener() {
        new Handler(Looper.getMainLooper()).post(() -> {
            Team newTeam = Database.getTeamFromDatabase(team.getId());
            if (newTeam != null) {
                Database.replaceTeam(newTeam);
                coachesAdapter.setCoaches(newTeam.getCoaches());
                playersAdapter.setPlayers(newTeam.getPlayers());
                parentsAdapter.setParents(newTeam.getParents());
                team = newTeam;
                users = Database.getUsersInTeam(team);

                Helpers.getLocalData(getContext());
                Helpers.updateLocalTeamData(team);
                Helpers.updateLocalPeopleData(users);
                coachesAdapter.setUsers(users);
                playersAdapter.setUsers(users);
                parentsAdapter.setUsers(users);
                checkPeople();
                swipeRefresh.setRefreshing(false);
            } else {
                Toast.makeText(getContext(), "Couldn't find this team", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(getActivity(), MainActivity.class);
                startActivity(intent);
            }
        });
    }
}