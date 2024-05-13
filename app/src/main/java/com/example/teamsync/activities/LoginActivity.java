package com.example.teamsync.activities;

import android.annotation.SuppressLint;
import android.app.ActivityOptions;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.sqlite.SQLiteCursor;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import android.util.Log;
import android.view.View;
import android.widget.Toast;

import com.example.teamsync.Database;
import com.example.teamsync.Helpers;
import com.example.teamsync.R;
import com.example.teamsync.models.Account;
import com.example.teamsync.models.Announcement;
import com.example.teamsync.models.Event;
import com.example.teamsync.models.Team;
import com.github.leandroborgesferreira.loadingbutton.customViews.CircularProgressButton;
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

    CircularProgressButton loginBtn;
    private TextInputEditText emailTxt, passwordTxt;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        emailTxt = findViewById(R.id.emailLoginInputTxt);
        passwordTxt = findViewById(R.id.passwordLoginInputTxt);
        loginBtn = findViewById(R.id.loginBtn);

        loginBtn.setOnClickListener(v -> loginListener());
    };

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent i = new Intent(LoginActivity.this, HomePageActivity.class);
        startActivity(i);
        finish();
    }

    /*
        Logins to account with credentials provided

        Returns:
            (void)
    */

    @SuppressLint("SetTextI18n")
    private void loginListener() {

        if (emailTxt.getText().toString().isEmpty() || passwordTxt.getText().toString().isEmpty()) {
            return;
        }

        loginBtn.startAnimation();

        // Credentials entered by the user
        Credentials emailPasswordCredentials = Credentials.emailPassword(emailTxt.getText().toString(), passwordTxt.getText().toString());
        AtomicReference<User> user = new AtomicReference<User>();
        Database.app.currentUser().linkCredentialsAsync(emailPasswordCredentials, result ->  { // Links credentials
            if (result.isSuccess()) {
                Toast.makeText(LoginActivity.this, "User Logged In", Toast.LENGTH_SHORT).show();
                Log.i("Database", "Successfully authenticated user using an email and password.");

                user.set(Database.app.currentUser());

                // Filters through accounts in database using email
                Document queryFilter = new Document().append("email", emailTxt.getText().toString());
                Database.accountCollection.findOne(queryFilter).getAsync(result2 -> {
                    if (result2.isSuccess()) {
                        Log.i("Database", "Successfully found the account to link credentials with.");
                        Document accountData = result2.get(); // result of the function

                        if (accountData != null) {
                            // Sets up an account object
                            Account account = Database.setAccountFromDatabase(accountData);
                            Database.setCurrentAcc(account);
                            Helpers.getFCMToken();

                            // Switch from Login Activity to Main Activity
                            Intent i = new Intent(LoginActivity.this, MainActivity.class);
                            startActivity(i);
                            finish();
                        } else {
                            Log.e("Database", "Couldn't find the account in collection");
                            Intent i = new Intent(LoginActivity.this, HomePageActivity.class);
                            startActivity(i);
                            finish();
                        }

                    } else {
                        loginBtn.stopAnimation();
                        loginBtn.setText("Login");
                        Log.e("Database", "Error looking for the account to link credentials, " + result.getError().toString());
                    }
                });
            } else {
                Log.e("Database", "Error while authenticating, " + result.getError().toString() + ", " + result.getError().getErrorIntValue());
                if (result.getError().getErrorIntValue() == 4301) { // Checks if there was an error linking credentials

                    Database.app.loginAsync(emailPasswordCredentials, it -> { // Logins using credentials
                        if (it.isSuccess()) {
                            // Filters through accounts in collection using the email
                            Document queryFilter = new Document().append("email", emailTxt.getText().toString());
                            Database.accountCollection.findOne(queryFilter).getAsync(result2 -> {
                                if (result2.isSuccess()) {
                                    Log.i("Database", "Successfully found the account to login with.");
                                    Document accountData = result2.get(); // sets to function result

                                    if (accountData != null) {
                                        Account account = Database.setAccountFromDatabase(accountData); // Gets account object from document
                                        Database.setCurrentAcc(account);
                                        Helpers.getFCMToken();

                                        // Loops through teams in team collections
                                        ArrayList<Team> teams = new ArrayList<>();
                                        RealmResultTask<MongoCursor<Document>> iterator = Database.teamCollection.find(new Document()).iterator();
                                        iterator.getAsync(result1 -> {
                                            if (result1.isSuccess()) {
                                                MongoCursor<Document> results = result1.get();

                                                if (results != null) {
                                                    while (results.hasNext()) {
                                                        Document teamDocument = results.next();
                                                        if (Database.currentAcc.getTeamIds().contains(teamDocument.getObjectId("_id").toString())) {
                                                            // Gets team object from Document and adds it to list of teams
                                                            Team team = Database.setTeamFromDatabase(teamDocument);
                                                            teams.add(team);
                                                            Database.setTeams(teams);
                                                        }
                                                        // Goes from Login Activity to Main Activity
                                                        Intent i = new Intent(LoginActivity.this, MainActivity.class);
                                                        Bundle bundle = ActivityOptions.makeSceneTransitionAnimation(this).toBundle();
                                                        startActivity(i, bundle);
                                                        finish();
                                                    }
                                                } else {
                                                    Log.e("Database", "Error looping through teams in collection");
                                                }
                                            } else {
                                                Log.e("Database", "Error looping through teams in collection, " + result1.getError().toString());
                                                loginBtn.revertAnimation();
                                                loginBtn.setText("Login");
                                            }
                                        });
                                    } else {
                                        Toast.makeText(this, "Couldn't find your account", Toast.LENGTH_SHORT).show();
                                        Log.e("Database", "Error trying to find your account.");
                                        Intent i = new Intent(LoginActivity.this, HomePageActivity.class);
                                        Bundle bundle = ActivityOptions.makeSceneTransitionAnimation(this).toBundle();
                                        startActivity(i, bundle);
                                        finish();
                                    }
                                }
                            });
                        } else {
                            Log.e("Database", "Error logging in to account,  "+ it.getError().toString());
                            loginBtn.revertAnimation();
                            loginBtn.setText("Login");
                        }
                    });
                } else {
                    emailTxt.setError("Wrong Email or Password");
                    passwordTxt.setError("Wrong Email or Password");
                    loginBtn.revertAnimation();
                    loginBtn.setText("Login");
                }
            }
        });
    }
}