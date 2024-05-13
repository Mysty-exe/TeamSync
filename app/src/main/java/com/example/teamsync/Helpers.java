package com.example.teamsync;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.ImageView;

import androidx.annotation.NonNull;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.example.teamsync.models.Account;
import com.example.teamsync.models.Announcement;
import com.example.teamsync.models.Event;
import com.example.teamsync.models.Team;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.json.JSONObject;

import java.io.IOException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.regex.Pattern;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class Helpers {
    static Gson gson = new Gson();
    static SharedPreferences sharedPrefs;
    private static final String AB = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static SecureRandom rnd = new SecureRandom();

    /*
        Gets a random 6 digit code string

        Args:
            len (Integer)
        Returns:
            (String)
    */

    public static String randomString(int len) {
        StringBuilder sb = new StringBuilder(len);
        for(int i = 0; i < len; i++)
            sb.append(AB.charAt(rnd.nextInt(AB.length())));
        return sb.toString();
    }

    /*
        Checks if argument passed in is a valid name

        Args:
            name (String)
        Returns:
            (Boolean)
    */

    public static boolean validName(String name) {
        String regex = "^[ a-zA-Z]+$";

        Pattern pattern = Pattern.compile(regex);
        if (name == null) {
            return false;
        }
        return pattern.matcher(name).matches();
    }

    /*
        Checks if argument passed in is a valid email

        Args:
            email (String)
        Returns:
            (Boolean)
    */

    public static boolean validEmail(String email) {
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

    /*
        Checks if argument passed in is a valid password

        Args:
            password (String)
        Returns:
            (Boolean)
    */

    public static boolean validPassword(String password) {
        String regex = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@!#$%^&+=])(?=\\S+$).{8,}$";
        Pattern pattern = Pattern.compile(regex);
        if (password == null) {
            return false;
        }
        return pattern.matcher(password).matches();
    }

    /*
        Gets all local data saved in shared prefs

        Args:
            context (Context Object)
        Returns:
            (void)
    */

    public static void getLocalData(Context context) {
        sharedPrefs = context.getSharedPreferences("Data", Context.MODE_PRIVATE);
    }

    /*
        Gets team data saved in shared prefs

        Returns:
            (Team Object)
    */

    public static Team getTeamLocalData() {
        String teamJson = sharedPrefs.getString("Team", null);
        return gson.fromJson(teamJson, Team.class);
    }

    /*
        Gets announcements data saved in shared prefs

        Returns:
            (ArrayList<Announcement>)
    */

    public static ArrayList<Announcement> getAnnouncementsLocalData() {
        String announcementsJson = sharedPrefs.getString("Announcements", null);
        return gson.fromJson(announcementsJson, new TypeToken<ArrayList<Announcement>>(){}.getType());
    }

    /*
        Gets events data saved in shared prefs

        Returns:
            (ArrayList<Event>)
    */

    public static ArrayList<Event> getEventsLocalData() {
        String eventsJson = sharedPrefs.getString("Events", null);
        return gson.fromJson(eventsJson, new TypeToken<ArrayList<Event>>(){}.getType());
    }

    /*
        Gets saved accounts data saved in shared prefs

        Returns:
            (ArrayList<Account>)
    */

    public static ArrayList<Account> getUsersLocalData() {
        String usersJson = sharedPrefs.getString("Users", null);
        return gson.fromJson(usersJson, new TypeToken<ArrayList<Account>>(){}.getType());
    }

    /*
        Updates team data in shared prefs

        Args:
            team (Team Object)
        Returns:
            (void)
    */

    public static void updateLocalTeamData(Team team) {
        SharedPreferences.Editor prefsEditor = sharedPrefs.edit();
        String teamJson = gson.toJson(team);
        prefsEditor.putString("Team", teamJson);
        prefsEditor.apply();
    }

    /*
        Updates announcements data in shared prefs

        Args:
            announcements (ArrayList<Announcement> Object)
        Returns:
            (void)
    */

    public static void updateLocalAnnouncementsData(ArrayList<Announcement> announcements) {
        SharedPreferences.Editor prefsEditor = sharedPrefs.edit();
        String announcementsJson = gson.toJson(announcements);
        prefsEditor.putString("Announcements", announcementsJson);
        prefsEditor.apply();
    }

    /*
        Updates events data in shared prefs

        Args:
            events (ArrayList<Event> Object)
        Returns:
            (void)
    */

    public static void updateLocalEventsData(ArrayList<Event> events) {
        SharedPreferences.Editor prefsEditor = sharedPrefs.edit();
        String eventsJson = gson.toJson(events);
        prefsEditor.putString("Events", eventsJson);
        prefsEditor.apply();
    }

    /*
        Updates users data in shared prefs

        Args:
            users (ArrayList<Account> Object)
        Returns:
            (void)
    */

    public static void updateLocalPeopleData(ArrayList<Account> users) {
        SharedPreferences.Editor prefsEditor = sharedPrefs.edit();
        String usersJson = gson.toJson(users);
        prefsEditor.putString("Users", usersJson);
        prefsEditor.apply();
    }

    /*
        Updates the whole team in shared prefs

        Args:
            context (Context Object)
            teamId (String)
        Returns:
            (void)
    */

    public static void updateWholeTeam(Context context, String teamId) {
        getLocalData(context);
        Team team = Database.getTeamFromDatabase(teamId);
        updateLocalTeamData(team);
        updateLocalAnnouncementsData(team.getAnnouncements());
        updateLocalEventsData(team.getEvents());
        updateLocalPeopleData(Database.getUsersInTeam(team));
    }

    /*
        Gets reference of profile picture in firebase database

        Args:
            id (String)
        Returns:
            (StorageReference Object)
    */

    public static StorageReference getCurrentProfilePicStorageRef(String id) {
        return FirebaseStorage.getInstance().getReference().child("profile_pic")
                .child(id);
    }

    /*
        Sets imageview image to the profile picture

        Args:
            context (Context Object)
            imageUri (Uri Object)
            imageView (ImageView)
        Returns:
            (void)
    */

    public static void setProfilePic(Context context, Uri imageUri, ImageView imageView) {
        Glide.with(context).load(imageUri).apply(RequestOptions.circleCropTransform()).into(imageView);
    }

    /*
        Gets firebase cloud messaging token for a user and updates it in database

        Returns:
            (void)
    */

    public static void getFCMToken() {
        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                String token = task.getResult();
                Database.currentAcc.setFcmToken(token);
                Database.updateAccount(Database.getCurrentAcc());
            }
        });
    }

    /*
        Calls api to send notification with json data

        Args:
            jsonObject (JSONObject Object)
        Returns:
            (void)
    */

    public static void callApi(JSONObject jsonObject) {
        MediaType JSON = MediaType.get("application/json");
        OkHttpClient client = new OkHttpClient();
        String url = "https://fcm.googleapis.com/fcm/send";
        RequestBody body = RequestBody.create(jsonObject.toString(), JSON);
        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .header("Authorization", BuildConfig.apiKey)
                .build();
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {

            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {

            }
        });
    }

    /*
        Hides keyboard

        Args:
            context (Context Object)
            view (View Object)
        Returns:
            (void)
    */

    public static void hideKeyboardFrom(Context context, View view) {
        InputMethodManager imm = (InputMethodManager) context.getSystemService(Activity.INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }
}
