package com.example.flow.data.firebase;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.HashMap;
import java.util.Map;

public class FirebaseCommentSource {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    private CollectionReference col(@NonNull String requestId) {
        return db.collection("requests").document(requestId).collection("comments");
    }

    public Query query(@NonNull String requestId) {
        // порядок по времени (новые внизу/вверху — решим в адаптере)
        return col(requestId).orderBy("createdAt");
    }

    public Task<Void> add(@NonNull String requestId, @NonNull String userId, @NonNull String text) {
        var ref = col(requestId).document();
        Map<String,Object> m = new HashMap<>();
        m.put("id", ref.getId());
        m.put("userId", userId);
        m.put("text", text);
        m.put("createdAt", FieldValue.serverTimestamp());
        return ref.set(m);
    }

    public Task<Void> delete(@NonNull String requestId, @NonNull String commentId) {
        return col(requestId).document(commentId).delete();
    }
}
