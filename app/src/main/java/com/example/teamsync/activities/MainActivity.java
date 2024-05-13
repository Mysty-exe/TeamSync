package com.example.teamsync.activities;

import android.annotation.SuppressLint;
import android.app.ActivityOptions;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.MenuInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.teamsync.Database;
import com.example.teamsync.Helpers;
import com.example.teamsync.R;
import com.example.teamsync.adapters.TeamsRecViewAdapter;
import com.example.teamsync.models.Account;
import com.example.teamsync.models.Team;
import com.google.android.gms.tasks.Task;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.messaging.FirebaseMessaging;

import org.bson.Document;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import io.realm.mongodb.RealmResultTask;
import io.realm.mongodb.mongo.iterable.MongoCursor;

public class MainActivity extends AppCompatActivity {

    private final TeamsRecViewAdapter adapter = new TeamsRecViewAdapter(this);
    private final Handler handler = new Handler();
    private AlertDialog.Builder builder;
    private SwipeRefreshLayout swipeRefreshLayout;
    private TextInputEditText searchResults;
    private ImageView profileImg;

    /*
        Sets text in dialog message

        Args:
            email (String)
        Returns:
            (void)
    */

    private void confirmParentDialog(String email) {
//        Dialog popup that asks if an email is your parents
        builder = new AlertDialog.Builder(this, R.style.DialogTheme);
        builder.setCancelable(true);
        builder.setTitle("Add Parent");
        builder.setMessage("Is " + email + " your parent?");
    }

    /*
        Creates a dialog message

        Args:
            args (String)
        Returns:
            (void)
    */

    private void dialog(String args) {
        confirmParentDialog(args);
        builder.setPositiveButton("Confirm", // Listener to see if the "positive" button is pressed
                (dialog, which) -> {
//                        Document filter that filters through accounts with the email
                    Document queryFilter = new Document("email", args);
                    Database.accountCollection.findOne(queryFilter).getAsync(result -> {
                        if (result.isSuccess()) {
                            Document accountData = result.get(); // Sets accountData to the result of the function
                            Account account = Database.setAccountFromDatabase(accountData);
                            account.setTeamIds(Database.currentAcc.getTeamIds());
                            List<String> children = account.getChildren();
                            children.add(Database.currentAcc.getUserId());
                            account.setChildren(children);
                            Database.updateAccount(account);

                            for (Team t: Database.teams) {
                                ArrayList<String> parents = t.getParents();
                                parents.add(account.getUserId());
                                t.setParents(parents);
                                Database.updateTeam(t);
                            }
                        }
                    });
                });
        builder.setNegativeButton("Deny", (dialog, which) -> { // Listener to see if the "negative" button is pressed
        });
        AlertDialog dialog = builder.create();
        dialog.show();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Log.d("Database", "OnCreate");
        Database.updateTeams(Database.getCurrentAcc());

//        Sets object views by their ids
        RecyclerView teamsRecView = findViewById(R.id.teamsRecView);
        FloatingActionButton addFab = findViewById(R.id.addFab);
        profileImg = findViewById(R.id.profileFab);
        swipeRefreshLayout = findViewById(R.id.swipeRefresh);
        searchResults = findViewById(R.id.searchResults);

//        Sets adapter for the teams
        adapter.setTeamIds(getResults(searchResults.getText().toString()));
        teamsRecView.setAdapter(adapter);
        teamsRecView.setLayoutManager(new LinearLayoutManager(this));

//        Allows for the teams to be rearranged
        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(simpleCallback);
        itemTouchHelper.attachToRecyclerView(teamsRecView);

        searchWatcher();
        checkTeams();
        checkMessages();

        Helpers.getCurrentProfilePicStorageRef(Database.getCurrentAcc().getUserId()).getDownloadUrl()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Uri uri = task.getResult();
                        Helpers.setProfilePic(this, uri, profileImg);
                    }
                });

//        Listener to see if the add button has been pressed
        addFab.setOnClickListener(v -> addTeamListener());

