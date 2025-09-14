package com.example.flow.ui.request;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.flow.data.model.Comment;
import com.example.flow.data.model.Request;
import com.example.flow.data.repository.CommentRepository;
import com.example.flow.databinding.FragmentRequestDetailsBinding;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Детали заявки:
 *  - иконка архива в заголовке (только для админа),
 *  - мгновенная смена статуса через Spinner (только для админа),
 *  - комментарии показывают Фамилию Имя • Должность вместо UID,
 *  - безопасное чтение createdAt.
 */
public class RequestDetailsFragment extends Fragment {

    private FragmentRequestDetailsBinding b;
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final FirebaseAuth auth = FirebaseAuth.getInstance();

    private boolean isAdmin = false;
    private String requestId;

    private ListenerRegistration requestReg;
    private final CommentRepository commentRepo = new CommentRepository();
    private CommentsAdapter commentsAdapter;

    private final SimpleDateFormat df = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
    private boolean suppressStatusCallback = true;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentRequestDetailsBinding.inflate(inflater, container, false);

        requestId = getArguments() != null ? getArguments().getString("requestId") : null;
        if (requestId == null) return b.getRoot();

        // роль
        if (auth.getCurrentUser() != null) {
            String uid = auth.getCurrentUser().getUid();
            db.collection("users").document(uid).get().addOnSuccessListener(doc -> {
                String position = doc.getString("position");
                isAdmin = position != null &&
                        (position.equalsIgnoreCase("Admin") || position.equalsIgnoreCase("Администратор"));
                setupAdminUi();
            });
        }

        // подписка на документ заявки
        requestReg = db.collection("requests").document(requestId)
                .addSnapshotListener((snap, e) -> {
                    if (e != null) { android.util.Log.e("ReqDetails","Listen failed", e); return; }
                    if (snap == null || !snap.exists() || b == null) return;
                    bind(mapRequest(snap));
                });

        // комментарии
        setupComments();

        // архив
        b.btnArchiveTop.setOnClickListener(v -> {
            if (!isAdmin) { toast("Недостаточно прав"); return; }
            db.collection("requests").document(requestId).update("archived", true)
                    .addOnSuccessListener(x -> {
                        toast("Перенесено в архив");
                        NavHostFragment.findNavController(this).navigateUp();
                    })
                    .addOnFailureListener(ex -> {
                        android.util.Log.e("ReqDetails","Archive failed",ex);
                        toast("Ошибка: " + ex.getMessage());
                    });
        });

