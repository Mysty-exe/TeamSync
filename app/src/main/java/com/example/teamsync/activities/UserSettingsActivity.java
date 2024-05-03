package com.example.teamsync.activities;

import androidx.appcompat.app.AppCompatActivity;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import com.example.teamsync.Database;
import com.example.teamsync.Helpers;
import com.example.teamsync.R;
import com.example.teamsync.models.Account;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.Gson;

import org.bson.Document;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

import io.realm.mongodb.functions.Functions;

public class UserSettingsActivity extends AppCompatActivity {

    TextInputLayout nameInput;
    TextInputEditText nameInputTxt;
    MaterialButton setChangesBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_usersettings);

        // Set view objects by their ids
        nameInput = findViewById(R.id.nameInput);
        nameInputTxt = findViewById(R.id.nameInputTxt);
        setChangesBtn = findViewById(R.id.saveChangesBtn);
        Account account = Database.getCurrentAcc();
        nameInputTxt.setText(account.getFullName()); // Set text view by the account name

        // Listener to check if name input has changed
        nameInputTxt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (!account.getFullName().equals(nameInputTxt.getText().toString().trim())) { // Ensures that account name is valid
                    setChangesBtn.setVisibility(View.VISIBLE);
                } else {
                    setChangesBtn.setVisibility(View.GONE);
                }
            }
        });

        // Listeners to see if delete account or set changes buttons have been pressed
        setChangesBtn.setOnClickListener(v -> setChangesListener());
    }

    private void setChangesListener() {
        boolean error = false;
        // Ensures name is valid
        if (nameInputTxt.getText().toString().isEmpty() || !Helpers.validName(nameInputTxt.getText().toString().trim())) {
            nameInputTxt.setError("Invalid Name");
            error = true;
        } else {
            nameInputTxt.setError(null);
        }

        if (error) {
            return;
        }

        // Sets new name and updates account
        Database.currentAcc.setFullName(nameInputTxt.getText().toString().trim());
        Database.updateAccount(Database.getCurrentAcc());
        setChangesBtn.setVisibility(View.GONE);
    }

}