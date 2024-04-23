package com.example.teamsync.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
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
import com.example.teamsync.R;
import com.example.teamsync.activities.MainActivity;
import com.example.teamsync.adapters.CoachesRecViewAdapter;
import com.example.teamsync.adapters.ParentsRecViewAdapter;
import com.example.teamsync.adapters.PlayersRecViewAdapter;
import com.example.teamsync.models.Team;

public class teamFragment extends Fragment {

    RelativeLayout people, loadingScreen, coachesGroup, playersGroup, parentsGroup;
    private CoachesRecViewAdapter coachesAdapter;
    private PlayersRecViewAdapter playersAdapter;
    private ParentsRecViewAdapter parentsAdapter;
    SwipeRefreshLayout swipeRefresh;
    private Team team;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        team = Database.getTeam(Database.getCurrentAcc().getActiveTeam()); // Gets team from Database list
        View view = inflater.inflate(R.layout.fragment_team, container, false);
        assert team != null;

        // Sets layout and recycler view objects based on their id
        people = view.findViewById(R.id.people);
        loadingScreen = view.findViewById(R.id.loadingScreen);
        coachesGroup = view.findViewById(R.id.coaches);
        playersGroup = view.findViewById(R.id.players);
        parentsGroup = view.findViewById(R.id.parents);
        RecyclerView coachesRecView = view.findViewById(R.id.coachesRecView);
        RecyclerView playersRecView = view.findViewById(R.id.playersRecView);
        RecyclerView parentsRecView = view.findViewById(R.id.parentsRecView);
        swipeRefresh = view.findViewById(R.id.swipeRefresh);


        // Sets coaches adapter
        coachesAdapter = new CoachesRecViewAdapter(getContext());
        coachesAdapter.setCoaches(team.getCoaches());
        coachesRecView.setAdapter(coachesAdapter);
        coachesRecView.setLayoutManager(new LinearLayoutManager(getContext()));

        // Sets players adapter
        playersAdapter = new PlayersRecViewAdapter(getContext());
        playersAdapter.setPlayers(team.getPlayers());
        playersRecView.setAdapter(playersAdapter);
        playersRecView.setLayoutManager(new LinearLayoutManager(getContext()));

        // Sets parent adapter
        parentsAdapter = new ParentsRecViewAdapter(getContext());
        parentsAdapter.setParents(team.getParents());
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

    private void refreshListener() {
        new Handler(Looper.getMainLooper()).post(() -> {
            Team newTeam = Database.getTeamFromDatabase(team.getId());
            if (newTeam != null) {
                Database.replaceTeam(newTeam);
                coachesAdapter.setCoaches(newTeam.getCoaches());
                playersAdapter.setPlayers(newTeam.getPlayers());
                parentsAdapter.setParents(newTeam.getParents());
                team = newTeam;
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