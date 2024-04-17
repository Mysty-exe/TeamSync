package com.example.teamsync.activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.PopupMenu;

import com.example.teamsync.Database;
import com.example.teamsync.R;
import com.example.teamsync.fragments.eventsFragment;
import com.example.teamsync.fragments.homeFragment;
import com.example.teamsync.fragments.settingsFragment;
import com.example.teamsync.fragments.teamFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.gson.Gson;

public class TeamActivity extends AppCompatActivity {
    FragmentManager fragmentManager = getSupportFragmentManager();
    BottomNavigationView menu;
    FloatingActionButton profileFab;
    Fragment currentFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_team);

        // Get bottom navigation menu based on type of account
        menu = findViewById(R.id.bottom_navigation);
        if (Database.currentAcc.getType().equals("Coach")) {
            menu.inflateMenu(R.menu.bottom_navigation_menu_coach);
        } else {
            menu.inflateMenu(R.menu.bottom_navigation_menu_rest);
        }
        profileFab = findViewById(R.id.profileFab); // Set profile view object based on id

        // Check if there was a fragment saved and switches to it if there is
        if (savedInstanceState != null) {
            currentFragment = fragmentManager.getFragment(savedInstanceState, "Fragment");
            replaceFragment(currentFragment);
        } else { // Switches to the fragment based on the selected item in bottom navigation view
            commenceNavigation(menu.getSelectedItemId());
        }

        // Listens for menu item clicks
        menu.setOnItemSelectedListener(item -> {
            commenceNavigation(item.getItemId());
            return true;
        });

        // Listener that checks if the profile button has been pressed
        profileFab.setOnClickListener(this::profileListener);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        fragmentManager.putFragment(outState, "Fragment", currentFragment);
    }

    private void commenceNavigation(int item) {
        // Checks which menu button has been pressed
        if (item == R.id.home) {
            goHome();
        } else if (item == R.id.events) {
            goEvents();
        } else if (item == R.id.team) {
            goTeam();
        } else if (item == R.id.settings) {
            goSettings();
        }
    }

    private void profileListener(View v) {
        PopupMenu popup = new PopupMenu(TeamActivity.this, v); // Opens up a popup menu
        popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                if (item.getItemId() == R.id.profile) { // Checks if profile button has been pressed
                    startActivity(new Intent(TeamActivity.this, UserSettingsActivity.class));
                } else if (item.getItemId() == R.id.logout) {
                    Database.logout(); // Logout of account
                    Database.anonymousLogin(); // Anonymously login
                    Database.clearCurrentAcc();
                    // Switch Activity from Team Activity to Home Page Activity
                    startActivity(new Intent(TeamActivity.this, HomePageActivity.class));
                    finish();
                }
                return false;
            }
        });
        MenuInflater inflater = popup.getMenuInflater();
        inflater.inflate(R.menu.profile, popup.getMenu());
        popup.show();
    }

    private void goHome() {
        Fragment homeFragment = new homeFragment();
        currentFragment = homeFragment;
        replaceFragment(homeFragment);
    }

    private void goEvents() {
        Fragment eventsFragment = new eventsFragment();
        currentFragment = eventsFragment;
        replaceFragment(eventsFragment);
    }

    private void goTeam() {
        Fragment teamFragment = new teamFragment();
        currentFragment = teamFragment;
        replaceFragment(teamFragment);
    }

    private void goSettings() {
        Fragment settingsFragment = new settingsFragment();
        currentFragment = settingsFragment;
        replaceFragment(settingsFragment);
    }

    private void replaceFragment(Fragment fragment) {
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.mainFragment, fragment);
        fragmentTransaction.commit();
    }
}