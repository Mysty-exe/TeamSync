package com.example.teamsync.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.sqlite.SQLiteCursor;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import android.util.Log;
import android.view.View;
import android.widget.Toast;

import com.example.teamsync.Database;
import com.example.teamsync.R;
import com.example.teamsync.models.Account;
import com.example.teamsync.models.Announcement;
import com.example.teamsync.models.Event;
import com.example.teamsync.models.Team;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.Gson;

import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import io.realm.Realm;
import io.realm.RealmQuery;
import io.realm.RealmResults;
import io.realm.mongodb.AppException;
import io.realm.mongodb.Credentials;
import io.realm.mongodb.RealmResultTask;
import io.realm.mongodb.User;
import io.realm.mongodb.mongo.MongoClient;
import io.realm.mongodb.mongo.MongoCollection;
import io.realm.mongodb.mongo.MongoDatabase;
import io.realm.mongodb.mongo.iterable.MongoCursor;
import io.realm.mongodb.sync.SyncConfiguration;


public class LoginActivity extends AppCompatActivity {

    Gson gson = new Gson();
    private TextInputLayout email, password;
    private TextInputEditText emailTxt, passwordTxt;
    private MaterialButton loginBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        email = findViewById(R.id.emailLoginInput);
        emailTxt = findViewById(R.id.emailLoginInputTxt);
        password = findViewById(R.id.passwordLoginInput);
        passwordTxt = findViewById(R.id.passwordLoginInputTxt);
        loginBtn = findViewById(R.id.loginBtn);

        loginBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Credentials emailPasswordCredentials = Credentials.emailPassword(emailTxt.getText().toString(), passwordTxt.getText().toString());
                AtomicReference<User> user = new AtomicReference<User>();
                Database.app.currentUser().linkCredentialsAsync(emailPasswordCredentials, result ->  {
                    if (result.isSuccess()) {
                        Toast.makeText(LoginActivity.this, "User Logged In", Toast.LENGTH_SHORT).show();
                        Log.i("Database", "Successfully authenticated using an email and password.");

                        user.set(Database.app.currentUser());

                        Log.d("Database", "Email: " + emailTxt.getText().toString());
                        Document queryFilter = new Document().append("email", emailTxt.getText().toString());
                        Database.accountCollection.findOne(queryFilter).getAsync(result2 -> {
                            if (result2.isSuccess()) {
                                Log.i("Database", "Successfully found the account");
                                Document accountData = result2.get();
                                Account account = new Account(accountData.getString("name"), accountData.getString("email"));
                                account.setType(accountData.getString("type"));
                                account.setUserId(accountData.getObjectId("userId").toString());
                                account.setId(accountData.getObjectId("_id").toString());
                                account.setTeamIds(accountData.get("teamids", new ArrayList<>()));
                                account.setMessages(accountData.get("messages", new ArrayList<>()));
                                Database.setCurrentAcc(account);
                                Intent i = new Intent(LoginActivity.this, MainActivity.class);
                                startActivity(i);
                                finish();
                            } else {
                                Log.e("Database", "Error looking for the account, " + result.getError().toString());
                            }
                        });
                    } else {
                        Log.e("Database", "Error while authenticating, " + result.getError().toString() + ", " + result.getError().getErrorIntValue());
                        if (result.getError().getErrorIntValue() == 4301) {

                            Database.app.loginAsync(emailPasswordCredentials, it -> {
                                if (it.isSuccess()) {
                                    Document queryFilter = new Document().append("email", emailTxt.getText().toString());
                                    Database.accountCollection.findOne(queryFilter).getAsync(result2 -> {
                                        if (result2.isSuccess()) {
                                            Log.i("Database", "Successfully found the account");
                                            Document accountData = result2.get();
                                            Account account = new Account(accountData.getString("name"), accountData.getString("email"));
                                            account.setUserId(accountData.getObjectId("userId").toString());
                                            account.setId(accountData.getObjectId("_id").toString());
                                            account.setTeamIds(accountData.get("teamids", new ArrayList<>()));
                                            account.setType(accountData.getString("type"));
                                            Database.setCurrentAcc(account);

                                            ArrayList<Team> teams = new ArrayList<>();
                                            RealmResultTask<MongoCursor<Document>> iterator = Database.teamCollection.find(new Document()).iterator();
                                            iterator.getAsync(result1 -> {
                                                if (result1.isSuccess()) {
                                                    MongoCursor<Document> results = result1.get();
                                                    while (results.hasNext()) {
                                                        Document document = results.next();
                                                        if (Database.currentAcc.getTeamIds().contains(document.getObjectId("_id").toString())) {
                                                            Team team = new Team(document.getString("name"), document.getString("sport"), document.getString("coach"), document.getString("age"), document.getString("gender"));
                                                            team.setId(document.getObjectId("_id").toString());
                                                            team.setJoinCode(document.getString("joincode"));
                                                            team.setPostAnnouncements(document.getBoolean("post", false));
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
                                                        Intent i = new Intent(LoginActivity.this, MainActivity.class);
                                                        startActivity(i);
                                                        finish();
                                                    }
                                                } else {
                                                    Log.e("Database", "Error, " + result1.getError().toString());
                                                }
                                            });

                                        }
                                    });
                                } else {
                                    Log.e("Database", "Error logging in...,  "+ it.getError().toString());
                                }
                            });
                        } else {
                            emailTxt.setError("Wrong Email or Password");
                            passwordTxt.setError("Wrong Email or Password");
                        }
                    }
                });
            }
        });
    };

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent i = new Intent(LoginActivity.this, HomePageActivity.class);
        startActivity(i);
        finish();
    }
}