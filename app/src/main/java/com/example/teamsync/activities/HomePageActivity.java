package com.example.teamsync.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.teamsync.Database;
import com.example.teamsync.models.Account;
import com.example.teamsync.R;
import com.example.teamsync.models.Team;
import com.google.android.material.button.MaterialButton;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.util.ArrayList;


public class HomePageActivity extends AppCompatActivity {

    Gson gson = new Gson();
    SharedPreferences sharedPrefs;
    private static ArrayList<Team> teams = new ArrayList<>();
    private static ArrayList<Account> accounts = new ArrayList<>();
    private static Account currentAcc;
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

        sharedPrefs = getSharedPreferences("Data", MODE_PRIVATE);
        String accountJson = sharedPrefs.getString("Account", null);
//        String idJson = sharedPrefs.getString("Id", null);

//        if (accountJson != null) {
//            Account account = gson.fromJson(accountJson, Account.class);
//            Database.setCurrentAcc(account);
//            startActivity(new Intent(this, MainActivity.class));
//            finish();
//        }

        signupBtn = findViewById(R.id.signupStartBtn);
        loginBtn = findViewById(R.id.loginStartBtn);

        signupBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent myIntent = new Intent(HomePageActivity.this, SignupActivity.class);
                startActivity(myIntent);
                finish();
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
