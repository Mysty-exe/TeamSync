package com.example.teamsync.activities;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import com.example.teamsync.Database;
import com.example.teamsync.R;
import com.example.teamsync.models.Account;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import org.bson.Document;
import org.bson.types.ObjectId;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Pattern;

public class JoinChildsTeamActivity extends AppCompatActivity {

    TextInputLayout emailInput;
    TextInputEditText emailInputTxt;
    MaterialButton joinTeamBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_join_childs_team);

        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);
        int width = dm.widthPixels;
        int height = dm.heightPixels;
        getWindow().setLayout((int)(width * 0.9), (int)(height * 0.4));

        emailInput = findViewById(R.id.emailInput);
        emailInputTxt = findViewById(R.id.emailInputTxt);
        joinTeamBtn = findViewById(R.id.joinTeamBtn);

        joinTeamBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AtomicBoolean error = new AtomicBoolean(false);
                if (emailInputTxt.getText().toString().isEmpty() || !validEmail(emailInputTxt.getText().toString())) {
                    emailInput.setError("Invalid Email");
                    error.set(true);
                } else {
                    emailInput.setError(null);
                }

                if (error.get()) {
                    return;
                }

                Document queryFilter = new Document("email", emailInputTxt.getText().toString());
                Database.accountCollection.findOne(queryFilter).getAsync(result -> {
                    if (result.isSuccess()) {
                        Document accountData = result.get();
                        if (accountData == null) {
                            emailInput.setError("Couldn't find an account with this email.");
                            error.set(true);
                        } else if (!accountData.getString("type").equals("Player")) {
                            emailInput.setError("Couldn't find an account with this email.");
                            error.set(true);
                        } else {
                            ArrayList<String> messages = accountData.get("teamids", new ArrayList<>());
                            if (!messages.contains("parent" + Database.currentAcc.getEmail())) {
                                messages.add("parent" + Database.currentAcc.getEmail());
                                Document updatedAccount = new Document("_id", accountData.getObjectId("userId"))
                                        .append("userId", accountData.getObjectId("userId"))
                                        .append("email", accountData.getString("email"))
                                        .append("name", accountData.getString("name"))
                                        .append("type", accountData.getString("type"))
                                        .append("teamids", messages)
                                        .append("messages", accountData.get("messages", new ArrayList<>()));
                                Database.accountCollection.updateOne(queryFilter, updatedAccount).getAsync(result1 -> {
                                    if (result1.isSuccess()) {
                                        Log.i("Database", "Updated child account");
                                        Toast.makeText(JoinChildsTeamActivity.this, "Sent Request to Child", Toast.LENGTH_SHORT).show();
                                        finish();
                                    } else {
                                        Log.e("Database", "Error updating child's account, " + result1.getError().toString());
                                    }
                                });
                            }
                        }
                    }
                });
            }
        });
    }

    private boolean validEmail(String email) {
        String regex = "^[a-zA-Z0-9_+&*-]+(?:\\."+
                "[a-zA-Z0-9_+&*-]+)*@" +
                "(?:[a-zA-Z0-9-]+\\.)+[a-z" +
                "A-Z]{2,7}$";

        Pattern pattern = Pattern.compile(regex);
        if (email == null) {
            return false;
        }
        return pattern.matcher(email).matches();
    }
}