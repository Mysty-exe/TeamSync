package com.example.teamsync.activities;

import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.teamsync.Database;
import com.example.teamsync.Helpers;
import com.example.teamsync.R;
import com.example.teamsync.models.Account;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import org.bson.Document;

import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

public class JoinChildsTeamActivity extends AppCompatActivity {

    TextInputLayout emailInput;
    TextInputEditText emailInputTxt;
    MaterialButton joinTeamBtn;
    ImageView exitBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_join_childs_team);

//        Resize the window
        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);
        int width = dm.widthPixels;
        int height = dm.heightPixels;
        getWindow().setLayout((int)(width * 0.9), (int)(height * 0.4));

//        Sets view objects based on their id
        emailInput = findViewById(R.id.emailInput);
        emailInputTxt = findViewById(R.id.emailInputTxt);
        joinTeamBtn = findViewById(R.id.joinTeamBtn);
        exitBtn = findViewById(R.id.exitBtn);

//        Exit button listener that closes the window
        exitBtn.setOnClickListener(v -> finish());

//        Join team button listener that checks if you pressed it
        joinTeamBtn.setOnClickListener(v -> joinTeamListener());
    }

    private void joinTeamListener() {
        AtomicBoolean error = new AtomicBoolean(false);
//            Ensures you entered a proper email
        if (emailInputTxt.getText().toString().isEmpty() || !Helpers.validEmail(emailInputTxt.getText().toString())) {
            emailInput.setError("Invalid Email");
            error.set(true);
        }

//        Checks for an error
        if (error.get()) {
            return;
        }

//            Document filter that filters out all the other accounts based on the email
        Document queryFilter = new Document("email", emailInputTxt.getText().toString());
        Database.accountCollection.findOne(queryFilter).getAsync(result -> {
            if (result.isSuccess()) {
                Document accountData = result.get(); // Sets document based on result

//                Checks if an account has been found or not
                if (accountData == null) {
                    emailInput.setError("Couldn't find a player with this email.");
                    error.set(true);
                } else if (!accountData.getString("type").equals("Player")) { // Makes sure the account found is a player
                    emailInput.setError("Couldn't find a player with this email.");
                    error.set(true);
                } else {
                    emailInput.setError(null); // Removes any errors
                    ArrayList<String> messages = accountData.get("teamids", new ArrayList<>());
                    if (!messages.contains(Database.currentAcc.getEmail())) {
                        messages.add(Database.currentAcc.getEmail());

                        Account account = new Account(accountData.getString("name"), accountData.getString("email"));
                        account.setUserId(accountData.getObjectId("userId").toString());
                        account.setId(accountData.getObjectId("_id").toString());
                        account.setTeamIds(accountData.get("teamids", new ArrayList<>()));
                        account.setType(accountData.getString("type"));

                        // Updates player account in the collection
                        Database.accountCollection.updateOne(queryFilter, Database.getDocumentFromAccount(account)).getAsync(result1 -> {
                            if (result1.isSuccess()) {
                                Log.i("Database", "Successfully added the message into the players account.");
                                Toast.makeText(JoinChildsTeamActivity.this, "Sent a Request to this player", Toast.LENGTH_SHORT).show();
                                finish();
                            } else {
                                Log.e("Database", "Error adding the message into the players account, " + result1.getError().toString());
                            }
                        });
                    } else {
                        Toast.makeText(JoinChildsTeamActivity.this, "Already sent a request to this player", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
    }
}