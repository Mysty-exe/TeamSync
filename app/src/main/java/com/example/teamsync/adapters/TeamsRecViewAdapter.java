package com.example.teamsync.adapters;


import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.teamsync.Database;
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
        builder.setCancelable(true);
        if (Database.getCurrentAcc().getType().equals("Coach") && isMainCoach) {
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
            Intent intent = new Intent(context, TeamActivity.class);
            intent.putExtra("Team", teams.get(position));
            Database.getCurrentAcc().setActiveTeam(teams.get(position));
            context.startActivity(intent);
        });

        Team team = Database.getTeam(teams.get(position));
        if (team != null) {
            holder.txtTeam.setText(team.getName());
            holder.txtCoach.setText(Database.getAccount(team.getCoach()).getFullName());
            holder.imgSport.setImageResource(team.getImage());
            holder.loadingWheel.setVisibility(View.GONE);

            int menuId;
            if (Database.getCurrentAcc().getType().equals("Coach") && Database.currentAcc.getUserId().equals(team.getCoach())) {
                menuId = R.id.delete;
            } else {
                menuId = R.id.leave;
            }

            holder.imgMenu.setOnClickListener(v -> {
                optionsListener(holder, v, team, menuId);
            });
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
        private final TextView txtTeam, txtCoach;
        private final ImageView imgSport, imgMenu;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            RecyclerView recyclerView = itemView.findViewById(R.id.teamsRecView);
            txtTeam = itemView.findViewById(R.id.teamNameTxt);
            txtCoach = itemView.findViewById(R.id.coachTxt);
            imgSport = itemView.findViewById(R.id.sportImg);
            imgMenu = itemView.findViewById(R.id.imgMenu);
            loadingWheel = itemView.findViewById(R.id.loadingWheel);
        }
    }

    private void optionsListener(ViewHolder holder, View v, Team team, int menuId) {
        PopupMenu popup = new PopupMenu(context, v);
        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == menuId) {
                confirmDialog(Database.currentAcc.getUserId().equals(team.getCoach()));
                builder.setPositiveButton("Confirm",
                        (dialog, which) -> {
                            if (Database.currentAcc.getType().equals("Coach") && Database.currentAcc.getUserId().equals(team.getCoach())) {
                                Document queryFilter = new Document("_id", new ObjectId(teams.get(holder.getAdapterPosition())));
                                Database.teamCollection.deleteOne(queryFilter).getAsync(result -> {
                                    if (result.isSuccess()) {
                                        Log.i("Database", "Successfully deleted the team.");
                                    } else {
                                        Log.e("Database", "Error deleting the team, " + result.getError().toString());
                                    }
                                });

                                teams.remove(holder.getAdapterPosition());
                                setTeamIds(teams);
                                Database.getCurrentAcc().setTeamIds(teams);
                            } else {
                                if (Database.getCurrentAcc().getType().equals("Player")) {
                                    ArrayList<String> teamPlayers = team.getPlayers();
                                    teamPlayers.remove(Database.currentAcc.getUserId());
                                    team.setPlayers(teamPlayers);
                                } else if (Database.getCurrentAcc().getType().equals("Coach")) {
                                    ArrayList<String> teamCoaches = team.getCoaches();
                                    teamCoaches.remove(Database.currentAcc.getUserId());
                                    team.setPlayers(teamCoaches);
                                } else if (Database.getCurrentAcc().getType().equals("Parent")) {
                                    ArrayList<String> teamParents = team.getParents();
                                    teamParents.remove(Database.currentAcc.getUserId());
                                    team.setPlayers(teamParents);
                                }

                                Database.updateTeam(team);
                                Database.currentAcc.setTeamIds(teams);
                                Database.updateAccount(Database.currentAcc);
                                teams.remove(team.getId());
                                Database.updateTeams(Database.getCurrentAcc());
                                Log.i("Database", "Successfully left the team.");
                            }
                        });
                builder.setNegativeButton(android.R.string.cancel, (dialog, which) -> {
                });
                AlertDialog dialog = builder.create();
                dialog.show();
            }
            return false;
        });
        MenuInflater inflater = popup.getMenuInflater();

        if (Database.getCurrentAcc().getType().equals("Coach") && Database.currentAcc.getUserId().equals(team.getCoach())) {
            inflater.inflate(R.menu.team_actions_coach, popup.getMenu());
        } else {
            inflater.inflate(R.menu.team_actions_rest, popup.getMenu());
        }
        popup.show();
    }
}
