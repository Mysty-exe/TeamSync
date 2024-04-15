package com.example.teamsync.activities;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;

import com.example.teamsync.Database;
import com.example.teamsync.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.List;

public class JoinTeamActivity extends AppCompatActivity {
    TextInputLayout codeInput;
    TextInputEditText codeInputTxt;
    MaterialButton joinTeamBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_join_team);

        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);
        int width = dm.widthPixels;
        int height = dm.heightPixels;
        getWindow().setLayout((int)(width * 0.9), (int)(height * 0.4));

        codeInput = findViewById(R.id.codeInput);
        codeInputTxt = findViewById(R.id.codeInputTxt);
        joinTeamBtn = findViewById(R.id.joinTeamBtn);

        joinTeamBtn.setOnClickListener(new View.OnClickListener() {
            Boolean error = false;
            @Override
            public void onClick(View v) {
                if (codeInputTxt.getText().toString().length() != 6) {
                    codeInput.setError("Invalid Code");
                    error = true;
                } else {
                    codeInput.setError(null);
                }

                if (!error) {
                    Document queryFilter = new Document("joincode", codeInputTxt.getText().toString());
                    Database.teamCollection.findOne(queryFilter).getAsync(result -> {
                        if (result.isSuccess()) {
                            Document teamDoc = result.get();
                            if (teamDoc == null) {
                                codeInput.setError("Invalid Code");
                            } else {
                                List<String> teamIds = Database.currentAcc.getTeamIds();
                                teamIds.add(teamDoc.getObjectId("_id").toString());
                                Database.currentAcc.setTeamIds(teamIds);
                                Database.updateAccount(Database.currentAcc);

                                ArrayList<String> players = teamDoc.get("players", new ArrayList<>());
                                players.add(Database.getCurrentAcc().getUserId());
                                Document updatedTeam = new Document("_id", teamDoc.getObjectId("_id"))
                                        .append("joincode", teamDoc.getString("joincode"))
                                        .append("name", teamDoc.getString("name"))
                                        .append("sport", teamDoc.getString("sport"))
                                        .append("coach", teamDoc.getString("coach"))
                                        .append("age", teamDoc.getString("age"))
                                        .append("gender", teamDoc.getString("gender"))
                                        .append("coaches", teamDoc.get("coaches", new ArrayList<>()))
                                        .append("players", players)
                                        .append("parents", teamDoc.get("parents", new ArrayList<>()))
                                        .append("announcements", teamDoc.get("announcements", new ArrayList<>()))
                                        .append("events", teamDoc.get("events", new ArrayList<>()));
                                Database.teamCollection.updateOne(queryFilter, updatedTeam).getAsync(result1 -> {
                                    if (result1.isSuccess()) {
                                        Log.i("Database", "Successfully added player into the team.");
                                        finish();
                                    } else {
                                        Log.e("Database", "Error adding player into team.");
                                    }
                                });
                            }
                        } else {
                            Log.e("Database", "Error searching for join code");
                        }
                    });
                }
            }
        });
    }
}