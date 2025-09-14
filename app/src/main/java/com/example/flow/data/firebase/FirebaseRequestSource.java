package com.example.flow.data.firebase;

import androidx.annotation.NonNull;

import com.example.flow.data.model.Request;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class FirebaseRequestSource {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final CollectionReference requests = db.collection("requests");

    // ---- Processing (неархивные)
    public Query queryProcessingAll() {
        return requests.whereEqualTo("archived", false)
                .orderBy("createdAt", Query.Direction.DESCENDING);
    }

    public Query queryProcessingForUser(@NonNull String userId) {
        return requests.whereEqualTo("userId", userId)
                .whereEqualTo("archived", false)
                .orderBy("createdAt", Query.Direction.DESCENDING);
    }

    // ---- Archive (архивные)
    public Query queryArchiveAll() {
        return requests.whereEqualTo("archived", true)
                .orderBy("createdAt", Query.Direction.DESCENDING);
    }

    public Query queryArchiveForUser(@NonNull String userId) {
        return requests.whereEqualTo("userId", userId)
                .whereEqualTo("archived", true)
                .orderBy("createdAt", Query.Direction.DESCENDING);
    }

    public Task<Void> create(@NonNull Request r) {
        DocumentReference doc = (r.getId() == null || r.getId().isEmpty())
                ? requests.document()
                : requests.document(r.getId());
        r.setId(doc.getId());

        // Пишем серверное время + остальные поля.
        Map<String, Object> data = new HashMap<>();
        data.put("id", r.getId());
        data.put("userId", r.getUserId());
        data.put("type", r.getType());
        data.put("status", r.getStatus());
        data.put("subtitle", r.getSubtitle());
        data.put("body", r.getBody());
        data.put("archived", false);
        data.put("createdAt", FieldValue.serverTimestamp());

        return doc.set(data, SetOptions.merge());
    }

    public Task<Void> moveToArchive(@NonNull String requestId) {
        return requests.document(requestId).update("archived", true);
    }

    public DocumentReference byId(@NonNull String requestId) {
        return requests.document(requestId);
    }
}
