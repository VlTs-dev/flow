package com.example.flow;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.example.flow.databinding.ActivityMainBinding;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding b;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        NavHostFragment host = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);
        NavController nav = host.getNavController();

        NavigationUI.setupWithNavController(b.bottomNav, nav);

        // без Set.of(...) — совместимо с Java 8
        Set<Integer> hideOn = new HashSet<>(Arrays.asList(
                R.id.loginFragment,
                R.id.registerFragment,
                R.id.createRequestFragment,
                R.id.requestDetailsFragment
        ));
        nav.addOnDestinationChangedListener((c, dest, args) ->
                b.bottomNav.setVisibility(hideOn.contains(dest.getId()) ? View.GONE : View.VISIBLE));
    }
}
