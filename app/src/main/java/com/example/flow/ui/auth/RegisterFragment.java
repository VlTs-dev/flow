package com.example.flow.ui.auth;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.example.flow.R;
import com.example.flow.databinding.FragmentRegisterBinding;
import com.example.flow.viewmodel.AuthViewModel;

public class RegisterFragment extends Fragment {

    private FragmentRegisterBinding b;
    private AuthViewModel vm;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentRegisterBinding.inflate(inflater, container, false);
        vm = new ViewModelProvider(requireActivity()).get(AuthViewModel.class);

        // Регистрация
        b.btnRegister.setOnClickListener(v -> tryRegister());

        // Done на пароле -> регистрация
        b.etRegPassword.setOnEditorActionListener((v, actionId, event) -> {
            boolean imeDone = actionId == EditorInfo.IME_ACTION_DONE;
            boolean enter = (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                    && event.getAction() == KeyEvent.ACTION_DOWN);
            if (imeDone || enter) { tryRegister(); return true; }
            return false;
        });

        // Кнопка «назад к входу», если она есть в макете
        if (b.tvGoLogin != null) {
            b.tvGoLogin.setOnClickListener(v ->
                    NavHostFragment.findNavController(this)
                            .navigate(R.id.action_registerFragment_to_loginFragment));
        }

        // Подписки
        vm.inProgress.observe(getViewLifecycleOwner(), this::renderProgress);
        vm.error.observe(getViewLifecycleOwner(), err -> {
            if (err != null) Toast.makeText(getContext(), err, Toast.LENGTH_LONG).show();
        });
        vm.success.observe(getViewLifecycleOwner(), ok -> {
            if (Boolean.TRUE.equals(ok)) {
                // После успешной регистрации вернёмся на логин (или вверх)
                try {
                    NavHostFragment.findNavController(this)
                            .navigate(R.id.action_registerFragment_to_loginFragment);
                } catch (Exception e) {
                    NavHostFragment.findNavController(this).navigateUp();
                }
            }
        });

        return b.getRoot();
    }

    @Override
    public void onDestroyView() {
        b = null;
        super.onDestroyView();
    }

    private void tryRegister() {
        String email    = safe(b.etRegEmail.getText());
        String pass     = safe(b.etRegPassword.getText());
        String name     = safe(b.etName.getText());
        String surname  = safe(b.etSurname.getText());
        String position = safe(b.etPosition.getText());

        boolean valid = true;

        if (TextUtils.isEmpty(email)) {
            b.tilRegEmail.setError("Введите почту"); valid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            b.tilRegEmail.setError("Неверный формат почты"); valid = false;
        } else b.tilRegEmail.setError(null);

        if (TextUtils.isEmpty(pass)) {
            b.tilRegPassword.setError("Введите пароль"); valid = false;
        } else if (pass.length() < 6) {
            b.tilRegPassword.setError("Минимум 6 символов"); valid = false;
        } else b.tilRegPassword.setError(null);

        if (!valid) return;

        vm.register(email, pass, name, surname, position);
    }

    private void renderProgress(Boolean inProgress) {
        boolean p = Boolean.TRUE.equals(inProgress);
        b.progress.setVisibility(p ? View.VISIBLE : View.GONE);
        b.btnRegister.setEnabled(!p);
        b.etRegEmail.setEnabled(!p);
        b.etRegPassword.setEnabled(!p);
        b.etName.setEnabled(!p);
        b.etSurname.setEnabled(!p);
        b.etPosition.setEnabled(!p);
        if (b.tvGoLogin != null) b.tvGoLogin.setEnabled(!p);
    }

    private static String safe(CharSequence cs) {
        return cs == null ? "" : cs.toString().trim();
    }
}
