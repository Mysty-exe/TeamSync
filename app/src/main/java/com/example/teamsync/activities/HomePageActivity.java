package com.example.teamsync.activities;

import static java.lang.String.valueOf;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.RelativeLayout;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.teamsync.Database;
import com.example.teamsync.models.Account;
import com.example.teamsync.R;
import com.example.teamsync.models.Announcement;
import com.example.teamsync.models.Event;
import com.example.teamsync.models.Team;
import com.google.android.material.button.MaterialButton;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.Map;

import io.realm.mongodb.Credentials;
import io.realm.mongodb.RealmResultTask;
import io.realm.mongodb.User;
import io.realm.mongodb.mongo.iterable.MongoCursor;


public class HomePageActivity extends AppCompatActivity {

    Gson gson = new Gson();
    private static ArrayList<Team> teams = new ArrayList<>();
    private static ArrayList<Account> accounts = new ArrayList<>();
    private static Account currentAcc;
    private RelativeLayout loadingScreen, mainScreen;
    private MaterialButton signupBtn, loginBtn;

    public static Account getPersonObj(String id) {
        for (Account a: accounts) {
            if (a.getId().equals(id)) {
                return a;
            }
        }
        return null;
    }

    public static ArrayList<Team> getTeams() {
        return teams;
    }

    public static void setTeams(ArrayList<Team> teams) {
        HomePageActivity.teams = teams;
    }

    public static Team getTeam(String id) {
        for (Team t: teams) {
            if (t.getId().equals(id)) {
                return t;
            }
        }
        return null;
    }

    public static ArrayList<Account> getAccounts() {
        return accounts;
    }

    public static Account getCurrentAcc() {
        return HomePageActivity.currentAcc;
    }

    public static void clearCurrentAcc() {
        HomePageActivity.currentAcc = null;
    }

    public static void deleteAccount(String id) {
        accounts.removeIf(a -> a.getId().equals(id));
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_homepage);

        loadingScreen = findViewById(R.id.loadingScreen);
        mainScreen = findViewById(R.id.mainScreen);
        signupBtn = findViewById(R.id.signupStartBtn);
        loginBtn = findViewById(R.id.loginStartBtn);

        loadingScreen.setVisibility(View.GONE);
        mainScreen.setVisibility(View.VISIBLE);

        if (Database.app.currentUser() != null) {
            Credentials.Provider provider = Database.app.currentUser().getIdentities().get(Database.app.currentUser().getIdentities().size() - 1).getProvider();
            if (!valueOf(provider).equals("ANONYMOUS")) {
                loadingScreen.setVisibility(View.VISIBLE);
                mainScreen.setVisibility(View.GONE);
                Log.d("Database", Database.app.currentUser().getId());
                Document queryFilter = new Document().append("email", Database.app.currentUser().getProfile().getEmail());
                Database.accountCollection.findOne(queryFilter).getAsync(result -> {
                    if (result.isSuccess()) {
                        Log.i("Database", "Successfully found the account");
                        Document accountData = result.get();
                        ArrayList<Team> teams = new ArrayList<>();

                        if (accountData != null) {
                            Account account = new Account(accountData.getString("name"), accountData.getString("email"));
                            account.setType(accountData.getString("type"));
                            account.setUserId(accountData.getObjectId("userId").toString());
                            account.setId(accountData.getObjectId("_id").toString());
                            account.setTeamIds(accountData.get("teamids", new ArrayList<>()));
                            Database.setCurrentAcc(account);

                            RealmResultTask<MongoCursor<Document>> iterator = Database.teamCollection.find(new Document()).iterator();
                            iterator.getAsync(result1 -> {
                                if (result1.isSuccess()) {
                                    MongoCursor<Document> results = result1.get();
                                    while (results.hasNext()) {
                                        Document document = results.next();
                                        if (account.getTeamIds().contains(document.getObjectId("_id").toString())) {
                                            Team team = new Team(document.getString("name"), document.getString("sport"), document.getString("coach"), document.getString("age"), document.getString("gender"));
                                            team.setJoinCode(document.getString("joincode"));
                                            team.setId(document.getObjectId("_id").toString());
                                            team.setPostAnnouncements(document.getBoolean("post"));
                                            team.setCoaches(document.get("coaches", new ArrayList<>()));
                                            team.setPlayers(document.get("players", new ArrayList<>()));
                                            ArrayList<Announcement> teamAnnouncements = new ArrayList<>();
                                            ArrayList<ArrayList> dataAnnouncements = document.get("announcements", new ArrayList<>());
                                            for (ArrayList a: dataAnnouncements) {
                                                teamAnnouncements.add(new Announcement(a.get(0).toString(), a.get(1).toString(), a.get(2).toString(), a.get(3).toString(), a.get(4).toString()));
                                            }
                                            team.setAnnouncements(teamAnnouncements, false);

                                            ArrayList<Event> teamEvents = new ArrayList<>();
                                            ArrayList<ArrayList> dataEvents = document.get("events", new ArrayList<>());
                                            for (ArrayList e: dataEvents) {
                                                teamEvents.add(new Event(e.get(0).toString(), e.get(1).toString(), e.get(2).toString(), e.get(3).toString(), e.get(4).toString(), e.get(5).toString()));
                                            }
                                            team.setEvents(teamEvents, false);

                                            teams.add(team);
                                            Database.setTeams(teams);
                                        }
                                    }
                                    Intent i = new Intent(HomePageActivity.this, MainActivity.class);
                                    startActivity(i);
                                    finish();
                                } else {
                                    Log.e("Database", "Error, " + result.getError().toString());
                                }
                            });
                        } else {
                            Database.logout();
                            Database.anonymousLogin();
                            loadingScreen.setVisibility(View.GONE);
                            mainScreen.setVisibility(View.VISIBLE);
                        }
                    }
                });
            }
        }

        signupBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent myIntent = new Intent(HomePageActivity.this, SignupActivity.class);
                startActivity(myIntent);
            }
        });
        
        loginBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent myIntent = new Intent(HomePageActivity.this, LoginActivity.class);
                startActivity(myIntent);
                finish();
            }
        });
    }
}