        // мгновенная смена статуса
        b.spStatusAdmin.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(android.widget.AdapterView<?> parent, View view, int pos, long id) {
                if (!isAdmin) return;
                if (suppressStatusCallback) { suppressStatusCallback = false; return; }
                String newStatus = (String) parent.getItemAtPosition(pos);
                db.collection("requests").document(requestId).update("status", newStatus)
                        .addOnFailureListener(ex -> {
                            android.util.Log.e("ReqDetails","Update status failed",ex);
                            toast("Ошибка статуса: " + ex.getMessage());
                        });
            }
            @Override public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });

        return b.getRoot();
    }

    @Override
    public void onDestroyView() {
        if (requestReg != null) { requestReg.remove(); requestReg = null; }
        commentRepo.clear();
        b = null;
        super.onDestroyView();
    }

    private void setupAdminUi() {
        if (b == null) return;
        b.btnArchiveTop.setVisibility(isAdmin ? View.VISIBLE : View.GONE);

        if (isAdmin) {
            b.tvStatus.setVisibility(View.GONE);
            b.spStatusAdmin.setVisibility(View.VISIBLE);
            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    requireContext(),
                    android.R.layout.simple_spinner_dropdown_item,
                    new String[]{"В обработке","Одобрено","Отклонено","Отложено"}
            );
            b.spStatusAdmin.setAdapter(adapter);
        } else {
            b.tvStatus.setVisibility(View.VISIBLE);
            b.spStatusAdmin.setVisibility(View.GONE);
        }
    }

    private void bind(@NonNull Request r) {
        if (b == null) return;

        b.tvHeader.setText(nullOrDash(r.getType()));

        Timestamp ts = r.getCreatedAt();
        Date dt = ts != null ? ts.toDate() : null;
        b.tvCreated.setText("Дата создания заявки: " + (dt != null ? df.format(dt) : "—"));

        b.tvBody.setText(nullOrDash(r.getBody()));

        if (isAdmin) {
            suppressStatusCallback = true;
            if (b.spStatusAdmin.getAdapter() != null && r.getStatus() != null) {
                for (int i = 0; i < b.spStatusAdmin.getAdapter().getCount(); i++) {
                    String item = String.valueOf(b.spStatusAdmin.getAdapter().getItem(i));
                    if (r.getStatus().equalsIgnoreCase(item)) {
                        b.spStatusAdmin.setSelection(i, false);
                        break;
                    }
                }
            }
        } else {
            b.tvStatus.setText("Статус заявки: " + nullOrDash(r.getStatus()));
        }

        if (r.getUserId() != null && !r.getUserId().isEmpty()) {
            db.collection("users").document(r.getUserId()).get().addOnSuccessListener(u -> {
                String name = u.getString("name");
                String surname = u.getString("surname");
                String email = u.getString("email");
                String position = u.getString("position");

                String author = ((name != null ? name : "") + " " + (surname != null ? surname : "")).trim();
                if (author.isEmpty()) author = r.getUserId();
                if (email != null && !email.isEmpty()) author += "  <" + email + ">";
                b.tvAuthor.setText("Создал: " + author);
                b.tvAuthorPosition.setText(position == null || position.isEmpty()
                        ? "Должность: —" : "Должность: " + position);
            }).addOnFailureListener(ex -> {
                b.tvAuthor.setText("Создал: " + r.getUserId());
                b.tvAuthorPosition.setText("Должность: —");
            });
        } else {
            b.tvAuthor.setText("Создал: —");
            b.tvAuthorPosition.setText("Должность: —");
        }
    }

    @NonNull
    private Request mapRequest(@NonNull DocumentSnapshot d) {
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
        if (raw instanceof Timestamp) {
            r.setCreatedAt((Timestamp) raw);
        } else if (raw instanceof Long) {
            r.setCreatedAt(new Timestamp(new Date((Long) raw)));
        } else if (raw instanceof Date) {
            r.setCreatedAt(new Timestamp((Date) raw));
        } else {
            r.setCreatedAt(null);
        }
        return r;
    }

    private String nullOrDash(String s) { return (s == null || s.isEmpty()) ? "—" : s; }

    private void toast(String m) { Toast.makeText(getContext(), m, Toast.LENGTH_SHORT).show(); }

    // ===== Комментарии =====
    private void setupComments() {
        commentsAdapter = new CommentsAdapter(db);
        b.rvComments.setLayoutManager(new LinearLayoutManager(getContext()));
        b.rvComments.setAdapter(commentsAdapter);

        commentRepo.stream(requestId).observe(getViewLifecycleOwner(), list -> {
            commentsAdapter.submit(list);
            if (list != null && !list.isEmpty()) {
                b.rvComments.scrollToPosition(list.size() - 1);
            }
        });

        b.btnSendComment.setOnClickListener(v -> {
            String text = b.etComment.getText() == null ? "" : b.etComment.getText().toString().trim();
            if (text.isEmpty()) return;
            if (auth.getCurrentUser() == null) { toast("Не авторизовано"); return; }
            b.btnSendComment.setEnabled(false);
            commentRepo.add(requestId, auth.getCurrentUser().getUid(), text)
                    .addOnCompleteListener(t -> {
                        b.btnSendComment.setEnabled(true);
                        if (t.isSuccessful()) b.etComment.setText("");
                        else toast("Не удалось отправить");
                    });
        });
    }

    static class CommentsAdapter extends RecyclerView.Adapter<CommentsAdapter.VH> {
        private final java.util.List<Comment> data = new java.util.ArrayList<>();
        private final FirebaseFirestore db;
        private final Map<String, String> userCache = new HashMap<>(); // uid -> "Фамилия Имя • Должность"

        CommentsAdapter(FirebaseFirestore db) { this.db = db; }

        void submit(java.util.List<Comment> list) {
            data.clear();
            if (list != null) data.addAll(list);
            notifyDataSetChanged();
        }

        static class VH extends RecyclerView.ViewHolder {
            final android.widget.TextView tv;
            VH(android.widget.TextView v) { super(v); this.tv = v; }
        }

        @NonNull @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            android.widget.TextView tv = new android.widget.TextView(parent.getContext());
            int p = (int) (parent.getResources().getDisplayMetrics().density * 8);
            tv.setPadding(p, p, p, p);
            tv.setTextSize(14);
            return new VH(tv);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            Comment c = data.get(position);
            String when = (c.getCreatedAt() != null)
                    ? new SimpleDateFormat("dd.MM HH:mm", Locale.getDefault()).format(c.getCreatedAt().toDate())
                    : "—";
            String text = (c.getText() == null) ? "" : c.getText();

            String uid = c.getUserId();
            String header = "—";
            if (uid != null) {
                String cached = userCache.get(uid);
                if (cached != null) {
                    header = cached;
                } else {
                    db.collection("users").document(uid).get().addOnSuccessListener(u -> {
                        String name = safe(u.getString("name"));
                        String surname = safe(u.getString("surname"));
                        String pos = safe(u.getString("position"));
                        String fio = (surname + " " + name).trim();
                        String title = fio.isEmpty() ? uid : fio;
                        if (!pos.isEmpty()) title += " • " + pos;
                        userCache.put(uid, title);
                        holder.tv.setText(title + " — " + when + "\n" + text);
                    }).addOnFailureListener(e -> {
                        userCache.put(uid, uid);
                        holder.tv.setText(uid + " — " + when + "\n" + text);
                    });
                }
            }
            if (userCache.containsKey(uid)) {
                holder.tv.setText(userCache.get(uid) + " — " + when + "\n" + text);
            } else {
                holder.tv.setText(header + " — " + when + "\n" + text);
            }
        }

        @Override public int getItemCount() { return data.size(); }

        private static String safe(String s) { return s == null ? "" : s; }
    }
}
