package com.example.teamsync;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.util.Log;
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

    public static String randomString(int len){
        StringBuilder sb = new StringBuilder(len);
        for(int i = 0; i < len; i++)
            sb.append(AB.charAt(rnd.nextInt(AB.length())));
        return sb.toString();
    }

    public static boolean validName(String name) {
        String regex = "^[ a-zA-Z]+$";

        Pattern pattern = Pattern.compile(regex);
        if (name == null) {
            return false;
        }
        return pattern.matcher(name).matches();
    }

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

    public static boolean validPassword(String password) {
        String regex = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@!#$%^&+=])(?=\\S+$).{8,}$";
        Pattern pattern = Pattern.compile(regex);
        if (password == null) {
            return false;
        }
        return pattern.matcher(password).matches();
    }

    public static void getLocalData(Context context) {
        sharedPrefs = context.getSharedPreferences("Data", Context.MODE_PRIVATE);
    }

    public static Team getTeamLocalData() {
        String teamJson = sharedPrefs.getString("Team", null);
        return gson.fromJson(teamJson, Team.class);
    }

    public static ArrayList<Announcement> getAnnouncementsLocalData() {
        String announcementsJson = sharedPrefs.getString("Announcements", null);
        return gson.fromJson(announcementsJson, new TypeToken<ArrayList<Announcement>>(){}.getType());
    }

    public static ArrayList<Event> getEventsLocalData() {
        String eventsJson = sharedPrefs.getString("Events", null);
        return gson.fromJson(eventsJson, new TypeToken<ArrayList<Event>>(){}.getType());
    }

    public static ArrayList<Account> getUsersLocalData() {
        String usersJson = sharedPrefs.getString("Users", null);
        return gson.fromJson(usersJson, new TypeToken<ArrayList<Account>>(){}.getType());
    }

    public static void updateLocalTeamData(Team team) {
        SharedPreferences.Editor prefsEditor = sharedPrefs.edit();
        String teamJson = gson.toJson(team);
        prefsEditor.putString("Team", teamJson);
        prefsEditor.apply();
    }

    public static void updateLocalAnnouncementsData(ArrayList<Announcement> announcements) {
        SharedPreferences.Editor prefsEditor = sharedPrefs.edit();
        String announcementsJson = gson.toJson(announcements);
        prefsEditor.putString("Announcements", announcementsJson);
        prefsEditor.apply();
    }

    public static void updateLocalEventsData(ArrayList<Event> events) {
        SharedPreferences.Editor prefsEditor = sharedPrefs.edit();
        String eventsJson = gson.toJson(events);
        prefsEditor.putString("Events", eventsJson);
        prefsEditor.apply();
    }

    public static void updateLocalPeopleData(ArrayList<Account> users) {
        SharedPreferences.Editor prefsEditor = sharedPrefs.edit();
        String usersJson = gson.toJson(users);
        prefsEditor.putString("Users", usersJson);
        prefsEditor.apply();
    }

    public static void updateWholeTeam(Context context, String teamId) {
        getLocalData(context);
        Team team = Database.getTeamFromDatabase(teamId);
        updateLocalTeamData(team);
        updateLocalAnnouncementsData(team.getAnnouncements());
        updateLocalEventsData(team.getEvents());
        updateLocalPeopleData(Database.getUsersInTeam(team));
    }

    public static StorageReference getCurrentProfilePicStorageRef(String id) {
        return FirebaseStorage.getInstance().getReference().child("profile_pic")
                .child(id);
    }

    public static void setProfilePic(Context context, Uri imageUri, ImageView imageView) {
        Glide.with(context).load(imageUri).apply(RequestOptions.circleCropTransform()).into(imageView);
    }

    public static void getFCMToken() {
        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                String token = task.getResult();
                Database.currentAcc.setFcmToken(token);
                Database.updateAccount(Database.getCurrentAcc());
            }
        });
    }

    public static void callApi(JSONObject jsonObject) {
        MediaType JSON = MediaType.get("application/json");
        OkHttpClient client = new OkHttpClient();
        String url = "https://fcm.googleapis.com/fcm/send";
        RequestBody body = RequestBody.create(jsonObject.toString(), JSON);
        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .header("Authorization", "Bearer AAAA_B01DyE:APA91bG0D3FV2iNrj5ad9qKAOnWtju22j3TioPXFlOpJqTRWWH6JWrOSijlZ4dW238o_eytRY8ppiLmSKOtLZSvCFxyToA4E4y-cdYofVdjrKwzQQqQEEtYNASm90CujQN6-hy0SQgan")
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
}
