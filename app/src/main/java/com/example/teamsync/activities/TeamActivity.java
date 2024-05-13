package com.example.teamsync.activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import android.app.ActivityOptions;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.PopupMenu;

import com.example.teamsync.Database;
import com.example.teamsync.Helpers;
import com.example.teamsync.R;
import com.example.teamsync.fragments.eventsFragment;
import com.example.teamsync.fragments.homeFragment;
import com.example.teamsync.fragments.settingsFragment;
import com.example.teamsync.fragments.teamFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.gson.Gson;

public class TeamActivity extends AppCompatActivity {
    FragmentManager fragmentManager = getSupportFragmentManager();
    BottomNavigationView menu;
    ImageView profileImg;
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
        profileImg = findViewById(R.id.profileFab); // Set profile view object based on id

        String fragment = getIntent().getStringExtra("fragment");
        if (fragment != null) {
            if (fragment.equals("events")) {
                menu.setSelectedItemId(R.id.events);
                commenceNavigation(R.id.events);
            }
        } else if (savedInstanceState != null) {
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

        Helpers.getCurrentProfilePicStorageRef(Database.getCurrentAcc().getUserId()).getDownloadUrl()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Uri uri = task.getResult();
                        Helpers.setProfilePic(this, uri, profileImg);
                    }
                });


        // Listener that checks if the profile button has been pressed
        profileImg.setOnClickListener(this::profileListener);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        fragmentManager.putFragment(outState, "Fragment", currentFragment);
    }

    @Override
    protected void onResume() {
        super.onResume();
        Helpers.getCurrentProfilePicStorageRef(Database.getCurrentAcc().getUserId()).getDownloadUrl()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Uri uri = task.getResult();
                        Helpers.setProfilePic(this, uri, profileImg);
                    }
                });
    }

    /*
        Calls function based on which tab in bottom navigation view is pressed

        Args:
            item (Integer)
        Returns:
            (void)
    */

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

    /*
        Opens up popup menu when profile button is pressed

        Args:
            v (View Object)
        Returns:
            (void)
    */

    private void profileListener(View v) {
        PopupMenu popup = new PopupMenu(TeamActivity.this, v); // Opens up a popup menu
        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.profile) { // Checks if profile button has been pressed
                Bundle bundle = ActivityOptions.makeSceneTransitionAnimation(this).toBundle();
                startActivity(new Intent(TeamActivity.this, UserSettingsActivity.class), bundle);
            } else if (item.getItemId() == R.id.logout) {
                FirebaseMessaging.getInstance().deleteToken();
                Database.logoutFragment(); // Logout of account
                // Switch Activity from Team Activity to Home Page Activity
                startActivity(new Intent(TeamActivity.this, HomePageActivity.class));
                finish();
            }
            return false;
        });
        MenuInflater inflater = popup.getMenuInflater();
        inflater.inflate(R.menu.profile, popup.getMenu());
        popup.show();
    }

    /*
        Switches current fragment with home fragment

        Returns:
            (void)
    */

    private void goHome() {
        Fragment homeFragment = new homeFragment();
        currentFragment = homeFragment;
        replaceFragment(homeFragment);
    }

    /*
        Switches current fragment with events fragment

        Returns:
            (void)
    */

    private void goEvents() {
        Fragment eventsFragment = new eventsFragment();
        currentFragment = eventsFragment;
        replaceFragment(eventsFragment);
    }

    /*
        Switches current fragment with team fragment

        Returns:
            (void)
    */

    private void goTeam() {
        Fragment teamFragment = new teamFragment();
        currentFragment = teamFragment;
        replaceFragment(teamFragment);
    }

    /*
        Switches current fragment with settings fragment

        Returns:
            (void)
    */

    private void goSettings() {
        Fragment settingsFragment = new settingsFragment();
        currentFragment = settingsFragment;
        replaceFragment(settingsFragment);
    }

    /*
        Replaces current fragment based on arguments

        Args:
            fragment (Fragment Object)
        Returns:
            (void)
    */

    private void replaceFragment(Fragment fragment) {
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.mainFragment, fragment);
        fragmentTransaction.commit();
    }
}