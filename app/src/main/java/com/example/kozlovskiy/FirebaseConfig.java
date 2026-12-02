package com.example.kozlovskiy;

import android.content.Context;

import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.database.FirebaseDatabase;

public final class FirebaseConfig {
    private static boolean initialized;

    private FirebaseConfig() { }

    public static synchronized boolean initialize(Context context) {
        if (initialized) return true;
        try {
            FirebaseOptions options = new FirebaseOptions.Builder()
                    .setApiKey("AIzaSyAZFMDNHLE85j9kwWzVw_MdJvg4XmbUqYI")
                    .setApplicationId("1:591961332649:android:02dde05edc1800b55482b8")
                    .setProjectId("pr19-dc9cd")
                    .setDatabaseUrl("https://pr19-dc9cd-default-rtdb.europe-west1.firebasedatabase.app/")
                    .build();

            FirebaseApp app = FirebaseApp.getApps(context).isEmpty()
                    ? FirebaseApp.initializeApp(context, options)
                    : FirebaseApp.getInstance();
            FirebaseDatabase.getInstance(app);
            initialized = true;
            return true;
        } catch (Exception exception) {
            return false;
        }
    }
}
