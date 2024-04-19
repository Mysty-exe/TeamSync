package com.example.teamsync;

import static java.lang.String.valueOf;

import android.app.Application;
import android.content.Intent;
import android.util.Log;

import com.example.teamsync.activities.HomePageActivity;
import com.example.teamsync.activities.MainActivity;
import com.example.teamsync.models.Account;
import com.example.teamsync.models.Announcement;
import com.example.teamsync.models.Event;
import com.example.teamsync.models.Team;

import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicReference;

import io.realm.Realm;
import io.realm.mongodb.App;
import io.realm.mongodb.AppConfiguration;
import io.realm.mongodb.Credentials;
import io.realm.mongodb.RealmResultTask;
import io.realm.mongodb.User;
import io.realm.mongodb.mongo.MongoClient;
import io.realm.mongodb.mongo.MongoCollection;
import io.realm.mongodb.mongo.MongoDatabase;
import io.realm.mongodb.mongo.iterable.MongoCursor;

public class Database extends Application {

    public static App app;
    public static Account currentAcc;
    public static MongoClient mongoClient;
    public static MongoDatabase mongoDatabase;
    public static MongoCollection<Document> accountCollection;
    public static MongoCollection<Document> teamCollection;
    public static ArrayList<Team> teams = new ArrayList<>();


    public static Account getCurrentAcc() {
        return Database.currentAcc;
    }

    public static void setCurrentAcc(Account currentAcc) {
        Database.currentAcc = currentAcc;
    }
    public static void clearCurrentAcc() {
        Database.currentAcc = null;
    }

    public static ArrayList<Team> getTeams() {
        return Database.teams;
    }

    public static void setTeams(ArrayList<Team> teams) {
        Database.teams = teams;
    }

    public static void userInit() {
        mongoClient = Objects.requireNonNull(app.currentUser()).getMongoClient("TeamSync");
        mongoDatabase = mongoClient.getDatabase("MyApp");
        accountCollection = mongoDatabase.getCollection("Accounts");
        teamCollection = mongoDatabase.getCollection("Teams");
        Log.i("Database", "UserINIT");
    }

    public static void anonymousLogin() {
        Credentials anonymousCredentials = Credentials.anonymous();
        AtomicReference<User> user = new AtomicReference<User>();
        app.loginAsync(anonymousCredentials, it -> {
            if (it.isSuccess()) {
                Log.i("Database", "Successfully authenticated anonymously.");
                user.set(app.currentUser());
                userInit();
            } else {
                Log.e("Database", "Error logging in anonymously, " + it.getError().toString());
            }
        });
    }

    public static void logout() {
        User user = app.currentUser();
        assert user != null;
        user.logOutAsync(result -> {
            if (result.isSuccess()) {
                Log.i("Database", "Successfully logged out the user.");
            } else {
                Log.i("Database", "Error logging out/removing the user, " + result.getError().toString());
            }
        });
    }

    public static Account registerNewAccount(Account account) {
        User user = app.currentUser();
        assert user != null;
        account.setId(new ObjectId().toString());
        account.setUserId(new ObjectId(user.getId()).toString());

        accountCollection.insertOne(new Document("_id", new ObjectId(account.getId()))
                .append("userId", new ObjectId(account.getUserId()))
                .append("email", account.getEmail())
                .append("name", account.getFullName())
                .append("type", "none")
                .append("teamids", new ArrayList<String>())
                .append("messages", account.getMessages())).getAsync(result -> {
            if (result.isSuccess()) {
                Log.i("Database", "Successfully inserted the data.");
            } else {
                Log.e("Database", "Error inserting the data, " + result.getError().getErrorMessage());
            }
        });
        return account;
    }

    public static Account getAccount(String id) {
        Document queryFilter = new Document("userId", new ObjectId(id));

        class MyCallable implements Callable<Document> {
            @Override
            public Document call() throws Exception {
                Document accountData = accountCollection.findOne(queryFilter).get();
                Log.i("Database", "Successfully found the accounttt");
                Log.i("Database", "Query: " + queryFilter);
                Log.i("Database", "Data: " + accountData);
                return accountData;
            }
        }

        // Creates a thread like object that can take in arguments
        ExecutorService executor = Executors.newFixedThreadPool(1);
        Callable<Document> callable = new MyCallable();
        Future<Document> future = executor.submit(callable);
        Document accountData = new Document();

        try {
            accountData = future.get();
        } catch (InterruptedException | ExecutionException | CancellationException e) {
            e.printStackTrace();
        }

        Account account = new Account();
        if (accountData != null) {
            account = Database.setAccountFromDatabase(accountData);
        }

        executor.shutdown();
        return account;
    }

