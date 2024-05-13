package com.example.teamsync.activities;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import com.example.teamsync.Database;
import com.example.teamsync.Helpers;
import com.example.teamsync.R;
import com.example.teamsync.models.Account;
import com.github.dhaval2404.imagepicker.ImagePicker;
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

    ImageView avatarImg;
    TextInputLayout nameInput;
    TextInputEditText nameInputTxt;
    MaterialButton setChangesBtn;
    ActivityResultLauncher<Intent> imagePickerLauncher;
    Uri selectedImageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_usersettings);

        imagePickerLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        Intent data = result.getData();
                        if (data != null && data.getData() != null) {
                            selectedImageUri = data.getData();
                            Helpers.setProfilePic(this, selectedImageUri, avatarImg);
                            setChangesBtn.setVisibility(View.VISIBLE);
                        }
                    }
                });

        // Set view objects by their ids
        avatarImg = findViewById(R.id.avatarImg);
        nameInput = findViewById(R.id.nameInput);
        nameInputTxt = findViewById(R.id.nameInputTxt);
        setChangesBtn = findViewById(R.id.saveChangesBtn);
        Account account = Database.getCurrentAcc();

        Helpers.getCurrentProfilePicStorageRef(Database.getCurrentAcc().getUserId()).getDownloadUrl()
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                Uri uri = task.getResult();
                                Helpers.setProfilePic(this, uri, avatarImg);
                            }
                        });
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
                } else if (account.getFullName().equals(nameInputTxt.getText().toString().trim()) && selectedImageUri == null) {
                    setChangesBtn.setVisibility(View.GONE);
                }
            }
        });

        avatarImg.setOnClickListener(v -> {
            ImagePicker.with(this).cropSquare().compress(512).maxResultSize(512, 512)
                    .createIntent(intent -> {
                        imagePickerLauncher.launch(intent);
                        Toast.makeText(this, "Set Avatar Image", Toast.LENGTH_SHORT).show();
                        return null;
                    });
        });

        // Listeners to see if delete account or set changes buttons have been pressed
        setChangesBtn.setOnClickListener(v -> setChangesListener());
    }

    /*
        Sets the changes that have been made to the account and updates it on the database

        Returns:
            (void)
    */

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
        if (selectedImageUri != null) {
            Helpers.getCurrentProfilePicStorageRef(Database.getCurrentAcc().getUserId()).putFile(selectedImageUri)
                    .addOnCompleteListener(task -> {
                    });
        }
        Database.updateAccount(Database.getCurrentAcc());
        setChangesBtn.setVisibility(View.GONE);
    }

}