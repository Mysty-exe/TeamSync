package com.example.teamsync.adapters;


import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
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
import com.example.teamsync.R;
import com.example.teamsync.models.Team;
import com.example.teamsync.activities.HomePageActivity;
import com.example.teamsync.activities.MainActivity;
import com.example.teamsync.activities.TeamActivity;

import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.List;

public class TeamsRecViewAdapter extends RecyclerView.Adapter<TeamsRecViewAdapter.ViewHolder> {
    private RecyclerView recyclerView;
    private AlertDialog.Builder builder;
    private List<String> teams = new ArrayList<>();
    private MainActivity mainActivity;
    private Context context;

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
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Database.getCurrentAcc().setActiveTeam(teams.get(position));
                Intent intent = new Intent(context, TeamActivity.class);
                intent.putExtra("Team", teams.get(position));
                context.startActivity(intent);
            }
        });

        Team team = Database.getTeam(teams.get(position));
        holder.txtTeam.setText(team.getName());
        holder.txtCoach.setText(Database.getAccount(team.getCoach()).getFullName());
        holder.imgSport.setImageResource(team.getImage());

        int menuId;
        if (Database.getCurrentAcc().getType().equals("Coach") && Database.currentAcc.getUserId().equals(team.getCoach())) {
            menuId = R.id.delete;
        } else {
            menuId = R.id.leave;
        }

        holder.imgMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                PopupMenu popup = new PopupMenu(context, v);
                popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                    @Override
                    public boolean onMenuItemClick(MenuItem item) {
                        if (item.getItemId() == menuId) {
                            confirmDialog(Database.currentAcc.getUserId().equals(team.getCoach()));
                            builder.setPositiveButton("Confirm",
                                    new DialogInterface.OnClickListener() {
                                        @Override
                                        public void onClick(DialogInterface dialog, int which) {
                                            if (Database.currentAcc.getType().equals("Coach") && Database.currentAcc.getUserId().equals(team.getCoach())) {
                                                Log.i("Database", "Id: " + teams.get(holder.getAdapterPosition()));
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
                                                ArrayList<String> teamPlayers = team.getPlayers();
                                                List<String> teams = Database.currentAcc.getTeamIds();
                                                teamPlayers.remove(Database.currentAcc.getUserId());
                                                teams.remove(team.getId());
                                                team.setPlayers(teamPlayers);
                                                Database.currentAcc.setTeamIds(teams);

                                                Database.updateAccount(Database.currentAcc);
                                                Database.updateTeam(team);
                                            }
                                        }
                                    });
                            builder.setNegativeButton(android.R.string.cancel, new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                }
                            });
                            AlertDialog dialog = builder.create();
                            dialog.show();
                        }
                        return false;
                    }
                });
                MenuInflater inflater = popup.getMenuInflater();

                if (Database.getCurrentAcc().getType().equals("Coach") && Database.currentAcc.getUserId().equals(team.getCoach())) {
                    inflater.inflate(R.menu.team_actions_coach, popup.getMenu());
                } else {
                    inflater.inflate(R.menu.team_actions_rest, popup.getMenu());
                }
                popup.show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return teams.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        private TextView txtTeam, txtCoach;
        private ImageView imgSport, imgMenu;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            recyclerView = itemView.findViewById(R.id.teamsRecView);
            txtTeam = itemView.findViewById(R.id.teamNameTxt);
            txtCoach = itemView.findViewById(R.id.coachTxt);
            imgSport = itemView.findViewById(R.id.sportImg);
            imgMenu = itemView.findViewById(R.id.imgMenu);
        }
    }
}
