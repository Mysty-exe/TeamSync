package com.example.teamsync.adapters;


import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.ActivityOptions;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.teamsync.Database;
import com.example.teamsync.Helpers;
import com.example.teamsync.R;
import com.example.teamsync.models.Team;
import com.example.teamsync.activities.TeamActivity;
import com.google.android.material.progressindicator.CircularProgressIndicator;

import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.List;

public class TeamsRecViewAdapter extends RecyclerView.Adapter<TeamsRecViewAdapter.ViewHolder> {
    private AlertDialog.Builder builder;
    private List<String> teams = new ArrayList<>();
    private final Context context;
    private Handler handler = new Handler();

    public List<String> getTeamIds() {
        return teams;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setTeamIds(List<String> teams) {
        this.teams = teams;
        notifyDataSetChanged();
    }

    private void confirmDialog(Boolean isMainCoach) {
        builder = new AlertDialog.Builder(context, R.style.DialogTheme);
        if (isMainCoach) {
            builder.setTitle("Delete Team");
            builder.setMessage("Are you sure you want to delete this team?");
        } else {
            builder.setTitle("Leave Team");
            builder.setMessage("Are you sure you want to leave this team?");
        }
    }

    public TeamsRecViewAdapter(Context context) {
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_teams, parent, false);
        return new ViewHolder(view);
    }

    @SuppressLint("DiscouragedApi")
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.itemView.setOnClickListener(v -> {
            handler.post(() -> {
                holder.loadingWheel.setVisibility(View.VISIBLE);
            });

            Helpers.getLocalData(context);
            Team team = Database.getTeam(teams.get(position));
            assert team != null;
            Helpers.updateLocalTeamData(team);
            Helpers.updateLocalAnnouncementsData(team.getAnnouncements());
            Helpers.updateLocalEventsData(team.getEvents());
            Helpers.updateLocalPeopleData(Database.getUsersInTeam(team));

            Intent intent = new Intent(context, TeamActivity.class);
            intent.putExtra("Team", teams.get(position));
            Database.getCurrentAcc().setActiveTeam(teams.get(position));
            Bundle bundle = ActivityOptions.makeSceneTransitionAnimation((Activity) context).toBundle();
            context.startActivity(intent, bundle);
        });

        Team team = Database.getTeam(teams.get(position));
        if (team != null) {
            String numOfPlayers = team.getPlayers().size() + " Players";
            holder.txtTeam.setText(team.getName());
            holder.txtNumOfPlayers.setText(numOfPlayers);
            holder.txtCoach.setText(Database.getAccount(team.getCoach()).getFullName());
            holder.imgSport.setImageResource(team.getImage());
            holder.loadingWheel.setVisibility(View.GONE);

            holder.imgMenu.setOnClickListener(v -> optionsListener(holder, v, team));
        } else {
            Log.e("Database", "Couldn't find team");
        }
    }

    @Override
    public int getItemCount() {
        return teams.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final CircularProgressIndicator loadingWheel;
        private final TextView txtTeam, txtCoach, txtNumOfPlayers;
        private final ImageView imgSport, imgMenu;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            RecyclerView recyclerView = itemView.findViewById(R.id.teamsRecView);
            txtTeam = itemView.findViewById(R.id.teamNameTxt);
            txtCoach = itemView.findViewById(R.id.coachTxt);
            txtNumOfPlayers = itemView.findViewById(R.id.numOfPplTxt);
            imgSport = itemView.findViewById(R.id.sportImg);
            imgMenu = itemView.findViewById(R.id.imgMenu);
            loadingWheel = itemView.findViewById(R.id.loadingWheel);
        }
    }

    /*
        Opens up popup menu and lets user leave/delete teams

        Args:
            holder (ViewHolder Object)
            v (View Object)
            team (Team Object)
        Returns:
            (void)
    */

    private void optionsListener(ViewHolder holder, View v, Team team) {
        PopupMenu popup = new PopupMenu(context, v);
        confirmDialog(Database.currentAcc.getUserId().equals(team.getCoach()));
        if (Database.currentAcc.getUserId().equals(team.getCoach())) {
            popup.setOnMenuItemClickListener(item -> {
                builder.setPositiveButton("Confirm", (dialog, which) -> {
                    Document queryFilter = new Document("_id", new ObjectId(teams.get(holder.getAdapterPosition())));
                    Database.teamCollection.deleteOne(queryFilter).getAsync(result -> {
                        if (result.isSuccess()) {
                            Log.i("Database", "Successfully deleted the team.");
                            teams.remove(holder.getAdapterPosition());
                            setTeamIds(teams);
                            Database.getCurrentAcc().setTeamIds(teams);
                            Database.updateAccount(Database.getCurrentAcc());
                        } else {
                            Log.e("Database", "Error deleting the team, " + result.getError().toString());
                        }
                    });
                });
                builder.setNegativeButton("Cancel", (dialog, which) -> {

                });
                AlertDialog dialog = builder.create();
                dialog.show();

                return false;
            });
        } else {
            popup.setOnMenuItemClickListener(item -> {
                builder.setPositiveButton("Confirm", (dialog, which) -> {
                    switch (Database.getCurrentAcc().getType()) {
                        case "Player":
                            ArrayList<String> teamPlayers = team.getPlayers();
                            teamPlayers.remove(Database.currentAcc.getUserId());
                            team.setPlayers(teamPlayers);
                        case "Coach":
                            ArrayList<String> teamCoaches = team.getCoaches();
                            teamCoaches.remove(Database.currentAcc.getUserId());
                            team.setCoaches(teamCoaches);
                        case "Parent":
                            ArrayList<String> teamParents = team.getParents();
                            teamParents.remove(Database.currentAcc.getUserId());
                            team.setParents(teamParents);
                    }

                    teams.remove(holder.getAdapterPosition());
                    setTeamIds(teams);
                    Database.currentAcc.setTeamIds(teams);
                    Database.updateAccount(Database.getCurrentAcc());
                    Database.updateTeam(team);
                    Database.updateTeams(Database.getCurrentAcc());
                    Log.i("Database", "Successfully left the team.");
                });
                builder.setNegativeButton("Cancel", (dialog, which) -> {

                });
                AlertDialog dialog = builder.create();
                dialog.show();

                return false;
            });
        }

        MenuInflater inflater = popup.getMenuInflater();
        if (Database.currentAcc.getUserId().equals(team.getCoach())) {
            inflater.inflate(R.menu.team_actions_coach, popup.getMenu());
        } else {
            inflater.inflate(R.menu.team_actions_rest, popup.getMenu());
        }
        popup.show();
    }
}