//        Listener to see if the profile button has been pressed
        profileImg.setOnClickListener(this::profileListener);
        swipeRefreshLayout.setOnRefreshListener(this::refreshLayout);

        handler.post(runnable);
    }

//    Allows for team cards to be dragged around
    ItemTouchHelper.SimpleCallback simpleCallback = new ItemTouchHelper.SimpleCallback(ItemTouchHelper.UP | ItemTouchHelper.DOWN | ItemTouchHelper.START | ItemTouchHelper.END, 0) {
        @Override
        public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
            int fromPosition = viewHolder.getAdapterPosition();
            int toPosition = target.getAdapterPosition();
            Collections.swap(adapter.getTeamIds(), fromPosition, toPosition);
            adapter.notifyItemMoved(fromPosition, toPosition);
            return false;
        }

        @Override
        public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
        }
    };

    @Override
    protected void onResume() {
        super.onResume();
        adapter.setTeamIds(getResults(searchResults.getText().toString())); // Resets team ids in case something changed
        checkTeams();
    }

    @SuppressLint("MissingSuperCall")
    @Override
    public void onBackPressed () {
    }

    /*
        Checks for when the search bar has been used

        Returns:
            (void)
    */

    private void searchWatcher() {
        searchResults.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                adapter.setTeamIds(getResults(s.toString()));
            }
        });
    }

    /*
        Async function that checks every 0.1 seconds if a team has been added

        Returns:
            (void)
    */

    private final Runnable runnable = new Runnable() {
        @Override
        public void run() {
            checkTeams(); // Runs this function every 0.1 second
            handler.postDelayed(runnable, 100);
        }
    };

    /*
        Gets list of teams based on the search bar

        Args:
            search (String)
        Returns:
            (ArrayList<String>)
    */

    private ArrayList<String> getResults(String search) {
        if (search.isEmpty()) {
            return (ArrayList<String>) Database.getCurrentAcc().getTeamIds();
        }
        ArrayList<Team> searchTeams = Team.searchTeams(Database.getTeams(), search);
        return Team.getTeamIds(searchTeams);
    }

    /*
        Adds the team to the adapter and database

        Args:
            team (Team)
        Returns:
            (void)
    */

    public void addTeam(Team team) {
        // Gets the list of teams from the database
        ArrayList<Team> teams = Database.getTeams();
        teams.add(team); // Adds the team from the arguments
        Database.setTeams(teams);

        // Adds the team id into the list of teamids of the account
        Account account = Database.getCurrentAcc();
        List<String> teamIds = account.getTeamIds();
        teamIds.add(team.getId());
        account.setTeamIds(teamIds);

//        Document Filter that filters out all the accounts based on their email
        Document queryFilter = new Document().append("email", account.getEmail());
        Database.accountCollection.findOne(queryFilter).getAsync(result -> {
            if (result.isSuccess()) {
                Document accountData = result.get(); // sets accountData to result of the function

                if (accountData != null) {
                    Document updatedDoc = new Document("_id", accountData.get("_id"))
                            .append("userId", accountData.get("userId"))
                            .append("fcmToken", accountData.get("fcmToken"))
                            .append("email", accountData.get("email"))
                            .append("name", accountData.get("name"))
                            .append("type", accountData.get("type"))
                            .append("teamids", account.getTeamIds())
                            .append("messages", accountData.get("messages"))
                            .append("children", accountData.get("children"));

                    Database.accountCollection.updateOne(queryFilter, updatedDoc).getAsync(result1 -> {
                        if (result1.isSuccess()) {
                            Log.i("Database", "Updated the team ids of the account");
                        } else {
                            Log.e("Database", "Error updating the teamids of the account, " + result1.getError().toString());
                        }
                    });
                } else {
                    Log.e("Database", "Couldn't find the current user's account in the collection");
                }
            }
        });

        Document teamDocument = Database.getDocumentFromTeam(team); // Gets document from team object
        Database.teamCollection.insertOne(teamDocument).getAsync(result -> { // Inserts team document into team collection
            if (result.isSuccess()) {
                Log.i("Database", "Team successfully inserted into database.");
            } else {
                Log.e("Database", "Error inserting the team, " + result.getError().toString());
            }
        });
    }

    /*
        Switches to new activity based on which account type the user is

        Returns:
            (void)
    */

    private void addTeamListener() {
        switch (Database.getCurrentAcc().getType()) { // Checks what type of account it is
            case "Coach":
                startActivity(new Intent(MainActivity.this, AddTeamActivity.class));
                break;
            case "Player":
                startActivity(new Intent(MainActivity.this, JoinTeamActivity.class));
                break;
            case "Parent":
                startActivity(new Intent(MainActivity.this, JoinChildsTeamActivity.class));
                break;
        }
    }

    /*
        Opens up popupmenu

        Args:
            v (View Object)
        Returns:
            (void)
    */

    private void profileListener(View v) {
        PopupMenu popup = new PopupMenu(MainActivity.this, v); // Opens up a little popup menu
        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.profile) { // Checks if the profile item has been pressed
//                    Switches activity from MainActivity to UserSettingsActivity
                Bundle bundle = ActivityOptions.makeSceneTransitionAnimation(this).toBundle();
                startActivity(new Intent(MainActivity.this, UserSettingsActivity.class), bundle);
            } else if (item.getItemId() == R.id.logout) {
                FirebaseMessaging.getInstance().deleteToken();
                Database.logoutFragment(); // Logouts of current account
//                    Switches activity from MainActivity to HomePage
                startActivity(new Intent(MainActivity.this, HomePageActivity.class));
                finish();
            }
            return false;
        });
        MenuInflater inflater = popup.getMenuInflater();
        inflater.inflate(R.menu.profile, popup.getMenu());
        popup.show();
    };

    /*
        Refreshes layout with teams straight from the database

        Returns:
            (void)
    */

    private void refreshLayout() {
        new Handler(Looper.getMainLooper()).post(() -> {
            Account account = Database.getAccount(Database.getCurrentAcc().getUserId());
            ArrayList<Team> teams = new ArrayList<>();

            Helpers.getCurrentProfilePicStorageRef(Database.getCurrentAcc().getUserId()).getDownloadUrl()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Uri uri = task.getResult();
                            Helpers.setProfilePic(this, uri, profileImg);
                        }
                    });

            RealmResultTask<MongoCursor<Document>> iterator = Database.teamCollection.find(new Document()).iterator();
            iterator.getAsync(result1 -> {
                if (result1.isSuccess()) {
                    MongoCursor<Document> results = result1.get(); // Next team document
                    while (results.hasNext()) {
                        Document teamData = results.next();
                        if (account.getTeamIds().contains(teamData.getObjectId("_id").toString())) {
                            Team team = Database.setTeamFromDatabase(teamData);
                            teams.add(team); // Adds team to the team list
                            Database.setTeams(teams);
                        }
                    }

                    Database.setCurrentAcc(account);
                    checkMessages();
                    adapter.setTeamIds(getResults(searchResults.getText().toString()));
                    swipeRefreshLayout.setRefreshing(false);
                } else {
                    Log.e("Database", "Error trying to loop through teams collection, " + result1.getError().toString());
                }
            });
        });
    }

    /*
        Checks if the teams is empty or not

        Returns:
            (void)
    */

    private void checkTeams () {
        // Sets the "not found" group visible or not based on if there are any teams the account is in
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

    /*
        Checks if the user has any messages

        Returns:
            (void)
    */

    private void checkMessages() {
        //        Checks if the account has any messages
        if (!Database.currentAcc.getMessages().isEmpty()) {
            for (String email : Database.currentAcc.getMessages()) {
                dialog(email);
            }
            Database.currentAcc.setMessages(new ArrayList<>());
            Database.updateAccount(Database.currentAcc);
        }
    }
}
