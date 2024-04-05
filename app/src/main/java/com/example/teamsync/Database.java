package com.example.teamsync;

import android.app.Application;
import android.util.Log;

import com.example.teamsync.models.Account;

import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.Map;
import java.util.Objects;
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

    public static boolean notInitialized() {
        return mongoClient == null;
    }

    public static void userInit() {
        mongoClient = Objects.requireNonNull(app.currentUser()).getMongoClient("TeamSync");
        mongoDatabase = mongoClient.getDatabase("MyApp");
        accountCollection = mongoDatabase.getCollection("Accounts");
        teamCollection = mongoDatabase.getCollection("Teams");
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

    public static void iterateCollection(MongoCollection collection) {
        RealmResultTask<MongoCursor<Document>> iterator = Database.accountCollection.find(new Document()).iterator();
        iterator.getAsync(result -> {
            if (result.isSuccess()) {
                MongoCursor<Document> results = result.get();
                while (results.hasNext()) {
                    Document document = results.next();
                    Log.d("Database", "Document, " + document.toString());
                }
            } else {
                Log.e("Database", "Error, " + result.getError().toString());
            }
        });
    }

    public static void addNewAccount(Account account) {
        accountCollection.insertOne(new Document("_id", new ObjectId())
                .append("userId", new ObjectId(app.currentUser().getId()))
                .append("email", account.getEmail())
                .append("name", account.getFullName())
                .append("type", "none")
                .append("teamids", new ArrayList<String>())).getAsync(result -> {
            if (result.isSuccess()) {
                Log.i("Database", "Successfully inserted the data.");
            } else {
                Log.e("Database", "Error inserting the data, " + result.getError().toString());
            }
        });
    }

    public static Account getCurrentAcc() {
        return Database.currentAcc;
    }

    public static void setCurrentAcc(Account currentAcc) {
        Database.currentAcc = currentAcc;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        Realm.init(this);
        app = new App(new AppConfiguration.Builder("devicesync-govvl").build());

        if (app.currentUser() != null) {
//            app.currentUser().logOutAsync(it -> {
//                if (it.isSuccess()) {
//                    Log.v("Database", "Successfully logged out.");
//                    anonymousLogin();
//                } else {
//                    Log.e("Database", "Error logging out, " + it.getError().toString());
//                }
//            });
        } else {
            anonymousLogin();
        }
    }
}