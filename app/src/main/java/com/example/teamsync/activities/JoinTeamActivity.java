package com.example.teamsync.activities;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import com.example.teamsync.Database;
import com.example.teamsync.R;
import com.example.teamsync.models.Team;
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
    ImageView exitBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_join_team);

//        Sets window size
        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);
        int width = dm.widthPixels;
        int height = dm.heightPixels;
        getWindow().setLayout((int)(width * 0.9), (int)(height * 0.4));

//        Sets view objects by their id
        codeInput = findViewById(R.id.codeInput);
        codeInputTxt = findViewById(R.id.codeInputTxt);
        joinTeamBtn = findViewById(R.id.joinTeamBtn);
        exitBtn = findViewById(R.id.exitBtn);

//        Exit button listener that closes the window
        exitBtn.setOnClickListener(v -> finish());

//        Listener that listens for when join team button is pressed
        joinTeamBtn.setOnClickListener(v -> joinTeamListener());
    }

    private void joinTeamListener() {
        boolean error = false;

//        Checks if the code is atleast 6 characters long
        if (codeInputTxt.getText().toString().length() != 6) {
            codeInput.setError("Invalid Code");
            error = true;
        } else {
            codeInput.setError(null);
        }

//        Checks if there has been an error
        if (!error) {
//            Filters teams in team collection based on their join code
            Document queryFilter = new Document("joincode", codeInputTxt.getText().toString());
            Database.teamCollection.findOne(queryFilter).getAsync(result -> {
                if (result.isSuccess()) {
                    Document teamDoc = result.get();

                    if (teamDoc == null) { // Checks if code was in a team document or not
                        codeInput.setError("Invalid Code");
                    } else {
                        // Adds team id to list of team ids of the account
                        List<String> teamIds = Database.currentAcc.getTeamIds();
                        teamIds.add(teamDoc.getObjectId("_id").toString());
                        Database.currentAcc.setTeamIds(teamIds);
                        Database.updateAccount(Database.currentAcc);

                        // Sets team object and adds it to the list of teams in Database class
                        ArrayList<String> players = teamDoc.get("players", new ArrayList<>());
                        players.add(Database.getCurrentAcc().getUserId());
                        Team team = new Team(teamDoc.getString("name"), teamDoc.getString("sport"), teamDoc.getString("coach"), teamDoc.getString("age"), teamDoc.getString("gender"));
                        team.setId(teamDoc.getObjectId("_id").toString());
                        team.setPostAnnouncements(teamDoc.getBoolean("post"));
                        team.setCoaches(teamDoc.get("coaches", new ArrayList<>()));
                        team.setPlayers(players);
                        team.setParents(teamDoc.get("parents", new ArrayList<>()));
                        team.setAnnouncements(teamDoc.get("announcements", new ArrayList<>()), false);
                        team.setEvents(teamDoc.get("events", new ArrayList<>()), false);

                        ArrayList<Team> teams = Database.getTeams();
                        teams.add(team);
                        Database.setTeams(teams);

                        // Updates team in team collection in database
                        Document updatedTeam = Database.getDocumentFromTeam(team);
                        Database.teamCollection.updateOne(queryFilter, updatedTeam).getAsync(result1 -> {
                            if (result1.isSuccess()) {
                                Toast.makeText(this, "Joined Team", Toast.LENGTH_SHORT).show();
                                Log.i("Database", "Successfully allowed the player to join the team.");
                                finish();
                            } else {
                                Log.e("Database", "Error letting player join the team, " + result1.getError().toString());
                            }
                        });
                    }
                } else {
                    Log.e("Database", "Error searching for join code");
                }
            });
        }
    }
}