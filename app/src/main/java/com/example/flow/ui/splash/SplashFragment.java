package com.example.flow.ui.splash;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.google.firebase.auth.FirebaseAuth;

/** Мгновенная проверка авторизации и редирект. */
public class SplashFragment extends Fragment {

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        // простой пустой View — экран почти не виден
        return new View(requireContext());
    }

    @Override
    public void onResume() {
        super.onResume();
        FirebaseAuth auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() != null) {
            // уже авторизован — сразу в Home
            NavHostFragment.findNavController(this)
                    .navigate(com.example.flow.R.id.action_splash_to_home);
        } else {
            // нет сессии — на логин
            NavHostFragment.findNavController(this)
                    .navigate(com.example.flow.R.id.action_splash_to_login);
        }
    }
}
