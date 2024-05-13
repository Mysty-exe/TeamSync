package com.example.teamsync.activities;

import static java.lang.String.valueOf;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.teamsync.Database;
import com.example.teamsync.Helpers;
import com.example.teamsync.models.Account;
import com.example.teamsync.R;
import com.example.teamsync.models.Team;
import com.google.android.material.button.MaterialButton;

import org.bson.Document;

import java.util.ArrayList;

import io.realm.mongodb.Credentials;
import io.realm.mongodb.RealmResultTask;
import io.realm.mongodb.mongo.iterable.MongoCursor;


public class HomePageActivity extends AppCompatActivity {

    private RelativeLayout loadingScreen, mainScreen;
    private Handler handler = new Handler();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_homepage);

//        Sets view objects by their ids
        loadingScreen = findViewById(R.id.loadingScreen);
        mainScreen = findViewById(R.id.mainScreen);
        MaterialButton signupBtn = findViewById(R.id.signupStartBtn);
        MaterialButton loginBtn = findViewById(R.id.loginStartBtn);

        loadingScreen.setVisibility(View.VISIBLE);
        mainScreen.setVisibility(View.GONE);

//        Checks if an account is already stored on the database
        if (Database.app.currentUser() != null) {
            setUpUser();
        }
        else {
            handler.post(runnable);
        }

//        Signup and Login Button Listeners
        signupBtn.setOnClickListener(v -> {
            // Switches activity from HomePage to Signup Activity
            Intent myIntent = new Intent(HomePageActivity.this, SignupActivity.class);
            startActivity(myIntent);
        });
        
        loginBtn.setOnClickListener(v -> {
            // Switches activity from HomePage to Login Activity
            Intent myIntent = new Intent(HomePageActivity.this, LoginActivity.class);
            startActivity(myIntent);
            finish();
        });
    }

    /*
        Sets up the user depending on if an account is in the device or not

        Returns:
            (void)
    */

    private void setUpUser() {

        Credentials.Provider provider = null;
//            Checks for the provider of the account
        try {
            provider = Database.app.currentUser().getIdentities().get(Database.app.currentUser().getIdentities().size() - 1).getProvider();
        } catch (Exception e) {
            Database.anonymousLogin();
        }
        if (provider != null) {
            if (!valueOf(provider).equals("ANONYMOUS")) { // Makes sure account is not an anonymous account
//                Creates a document to act as a filter to filter out all the other emails in the account collection
                Document queryFilter = new Document().append("email", Database.app.currentUser().getProfile().getEmail());
                Database.accountCollection.findOne(queryFilter).getAsync(result -> { // Searches for an account in the collection
                    if (result.isSuccess()) {
                        Log.i("Database", "Successfully found the account in the device");
                        Document accountData = result.get(); // Gets the document of the account
                        ArrayList<Team> teams = new ArrayList<>();

                        if (accountData != null) {
                            Account account = Database.setAccountFromDatabase(accountData);

//                            Iterator to loop through teams in the team collection
                            RealmResultTask<MongoCursor<Document>> iterator = Database.teamCollection.find(new Document()).iterator();
                            iterator.getAsync(result1 -> {
                                if (result1.isSuccess()) {
                                    MongoCursor<Document> results = result1.get(); // Next team document

                                    if (results != null) {
                                        while (results.hasNext()) {
                                            Document teamData = results.next();
//                                        Checks to see if the account is in the team
                                            if (account.getTeamIds().contains(teamData.getObjectId("_id").toString())) {
                                                Team team = Database.setTeamFromDatabase(teamData);
                                                teams.add(team); // Adds team to the team list
                                                Database.setTeams(teams);
                                            }
                                        }
                                    } else {
                                        Log.e("Database", "Error trying to loop through teams collection.");
                                    }

                                    Database.setCurrentAcc(account);
                                    Helpers.getFCMToken();

                                    String type = getIntent().getStringExtra("type");
                                    String teamId = getIntent().getStringExtra("team");
                                    if (type != null) {;
                                        Log.d("Database", "Here");
                                        Database.currentAcc.setActiveTeam(teamId);
                                        if (type.equals("announcements")) {
                                            Intent mainIntent = new Intent(this, MainActivity.class);
                                            mainIntent.setFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                                            startActivity(mainIntent);
                                            Intent teamIntent = new Intent(this, TeamActivity.class);
                                            mainIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                            startActivity(teamIntent);
                                            finish();
                                        } else if (type.equals("events")) {
                                            Helpers.updateWholeTeam(this, teamId);
                                            Intent mainIntent = new Intent(this, MainActivity.class);
                                            startActivity(mainIntent);
                                            Intent teamIntent = new Intent(this, TeamActivity.class);
                                            teamIntent.putExtra("fragment", "events");
                                            startActivity(teamIntent);

                                            finish();
                                        }
                                    } else {
                                        // Changes activity from HomePage to MainPage
                                        Intent i = new Intent(HomePageActivity.this, MainActivity.class);
                                        startActivity(i);
                                        finish(); // Closes this activity
                                    }
                                } else {
                                    Log.e("Database", "Error trying to loop through teams collection, " + result1.getError().toString());
                                }
                            });
                        } else {
                            Toast.makeText(this, "Error searching for your account", Toast.LENGTH_SHORT).show();
                            Log.e("Database", "Error searching for account in the account collection.");
                            Database.logout(); // Logs account out
                            Database.anonymousLogin();
                            // Set loading screen visibility to gone and make main screen visible
                            loadingScreen.setVisibility(View.GONE);
                            mainScreen.setVisibility(View.VISIBLE);
                        }
                    }
                });
            } else {
                loadingScreen.setVisibility(View.GONE);
                mainScreen.setVisibility(View.VISIBLE);
            }
        }
    }

    /*
        Asynchronous function that checks every 3 seconds if a user is in the account
        Args:
            event (Event)
        Returns:
            (void)
        */

    private final Runnable runnable = new Runnable() {

        @Override
        public void run() {
            if (Database.app.currentUser() != null) {
                setUpUser();
            } else {
                handler.postDelayed(runnable, 3000);
            }
        }
    };
}
