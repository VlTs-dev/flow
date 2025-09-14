package com.example.flow;

import android.app.Application;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;

public class Flow extends Application {
    @Override public void onCreate() {
        super.onCreate();
        FirebaseApp.initializeApp(this);
        try { FirebaseAuth.getInstance().setLanguageCode("ru"); } catch (Exception ignored) {}
    }
}
