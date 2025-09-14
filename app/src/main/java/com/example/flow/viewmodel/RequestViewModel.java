package com.example.flow.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.flow.data.model.Request;
import com.example.flow.data.repository.RequestRepository;
import com.google.android.gms.tasks.Task;

import java.util.ArrayList;
import java.util.List;

public class RequestViewModel extends ViewModel {
    private final RequestRepository repo = new RequestRepository();

    private final MutableLiveData<String> archiveFilter = new MutableLiveData<>("");
    private final MediatorLiveData<List<Request>> archiveUi = new MediatorLiveData<>();
    private LiveData<List<Request>> archiveSource;

    public LiveData<List<Request>> processing(boolean isAdmin, String userId) {
        return repo.processingStream(isAdmin, userId);
    }

    /** Подписка на архив (один раз) + локальная фильтрация. */
    public LiveData<List<Request>> archiveUi(boolean isAdmin, String userId) {
        if (archiveSource == null) {
            archiveSource = repo.archiveStream(isAdmin, userId);
            archiveUi.addSource(archiveSource, list -> combine(list, archiveFilter.getValue()));
            archiveUi.addSource(archiveFilter, f -> combine(archiveSource.getValue(), f));
        }
        return archiveUi;
    }

    public void setArchiveFilter(String f) {
        archiveFilter.setValue(f == null ? "" : f);
    }

    public LiveData<Boolean> create(Request r) {
        MutableLiveData<Boolean> ld = new MutableLiveData<>(false);
        repo.create(r).addOnSuccessListener(v -> ld.postValue(true))
                .addOnFailureListener(e -> ld.postValue(false));
        return ld;
    }

    public LiveData<Boolean> archiveById(String id) {
        MutableLiveData<Boolean> ld = new MutableLiveData<>(false);
        repo.archive(id).addOnSuccessListener(v -> ld.postValue(true))
                .addOnFailureListener(e -> ld.postValue(false));
        return ld;
    }

    @Override protected void onCleared() {
        repo.clear();
    }

    private void combine(List<Request> list, String f) {
        if (list == null) { archiveUi.setValue(null); return; }
        if (f == null || f.isEmpty()) { archiveUi.setValue(list); return; }
        String ff = f.toLowerCase();
        List<Request> out = new ArrayList<>();
        for (Request r : list) {
            if ((r.getType()!=null && r.getType().toLowerCase().contains(ff)) ||
                    (r.getBody()!=null && r.getBody().toLowerCase().contains(ff)) ||
                    (r.getSubtitle()!=null && r.getSubtitle().toLowerCase().contains(ff))) {
                out.add(r);
            }
        }
        archiveUi.setValue(out);
    }
}
