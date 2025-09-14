package com.example.flow.ui.profile;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.example.flow.R;
import com.example.flow.databinding.FragmentProfileBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Locale;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding b;
    private final FirebaseAuth auth = FirebaseAuth.getInstance();
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentProfileBinding.inflate(inflater, container, false);

        // Загрузим профиль текущего пользователя
        if (auth.getCurrentUser() != null) {
            String uid = auth.getCurrentUser().getUid();
            db.collection("users").document(uid).get()
                    .addOnSuccessListener(doc -> {
                        String name       = safe(doc.getString("name"));
                        String surname    = safe(doc.getString("surname"));
                        String email      = safe(doc.getString("email"));
                        String position   = safe(doc.getString("position"));
                        String employeeId = safe(doc.getString("employeeId"));

                        String full = (name + " " + surname).trim();
                        b.tvFullName.setText(full.isEmpty() ? "—" : full);
                        b.tvEmail.setText(email.isEmpty() ? "—" : email);
                        b.tvPosition.setText(position.isEmpty() ? "—" : position);


                        // Инициалы в «аватар»
                        String initials = "";
                        if (!name.isEmpty()) initials += name.substring(0,1).toUpperCase(Locale.getDefault());
                        if (!surname.isEmpty()) initials += surname.substring(0,1).toUpperCase(Locale.getDefault());
                        if (b.tvAvatar != null) b.tvAvatar.setText(initials.isEmpty() ? "?" : initials);
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(getContext(), "Ошибка профиля: " + e.getMessage(),
                                    Toast.LENGTH_LONG).show());
        }

        // Выход из аккаунта и возврат на login с очисткой стека
        b.btnLogout.setOnClickListener(v -> {
            auth.signOut();
            Toast.makeText(getContext(), "Вы вышли из аккаунта", Toast.LENGTH_SHORT).show();

            // Сбросить весь back stack и перейти на Splash
            androidx.navigation.NavOptions opts = new androidx.navigation.NavOptions.Builder()
                    .setPopUpTo(R.id.nav_graph, true) // очистить весь стек
                    .build();
            NavHostFragment.findNavController(this)
                    .navigate(R.id.splashFragment, null, opts);
        });


        return b.getRoot();
    }

    @Override
    public void onDestroyView() {
        b = null;
        super.onDestroyView();
    }

    private static String safe(String s) { return s == null ? "" : s.trim(); }
}