    public static Team getTeamFromDatabase(String id) {
        Document queryFilter = new Document("_id", new ObjectId(id));

        class MyCallable implements Callable<Document> {
            @Override
            public Document call() throws Exception {
                return teamCollection.findOne(queryFilter).get();
            }
        }

        // Creates a thread like object that can take in arguments
        ExecutorService executor = Executors.newFixedThreadPool(1);
        Callable<Document> callable = new MyCallable();
        Future<Document> future = executor.submit(callable);
        Document teamData = new Document();

        try {
            teamData = future.get();
        } catch (InterruptedException | ExecutionException | CancellationException e) {
            e.printStackTrace();
        }

        Team team = null;
        if (teamData != null) {
            team = Database.setTeamFromDatabase(teamData);
        }

        executor.shutdown();
        return team;
    }

    public static Team getTeam(String id) {
        for (Team t: teams) {
            if (t.getId().equals(id)) {
                return t;
            }
        }
        return null;
    }

    public static void replaceTeam(Team team) {
        for (Team t: teams) {
            if (t.getId().equals(team.getId())) {
                teams.remove(t);
                teams.add(team);
                return;
            }
        }
    }

    public static void updateTeams(Account account) {
        ArrayList<Team> teams = new ArrayList<>();

        RealmResultTask<MongoCursor<Document>> iterator = teamCollection.find(new Document()).iterator();
        iterator.getAsync(result1 -> {
            if (result1.isSuccess()) {
                MongoCursor<Document> results = result1.get(); // Next team document
                while (results.hasNext()) {
                    Document teamData = results.next();
                    if (account.getTeamIds().contains(teamData.getObjectId("_id").toString())) {
                        Team team = setTeamFromDatabase(teamData);
                        teams.add(team); // Adds team to the team list
                        setTeams(teams);
                    }
                }
            } else {
                Log.e("Database", "Error trying to loop through teams collection, " + result1.getError().toString());
            }
        });
    }

    public static Account setAccountFromDatabase(Document accountData) {
        Account account = new Account(accountData.getString("name"), accountData.getString("email"));
        account.setType(accountData.getString("type"));
        account.setUserId(accountData.getObjectId("userId").toString());
        account.setId(accountData.getObjectId("_id").toString());
        account.setTeamIds(accountData.get("teamids", new ArrayList<>()));
        account.setMessages(accountData.get("messages", new ArrayList<>()));
        return account;
    }

    public static Team setTeamFromDatabase(Document teamData) {
        Team team = new Team(teamData.getString("name"), teamData.getString("sport"), teamData.getString("coach"), teamData.getString("age"), teamData.getString("gender"));
        team.setJoinCode(teamData.getString("joincode"));
        team.setId(teamData.getObjectId("_id").toString());
        team.setPostAnnouncements(teamData.getBoolean("post", false));
        team.setCoaches(teamData.get("coaches", new ArrayList<>()));
        team.setPlayers(teamData.get("players", new ArrayList<>()));

        ArrayList<Announcement> teamAnnouncements = new ArrayList<>();
        ArrayList<ArrayList> dataAnnouncements = teamData.get("announcements", new ArrayList<>());
        for (ArrayList a: dataAnnouncements) {
            teamAnnouncements.add(new Announcement(a.get(0).toString(), a.get(1).toString(), a.get(2).toString(), a.get(3).toString(), a.get(4).toString()));
        }
        team.setAnnouncements(teamAnnouncements, false);

        ArrayList<Event> teamEvents = new ArrayList<>();
        ArrayList<ArrayList> dataEvents = teamData.get("events", new ArrayList<>());
        for (ArrayList e: dataEvents) {
            teamEvents.add(new Event(e.get(0).toString(), e.get(1).toString(), e.get(2).toString(), e.get(3).toString(), e.get(4).toString(), e.get(5).toString(), e.get(6).toString()));
        }
        team.setEvents(teamEvents, false);

        return team;
    }

    public static Document getDocumentFromAccount(Account account) {
        return new Document("_id", account.getId())
                .append("userId", account.getUserId())
                .append("email", account.getEmail())
                .append("name", account.getFullName())
                .append("type", account.getType())
                .append("teamids", account.getTeamIds())
                .append("messages", account.getMessages());
    }

    public static Document getDocumentFromTeam(Team team) {
        return new Document("_id", new ObjectId(team.getId()))
                .append("joincode", team.getJoinCode())
                .append("name", team.getName())
                .append("sport", team.getSport())
                .append("coach", team.getCoach())
                .append("age", team.getAge())
                .append("gender", team.getGender())
                .append("post", team.isPostAnnouncements())
                .append("coaches", team.getCoaches())
                .append("players", team.getPlayers())
                .append("parents", team.getParents())
                .append("announcements", team.getAnnouncements())
                .append("events", team.getEvents());
    }

