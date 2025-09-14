package com.example.flow.viewmodel;


import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class ProfileViewModel extends ViewModel {
    private final MutableLiveData<FirebaseUser> _user = new MutableLiveData<>();
    public LiveData<FirebaseUser> user = _user;

    public void load() {
        _user.setValue(FirebaseAuth.getInstance().getCurrentUser());
    }

    public void logout() {
        FirebaseAuth.getInstance().signOut();
        load();
    }
}

