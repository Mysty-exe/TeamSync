package com.example.teamsync.activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.PopupMenu;
import android.widget.RelativeLayout;

import com.example.teamsync.Database;
import com.example.teamsync.R;
import com.example.teamsync.models.Account;
import com.example.teamsync.models.Team;
import com.example.teamsync.adapters.TeamsRecViewAdapter;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.gson.Gson;

import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView teamsRecView;
    private TeamsRecViewAdapter adapter = new TeamsRecViewAdapter(this);
    public TeamsRecViewAdapter getAdapter() {
        return adapter;
    }
    private FloatingActionButton profileFab, addFab;
    private AlertDialog.Builder builder;
    private Handler handler = new Handler();
    Gson gson = new Gson();

    private void confirmParentDialog(String email) {
        builder = new AlertDialog.Builder(this, R.style.DialogTheme);
        builder.setCancelable(true);
        builder.setTitle("Add Parent");
        builder.setMessage("Is " + email + " your parent?");
    }

    private void dialog(String args) {
        confirmParentDialog(args);
        builder.setPositiveButton("Confirm",
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // Add as parent
                    }
                });
        builder.setNegativeButton("Deny", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
            }
        });
        AlertDialog dialog = builder.create();
        dialog.show();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        teamsRecView = findViewById(R.id.teamsRecView);

        adapter.setTeamIds(Database.getCurrentAcc().getTeamIds());
        teamsRecView.setAdapter(adapter);
        teamsRecView.setLayoutManager(new LinearLayoutManager(this));

        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(simpleCallback);
        itemTouchHelper.attachToRecyclerView(teamsRecView);

        checkTeams();

        if (!Database.currentAcc.getMessages().isEmpty()) {
            for (String message: Database.currentAcc.getMessages()) {
                String[] parts = message.split("\\s+");
                if (parts[0].equals("parent")) {
                    confirmParentDialog(parts[1]);
                }
            }
        }

        addFab = findViewById(R.id.addFab);
        profileFab = findViewById(R.id.profileFab);

        addFab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.i("Database", Database.getCurrentAcc().getType());
                if (Database.getCurrentAcc().getType().equals("Coach")) {
                    startActivity(new Intent(MainActivity.this, AddTeamActivity.class));
                } else if (Database.getCurrentAcc().getType().equals("Player")) {
                    startActivity(new Intent(MainActivity.this, JoinTeamActivity.class));
                } else {
                    startActivity(new Intent(MainActivity.this, JoinTeamActivity.class));
                }
            }
        });
        profileFab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                PopupMenu popup = new PopupMenu(MainActivity.this, v);
                popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                    @Override
                    public boolean onMenuItemClick(MenuItem item) {
                        if (item.getItemId() == R.id.profile) {
                            startActivity(new Intent(MainActivity.this, UserSettingsActivity.class));
                        } else if (item.getItemId() == R.id.logout) {
                            Database.logout();
                            Database.anonymousLogin();
                            Database.clearCurrentAcc();
                            startActivity(new Intent(MainActivity.this, HomePageActivity.class));
                            finish();
                        }
                        return false;
                    }
                });
                MenuInflater inflater = popup.getMenuInflater();
                inflater.inflate(R.menu.profile, popup.getMenu());
                popup.show();
            }
        });
        handler.post(runnable);
    }

    ItemTouchHelper.SimpleCallback simpleCallback = new ItemTouchHelper.SimpleCallback(ItemTouchHelper.UP | ItemTouchHelper.DOWN | ItemTouchHelper.START | ItemTouchHelper.END, 0) {
        @Override
        public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
            int fromPosition = viewHolder.getAdapterPosition();
            int toPosition = target.getAdapterPosition();
            Collections.swap(adapter.getTeamIds(), fromPosition, toPosition);
            adapter.notifyItemMoved(fromPosition, toPosition);
            return false;
        };

        @Override
        public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {

        }
    };

    private final Runnable runnable = new Runnable() {
        @Override
        public void run() {
            checkTeams();
            handler.postDelayed(runnable, 100);
        }
    };

    @Override
    protected void onResume() {
        super.onResume();
        adapter.setTeamIds(Database.getCurrentAcc().getTeamIds());
        checkTeams();
    }

    public void addTeam(Team team) {
        ArrayList<Team> teams = Database.getTeams();
        teams.add(team);
        Database.setTeams(teams);

        Account account = Database.getCurrentAcc();
        List<String> teamIds = account.getTeamIds();
        teamIds.add(team.getId());
        account.setTeamIds(teamIds);

        Document queryFilter = new Document().append("email", account.getEmail());

        Log.i("Database", account.getTeamIds().toString());
        Database.accountCollection.findOne(queryFilter).getAsync(result -> {
            if (result.isSuccess()) {
                Document accountData = result.get();
                Document updatedDoc = new Document("_id", accountData.get("_id"))
                        .append("userId", accountData.get("userId"))
                        .append("email", accountData.get("email"))
                        .append("name", accountData.get("name"))
                        .append("type", accountData.get("type"))
                        .append("teamids", account.getTeamIds());
                Database.accountCollection.updateOne(queryFilter, updatedDoc).getAsync(result1 -> {
                    if (result1.isSuccess()) {
                        Log.i("Database", "Updated the team ids of the account");
                    } else {
                        Log.e("Database", "Error updating the teamids, " + result1.getError().toString());
                    }
                });
            }
        });

        Document teamDocument = new Document("_id", new ObjectId(team.getId()))
                .append("joincode", team.getJoinCode())
                .append("name", team.getName())
                .append("sport", team.getSport())
                .append("coach", team.getCoach())
                .append("age", team.getAge())
                .append("gender", team.getGender())
                .append("post", team.isPostAnnouncements())
                .append("coaches", team.getCoaches())
                .append("players", team.getPlayers())
                .append("parents", new ArrayList<String>())
                .append("announcements", team.getAnnouncements())
                .append("events", team.getEvents());
        Database.teamCollection.insertOne(teamDocument).getAsync(result -> {
            if (result.isSuccess()) {
                Log.i("Database", "Team successfully inserted into database.");
            } else {
                Log.e("Database", "Error inserting the team, " + result.getError().toString());
            }
        });
    }

    public void checkTeams() {
        RelativeLayout notFoundGroup = findViewById(R.id.notFoundGroup);
        RecyclerView teamsRecView = findViewById(R.id.teamsRecView);
        notFoundGroup.clearFocus();
        teamsRecView.clearFocus();
        if (Database.getCurrentAcc() != null) {
            if (Database.getCurrentAcc().getTeamIds().isEmpty()) {
                notFoundGroup.setVisibility(View.VISIBLE);
            } else {
                notFoundGroup.setVisibility(View.GONE);
            }
        }
    }

    @SuppressLint("MissingSuperCall")
    @Override
    public void onBackPressed() {
    }
}