    public static void updateAccount(Account account) {
        Document queryFilter = new Document("email", account.getEmail());
        Document updatedDoc = getDocumentFromAccount(account);

        accountCollection.updateOne(queryFilter, updatedDoc).getAsync(result -> {
            if (result.isSuccess()) {
                Log.i("Database", "Successfully updated account data.");
            } else {
                Log.e("Database", "Error updating account data, " + result.getError().getErrorMessage());
            }
        });
    }

    public static void updateTeam(Team team) {
        Document queryFilter = new Document("_id", new ObjectId(team.getId()));
        Document updatedDoc = getDocumentFromTeam(team);

        Database.teamCollection.updateOne(queryFilter, updatedDoc).getAsync(result -> {
            if (result.isSuccess()) {
                Log.i("Database", "Successfully updated team settings");
            } else {
                Log.e("Database", "Error updating team settings, " + result.getError().toString());
            }
        });
    }

    public static void updateEventsOnDatabase(Team team) {
        ArrayList<ArrayList> events = new ArrayList<>();
        for (Event a: team.getEvents()) {
            ArrayList<String> event = new ArrayList<>();
            event.add(a.getDate());
            event.add(a.getName());
            event.add(a.getType());
            event.add(a.getTime());
            event.add(a.getPlace());
            event.add(a.getNotes());
            event.add(a.getAttendance());
            event.add(a.getAccepted());
            event.add(a.getDeclined());
            events.add(event);
        }

        Document queryFilter = new Document("_id", new ObjectId(team.getId()));
        Document updatedDoc = new Document("_id", new ObjectId(team.getId()))
                .append("joincode", team.getJoinCode())
                .append("name", team.getName())
                .append("sport", team.getSport())
                .append("coach", team.getCoach())
                .append("age", team.getAge())
                .append("gender", team.getGender())
                .append("post", team.isPostAnnouncements())
                .append("coaches", team.getCoaches())
                .append("players", team.getPlayers())
                .append("parents", team.getParents())
                .append("announcements", team.getAnnouncements())
                .append("events", events);

        teamCollection.updateOne(queryFilter, updatedDoc).getAsync(result -> {
            if (result.isSuccess()) {
                Log.i("Database", "Successfully updated event in database.");
            } else {
                Log.e("Database", "Error updated event in database, " + result.getError().toString());
            }
        });
    }

    public static void updateAnnouncementsOnDatabase(Team team) {
        ArrayList<ArrayList> announcements = new ArrayList<>();
        for (Announcement a: team.getAnnouncements()) {
            ArrayList<String> announcement = new ArrayList<>();
            announcement.add(a.getSenderId());
            announcement.add(a.getTime());
            announcement.add(a.getMessage());
            announcement.add(a.getTeam());
            announcement.add(a.isEdited());
            announcements.add(announcement);
        }

        Document queryFilter = new Document("_id", new ObjectId(team.getId()));
        Document updatedDoc = new Document("_id", new ObjectId(team.getId()))
                .append("joincode", team.getJoinCode())
                .append("name", team.getName())
                .append("sport", team.getSport())
                .append("coach", team.getCoach())
                .append("age", team.getAge())
                .append("gender", team.getGender())
                .append("post", team.isPostAnnouncements())
                .append("coaches", team.getCoaches())
                .append("players", team.getPlayers())
                .append("parents", team.getParents())
                .append("announcements", announcements)
                .append("events", team.getEvents());

        teamCollection.updateOne(queryFilter, updatedDoc).getAsync(result -> {
            if (result.isSuccess()) {
                Log.i("Database", "Successfully updated announecment in database.");
            } else {
                Log.e("Database", "Error updated announcement in database, " + result.getError().toString());
            }
        });
    }

    @Override
    public void onCreate() {
        super.onCreate();
        Realm.init(this);
        String appId = "devicesync-govvl";
        app = new App(new AppConfiguration.Builder(appId).build());
        if (app.currentUser() != null) {
            Credentials.Provider provider = app.currentUser().getIdentities().get(app.currentUser().getIdentities().size() - 1).getProvider();
            if (valueOf(provider).equals("ANONYMOUS")) {
                app.currentUser().logOutAsync(it -> {
                    if (it.isSuccess()) {
                        Log.i("Database", "Successfully logged out of account.");
                        anonymousLogin();
                    } else {
                        Log.e("Database", "Error logging out of account, " + it.getError().toString());
                    }
                });
            } else {
                userInit();
            }
        } else {
            anonymousLogin();
        }
    }
}
