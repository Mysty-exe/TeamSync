package com.example.teamsync.fragments;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;

import com.example.teamsync.Database;
import com.example.teamsync.R;
import com.example.teamsync.activities.HomePageActivity;
import com.example.teamsync.adapters.CoachesRecViewAdapter;
import com.example.teamsync.adapters.ParentsRecViewAdapter;
import com.example.teamsync.adapters.PlayersRecViewAdapter;
import com.example.teamsync.models.Team;

public class teamFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_team, container, false);
        Team team = Database.getTeam(Database.getCurrentAcc().getActiveTeam()); // Gets team from Database list
        assert team != null;

        // Sets layout and recycler view objects based on their id
        RelativeLayout coachesGroup = view.findViewById(R.id.coaches);
        RelativeLayout playersGroup = view.findViewById(R.id.players);
        RelativeLayout parentsGroup = view.findViewById(R.id.parents);
        RecyclerView coachesRecView = view.findViewById(R.id.coachesRecView);
        RecyclerView playersRecView = view.findViewById(R.id.playersRecView);
        RecyclerView parentsRecView = view.findViewById(R.id.parentsRecView);

        // Sets coaches adapter
        CoachesRecViewAdapter coachesAdapter = new CoachesRecViewAdapter(getContext());
        coachesAdapter.setCoaches(team.getCoaches());
        coachesRecView.setAdapter(coachesAdapter);
        coachesRecView.setLayoutManager(new LinearLayoutManager(getContext()));

        // Sets players adapter
        PlayersRecViewAdapter playersAdapter = new PlayersRecViewAdapter(getContext());
        playersAdapter.setPlayers(team.getPlayers());
        playersRecView.setAdapter(playersAdapter);
        playersRecView.setLayoutManager(new LinearLayoutManager(getContext()));

        // Sets parent adapter
        ParentsRecViewAdapter parentsAdapter = new ParentsRecViewAdapter(getContext());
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

        return view;
    }
}