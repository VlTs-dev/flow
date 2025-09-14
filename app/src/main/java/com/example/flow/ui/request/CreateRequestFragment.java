package com.example.flow.ui.request;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.example.flow.data.model.Request;
import com.example.flow.databinding.FragmentCreateRequestBinding;
import com.example.flow.viewmodel.AuthViewModel;
import com.example.flow.viewmodel.RequestViewModel;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class CreateRequestFragment extends Fragment {

    private FragmentCreateRequestBinding b;
    private RequestViewModel rvm;
    private AuthViewModel avm;

    private final SimpleDateFormat df = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentCreateRequestBinding.inflate(inflater, container, false);
        rvm = new ViewModelProvider(requireActivity()).get(RequestViewModel.class);
        avm = new ViewModelProvider(requireActivity()).get(AuthViewModel.class);

        // переключатель «Это отпуск»
        b.swVacation.setOnCheckedChangeListener((v, checked) ->
                b.groupVacation.setVisibility(checked ? View.VISIBLE : View.GONE));

        // выбор дат
        b.inputStart.setOnClickListener(v -> pickDate(b.inputStart));
        b.inputEnd.setOnClickListener(v -> pickDate(b.inputEnd));

        // отправка
        b.btnSend.setOnClickListener(v -> send());

        return b.getRoot();
    }

    @Override
    public void onDestroyView() {
        b = null;
        super.onDestroyView();
    }

    private void pickDate(TextView tv) {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(requireContext(), (view, y, m, d) -> {
            Calendar sel = Calendar.getInstance(); sel.set(y, m, d, 0, 0, 0);
            tv.setText(df.format(sel.getTime()));
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void send() {
        // 1) валидация названия
        String title = text(b.inputTitle.getText());
        if (title.isEmpty()) {
            b.tilTitle.setError("Введите название заявки");
            return;
        } else {
            b.tilTitle.setError(null);
        }

        // 2) валидация отпуска (если включён)
        boolean isVacation = b.swVacation.isChecked();
        String start = text(b.inputStart.getText());
        String end   = text(b.inputEnd.getText());
        if (isVacation) {
            if (start.isEmpty() || end.isEmpty()) {
                toast("Укажите даты отпуска");
                return;
            }
            // необязательная доп-проверка: end >= start
            try {
                if (df.parse(end).before(df.parse(start))) {
                    toast("Последний день не может быть раньше первого");
                    return;
                }
            } catch (ParseException ignored) {}
        }

        // 3) авторизация
        String uid = avm.uid();
        if (uid == null) { toast("Не авторизовано"); return; }

        // 4) сбор заявки
        Request r = new Request();
        r.setUserId(uid);
        r.setType(title);                 // теперь «type» = произвольное название заявки
        r.setStatus("В обработке");
        r.setArchived(false);
        // createdAt проставим на сервере в репозитории

        String body = text(b.inputBody.getText());
        if (isVacation) {
            r.setSubtitle("Отпуск: " + start + " — " + end);
            // если описание заполнено — добавим ниже дат
            if (!body.isEmpty()) {
                r.setBody("Первый день: " + start +
                        "\nПоследний день: " + end +
                        "\n\n" + body);
            } else {
                r.setBody("Первый день: " + start +
                        "\nПоследний день: " + end);
            }
        } else {
            r.setSubtitle(title); // чтобы в списке был подзаголовок, можно дублировать title
            r.setBody(body);
        }

        // 5) отправка
        b.btnSend.setEnabled(false);
        rvm.create(r).observe(getViewLifecycleOwner(), ok -> {
            b.btnSend.setEnabled(true);
            toast(ok ? "Заявка отправлена" : "Ошибка отправки");
            if (ok) NavHostFragment.findNavController(this).navigateUp();
        });
    }

    private String text(CharSequence cs) { return cs == null ? "" : cs.toString().trim(); }
    private void toast(String m) { Toast.makeText(getContext(), m, Toast.LENGTH_SHORT).show(); }
}
