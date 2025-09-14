package com.example.flow.data.firebase;

import androidx.annotation.NonNull;

import com.example.flow.data.model.User;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

public class FirebaseAuthManager {
    private final FirebaseAuth auth = FirebaseAuth.getInstance();
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public FirebaseAuth getAuth() { return auth; }

    public Task<AuthResult> login(@NonNull String email, @NonNull String password) {
        return auth.signInWithEmailAndPassword(email, password);
    }

    public Task<AuthResult> register(@NonNull String email, @NonNull String password) {
        return auth.createUserWithEmailAndPassword(email, password);
    }

    /** Старая версия — fire-and-forget. */
    public void saveUserProfile(@NonNull User user) {
        if (user.getUid() == null) return;
        db.collection("users").document(user.getUid()).set(user);
    }

    /** Новая — даёт Task, чтобы «регистрация» считалась успешной только после записи профиля. */
    public Task<Void> saveUserProfileTask(@NonNull User user) {
        if (user.getUid() == null) return null;
        DocumentReference doc = db.collection("users").document(user.getUid());
        return doc.set(user);
    }

    public void logout() { auth.signOut(); }

    public String currentUid() {
        return auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;
    }
}
