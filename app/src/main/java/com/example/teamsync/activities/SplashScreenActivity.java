package com.example.teamsync.activities;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.splashscreen.SplashScreen;

@SuppressLint("CustomSplashScreen")
public class SplashScreenActivity extends AppCompatActivity {
    private final Handler handler = new Handler();
    private boolean keep = true;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SplashScreen splashScreen = SplashScreen.installSplashScreen(this);
        splashScreen.setKeepOnScreenCondition(new SplashScreen.KeepOnScreenCondition() { // Keeps splash screen on screen for a certain amount of time
            @Override
            public boolean shouldKeepOnScreen() {
                return keep;
            }
        });

        int DELAY = 2000; // Stays on for 2 seconds
        handler.postDelayed(runnable, DELAY);
    }

    private final Runnable runnable = new Runnable() {
        @Override
        public void run() {
            keep = false;
            // Switches activity to Home screen
            startActivity(new Intent(SplashScreenActivity.this, HomePageActivity.class));
            finish();
        }
    };
}
