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
import com.example.flow.databinding.FragmentLoginBinding;
import com.example.flow.viewmodel.AuthViewModel;

public class LoginFragment extends Fragment {
    private FragmentLoginBinding b;
    private AuthViewModel vm;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentLoginBinding.inflate(inflater, container, false);
        vm = new ViewModelProvider(requireActivity()).get(AuthViewModel.class);

        // Кнопка «Войти»
        b.btnLogin.setOnClickListener(v -> tryLogin());

        // Кнопка «Регистрация»
        b.tvGoRegister.setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_loginFragment_to_registerFragment));

        // «Готово» на клавиатуре на поле пароля
        b.etPassword.setOnEditorActionListener((v, actionId, event) -> {
            boolean imeDone = actionId == EditorInfo.IME_ACTION_DONE;
            boolean enter = (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                    && event.getAction() == KeyEvent.ACTION_DOWN);
            if (imeDone || enter) { tryLogin(); return true; }
            return false;
        });
        // Подпишемся на состояние VM
        vm.inProgress.observe(getViewLifecycleOwner(), this::renderProgress);
        vm.error.observe(getViewLifecycleOwner(), err -> {
            if (err != null) Toast.makeText(getContext(), err, Toast.LENGTH_LONG).show();
        });
        vm.success.observe(getViewLifecycleOwner(), ok -> {
            if (Boolean.TRUE.equals(ok)) {
                // Навигация в Home — только после успешного входа
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_loginFragment_to_homeFragment);
            }
        });
        return b.getRoot();
    }
    @Override
    public void onDestroyView() {
        b = null;
        super.onDestroyView();
    }

    private void tryLogin() {
        String email = safeText(b.etEmail.getText());
        String pass  = safeText(b.etPassword.getText());

        boolean valid = true;

        if (TextUtils.isEmpty(email)) {
            b.tilEmail.setError("Введите почту");
            valid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            b.tilEmail.setError("Неверный формат почты");
            valid = false;
        } else {
            b.tilEmail.setError(null);
        }

        if (TextUtils.isEmpty(pass)) {
            b.tilPassword.setError("Введите пароль");
            valid = false;
        } else if (pass.length() < 6) {
            b.tilPassword.setError("Минимум 6 символов");
            valid = false;
        } else {
            b.tilPassword.setError(null);
        }

        if (!valid) return;

        vm.login(email, pass);
    }

    private void renderProgress(Boolean inProgress) {
        boolean p = Boolean.TRUE.equals(inProgress);
        b.progress.setVisibility(p ? View.VISIBLE : View.GONE);
        b.btnLogin.setEnabled(!p);
        b.etEmail.setEnabled(!p);
        b.etPassword.setEnabled(!p);
        b.tvGoRegister.setEnabled(!p);
    }

    private static String safeText(CharSequence cs) {
        return cs == null ? "" : cs.toString().trim();
    }
}
