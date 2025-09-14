package com.example.flow.data.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.flow.data.firebase.FirebaseRequestSource;
import com.example.flow.data.model.Request;
import com.google.android.gms.tasks.Task;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class RequestRepository {
    private final FirebaseRequestSource src = new FirebaseRequestSource();

    private ListenerRegistration processingReg;
    private ListenerRegistration archiveReg;

    private final MutableLiveData<List<Request>> processingLive = new MutableLiveData<>();
    private final MutableLiveData<List<Request>> archiveLive = new MutableLiveData<>();

    public LiveData<List<Request>> processingStream(boolean isAdmin, String userId) {
        if (processingReg != null) { processingReg.remove(); processingReg = null; }
        Query q = isAdmin ? src.queryProcessingAll() : src.queryProcessingForUser(userId);
        processingReg = q.addSnapshotListener((snap, e) -> {
            if (e != null || snap == null) return;
            processingLive.postValue(map(snap));
        });
        return processingLive;
    }

    public LiveData<List<Request>> archiveStream(boolean isAdmin, String userId) {
        if (archiveReg != null) { archiveReg.remove(); archiveReg = null; }
        Query q = isAdmin ? src.queryArchiveAll() : src.queryArchiveForUser(userId);
        archiveReg = q.addSnapshotListener((snap, e) -> {
            if (e != null || snap == null) return;
            archiveLive.postValue(map(snap));
        });
        return archiveLive;
    }

    public Task<Void> create(Request r) { return src.create(r); }
    public Task<Void> archive(String id) { return src.moveToArchive(id); }

    public void clear() {
        if (processingReg != null) { processingReg.remove(); processingReg = null; }
        if (archiveReg != null) { archiveReg.remove(); archiveReg = null; }
    }

    private List<Request> map(QuerySnapshot snap) {
        List<Request> list = new ArrayList<>();
        for (DocumentSnapshot d : snap.getDocuments()) {
            Request r = new Request();
            r.setId(d.getId());
            r.setUserId(d.getString("userId"));
            r.setType(d.getString("type"));
            r.setStatus(d.getString("status"));
            r.setSubtitle(d.getString("subtitle"));
            r.setBody(d.getString("body"));

            Boolean arch = d.getBoolean("archived");
            r.setArchived(arch != null && arch);

            Object raw = d.get("createdAt");
            if (raw instanceof com.google.firebase.Timestamp) {
                r.setCreatedAt((com.google.firebase.Timestamp) raw);
            } else if (raw instanceof Long) {
                r.setCreatedAt(new com.google.firebase.Timestamp(new java.util.Date((Long) raw)));
            } else if (raw instanceof java.util.Date) {
                r.setCreatedAt(new com.google.firebase.Timestamp((java.util.Date) raw));
            } else {
                r.setCreatedAt(null);
            }

            list.add(r);
        }

        // сортировка по createdAt DESC (на случай, если временно убрали orderBy или он ещё без индекса)
        list.sort((a, b) -> {
            com.google.firebase.Timestamp ta = a.getCreatedAt(), tb = b.getCreatedAt();
            if (ta == null && tb == null) return 0;
            if (ta == null) return 1;
            if (tb == null) return -1;
            return tb.compareTo(ta);
        });

        return list;
    }

}
