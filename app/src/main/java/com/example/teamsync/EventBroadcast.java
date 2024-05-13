package com.example.teamsync;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.example.teamsync.models.Account;
import com.example.teamsync.models.Announcement;
import com.example.teamsync.models.Event;
import com.example.teamsync.models.Team;

import org.json.JSONObject;

import java.util.ArrayList;

public class EventBroadcast extends BroadcastReceiver {

    /*
        Calls function to send notification when it receives a broadcast

        Args:
            context (Context Object)
            intent (Intent Object)
        Returns:
            (void)
    */

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        Event event = null;
        String teamId = null;

        if (action.equals("action.string")) {
            event = intent.getParcelableExtra("newEvent");
            teamId = intent.getStringExtra("team");
            for (String key: intent.getExtras().keySet()) {
                Log.d("Database", key + ", " + intent.getExtras().get(key));
            }
        }

        Team team = Database.getTeamFromDatabase(teamId);
        ArrayList<Account> users = Database.getUsersInTeam(team);
        Log.d("Database", "Alarm Working");

        Announcement announcementToAdd = new Announcement("None", event.getType().toUpperCase() + " (EVENT)", event.getTime(), "This Event has Started.", teamId, "False", "True");
        team.addAnnouncement(announcementToAdd, true);

        for (Account user: users) {
            sendNotification(teamId, event.getName(), user.getFcmToken());
        }
    }

    /*
        Sends notification that it's time for an event

        Args:
            teamId (String)
            eventName (String)
            otherUserFCMToken (String)
        Returns:
            (void)
    */

    private void sendNotification(String teamId, String eventName, String otherUserFCMToken) {
        try {
            JSONObject jsonObject = new JSONObject();
            JSONObject notificationObject = new JSONObject();
            JSONObject dataObject = new JSONObject();

            notificationObject.put("title", "Event");
            notificationObject.put("body", eventName + " (Event) has started.");
            dataObject.put("type", "announcement");
            dataObject.put("team", teamId);

            jsonObject.put("notification", notificationObject);
            jsonObject.put("data", dataObject);
            jsonObject.put("to", otherUserFCMToken);

            Helpers.callApi(jsonObject);
        } catch (Exception e) {}
    }
}
