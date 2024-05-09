package com.example.teamsync.activities;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.splashscreen.SplashScreen;

import com.example.teamsync.Database;
import com.example.teamsync.Helpers;
import com.example.teamsync.fragments.eventsFragment;
import com.example.teamsync.models.Team;

@SuppressLint("CustomSplashScreen")
public class SplashScreenActivity extends AppCompatActivity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Bundle data = getIntent().getExtras();
        if (Database.getCurrentAcc() != null) {
            if (data != null) {

                if (data.getString("type").equals("main")) {
                    Intent mainIntent = new Intent(this, MainActivity.class);
                    startActivity(mainIntent);
                    finish();
                }

                String teamId = data.getString("team");
                if (data.getString("type").equals("announcement")) {
                    Helpers.updateWholeTeam(this, teamId);
                    Database.getCurrentAcc().setActiveTeam(teamId);
                    Intent mainIntent = new Intent(this, MainActivity.class);
                    mainIntent.setFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                    startActivity(mainIntent);

                    Intent teamIntent = new Intent(this, TeamActivity.class);
                    teamIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(teamIntent);
                    finish();
                } else if (data.getString("type").equals("event")) {
                    Helpers.updateWholeTeam(this, teamId);
                    Intent mainIntent = new Intent(this, MainActivity.class);
                    mainIntent.setFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                    startActivity(mainIntent);

                    Intent teamIntent = new Intent(this, TeamActivity.class);
                    teamIntent.putExtra("fragment", "events");
                    teamIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(teamIntent);

                    finish();
                }
            }
        } else {
            SplashScreen.installSplashScreen(this);
            Intent mainIntent = new Intent(this, HomePageActivity.class);
            if (getIntent().getExtras() != null) {
                if (data.getString("type").equals("announcement")) {
                    mainIntent.putExtra("type", "announcements");
                    mainIntent.putExtra("team", data.getString("team"));
                    startActivity(mainIntent);
                    finish();
                } else if (data.getString("type").equals("event")) {
                    mainIntent.putExtra("type", "events");
                    mainIntent.putExtra("team", data.getString("team"));
                    startActivity(mainIntent);
                    finish();
                }
            } else {
                startActivity(mainIntent);
                finish();
            }
        }
    }
}
