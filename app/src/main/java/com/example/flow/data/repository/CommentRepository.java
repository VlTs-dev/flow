package com.example.flow.data.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.flow.data.firebase.FirebaseCommentSource;
import com.example.flow.data.model.Comment;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class CommentRepository {
    private final FirebaseCommentSource src = new FirebaseCommentSource();
    private ListenerRegistration reg;
    private final MutableLiveData<List<Comment>> live = new MutableLiveData<>();

    public LiveData<List<Comment>> stream(String requestId) {
        if (reg != null) { reg.remove(); reg = null; }
        Query q = src.query(requestId);
        reg = q.addSnapshotListener((snap, e) -> {
            if (e != null || snap == null) return;
            live.postValue(map(snap));
        });
        return live;
    }

    public void clear() { if (reg != null) { reg.remove(); reg = null; } }

    public com.google.android.gms.tasks.Task<Void> add(String requestId, String userId, String text) {
        return src.add(requestId, userId, text);
    }
    public com.google.android.gms.tasks.Task<Void> delete(String requestId, String commentId) {
        return src.delete(requestId, commentId);
    }

    private List<Comment> map(QuerySnapshot snap) {
        List<Comment> out = new ArrayList<>();
        for (DocumentSnapshot d : snap.getDocuments()) {
            Comment c = new Comment();
            c.setId(d.getId());
            c.setUserId(d.getString("userId"));
            c.setText(d.getString("text"));
            Object raw = d.get("createdAt");
            if (raw instanceof Timestamp) c.setCreatedAt((Timestamp) raw);
            out.add(c);
        }
        return out;
    }
}
