package com.example.flow.viewmodel;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.flow.data.firebase.FirebaseAuthManager;
import com.example.flow.data.model.User;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuthException;

public class AuthViewModel extends ViewModel {

    private final FirebaseAuthManager auth = new FirebaseAuthManager();

    private final MutableLiveData<Boolean> _inProgress = new MutableLiveData<>(false);
    private final MutableLiveData<String>  _error      = new MutableLiveData<>(null);
    private final MutableLiveData<Boolean> _success    = new MutableLiveData<>(false);

    public LiveData<Boolean> inProgress = _inProgress;
    public LiveData<String>  error      = _error;
    public LiveData<Boolean> success    = _success;

    public void login(String email, String pass) {
        _inProgress.setValue(true);
        auth.login(email, pass).addOnCompleteListener((Task<AuthResult> t) -> {
            _inProgress.setValue(false);
            if (t.isSuccessful()) {
                _success.setValue(true);
                _error.setValue(null);
            } else {
                String msg = prettyAuthError(t.getException());
                Log.e("AuthViewModel", "Login failed: " + msg, t.getException());
                _success.setValue(false);
                _error.setValue(msg);
            }
        });
    }

    public void register(String email, String pass, String name, String surname, String position) {
        _inProgress.setValue(true);
        auth.register(email, pass).addOnCompleteListener((Task<AuthResult> t) -> {
            if (!t.isSuccessful()) {
                _inProgress.setValue(false);
                String msg = prettyAuthError(t.getException());
                Log.e("AuthViewModel", "Register failed: " + msg, t.getException());
                _success.setValue(false);
                _error.setValue(msg);
                return;
            }
            String uid = auth.currentUid();
            if (uid == null) {
                _inProgress.setValue(false);
                _success.setValue(false);
                _error.setValue("Не удалось получить uid после регистрации.");
                return;
            }
            User user = new User(uid, name, surname, email, position);
            auth.saveUserProfileTask(user)
                    .addOnSuccessListener(v -> {
                        _inProgress.setValue(false);
                        _success.setValue(true);
                        _error.setValue(null);
                    })
                    .addOnFailureListener(e -> {
                        _inProgress.setValue(false);
                        _success.setValue(false);
                        _error.setValue("Не удалось сохранить профиль: " + e.getMessage());
                    });
        });
    }

    private String prettyAuthError(Exception ex) {
        if (ex instanceof FirebaseAuthException) {
            String code = ((FirebaseAuthException) ex).getErrorCode();
            switch (code) {
                case "ERROR_INVALID_EMAIL": return "Неверный формат почты.";
                case "ERROR_USER_NOT_FOUND": return "Пользователь не найден.";
                case "ERROR_WRONG_PASSWORD": return "Неверный пароль.";
                case "ERROR_USER_DISABLED": return "Аккаунт отключён.";
                case "ERROR_NETWORK_REQUEST_FAILED": return "Сетевая ошибка. Проверьте интернет.";
                case "ERROR_TOO_MANY_REQUESTS": return "Слишком много попыток. Повторите позже.";
                case "ERROR_EMAIL_ALREADY_IN_USE": return "Почта уже используется.";
                case "ERROR_WEAK_PASSWORD": return "Слабый пароль (минимум 6 символов).";
                case "ERROR_OPERATION_NOT_ALLOWED": return "Метод входа отключён в консоли Firebase.";
                default: return code + (ex.getMessage()!=null ? (": " + ex.getMessage()) : "");
            }
        }
        return ex != null ? ex.getMessage() : "Ошибка авторизации";
    }


    public String uid() { return auth.currentUid(); }

    public void logout() {
        auth.logout();
        _success.setValue(false);
    }
}
