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
    MaterialButton delAccBtn, setChangesBtn;
    Gson gson = new Gson();
    private AlertDialog.Builder builder;

    private void confirmDialog() {
        builder = new AlertDialog.Builder(this, R.style.DialogTheme);
        builder.setCancelable(true);
        builder.setTitle("Delete Account");
        builder.setMessage("Are you sure you want to delete this account?");
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_usersettings);

        nameInput = findViewById(R.id.nameInput);
        nameInputTxt = findViewById(R.id.nameInputTxt);
        delAccBtn = findViewById(R.id.delAccBtn);
        setChangesBtn = findViewById(R.id.saveChangesBtn);
        Account account = Database.getCurrentAcc();

        nameInputTxt.setText(account.getFullName());

        nameInputTxt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (!account.getFullName().equals(nameInputTxt.getText().toString().trim())) {
                    setChangesBtn.setVisibility(View.VISIBLE);
                } else {
                    setChangesBtn.setVisibility(View.GONE);
                }
            }
        });

        delAccBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmDialog();
                builder.setPositiveButton("Confirm",
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                deleteUser();
                                Toast.makeText(UserSettingsActivity.this, "Account Deleted", Toast.LENGTH_SHORT).show();
                            }
                        });
                builder.setNegativeButton(android.R.string.cancel, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                    }
                });
                AlertDialog dialog = builder.create();
                dialog.show();
            }
        });

        setChangesBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Boolean error = false;
                if (nameInputTxt.getText().toString().isEmpty() || !validName(nameInputTxt.getText().toString().trim())) {
                    nameInputTxt.setError("Invalid Name");
                    error = true;
                } else {
                    nameInputTxt.setError(null);
                }

                if (error) {
                    return;
                }

                Database.currentAcc.setFullName(nameInputTxt.getText().toString().trim());
                Database.updateAccount(Database.getCurrentAcc());
                setChangesBtn.setVisibility(View.GONE);
            }
        });
    }

    private boolean validName(String name) {
        String regex = "^[ a-zA-Z]+$";

        Pattern pattern = Pattern.compile(regex);
        if (name == null) {
            return false;
        }
        return pattern.matcher(name).matches();
    }

    private void deleteUser() {
        Functions functionsManager = Database.app.getFunctions(Database.app.currentUser());
        ArrayList<String> args = new ArrayList<>();
        functionsManager.callFunctionAsync("deleteUser", args, String.class, result -> {
            if (result.isSuccess()) {
                Document queryFilter = new Document("email", Database.currentAcc.getEmail());
                Database.accountCollection.deleteOne(queryFilter).getAsync(result1 -> {
                    if (result1.isSuccess()) {
                        Log.i("Database", "User Deleted");
                        Database.anonymousLogin();
                        Database.clearCurrentAcc();
                        startActivity(new Intent(UserSettingsActivity.this, HomePageActivity.class));
                        finish();
                    }
                });
            } else {
                Log.e("Database", "Error deleting user, " + result.getError().toString());
            }
        });
    }
}