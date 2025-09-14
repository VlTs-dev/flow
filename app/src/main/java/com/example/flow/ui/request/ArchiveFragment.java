package com.example.flow.ui.request;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.flow.R;
import com.example.flow.data.model.Request;
import com.example.flow.databinding.FragmentArchiveBinding;
import com.example.flow.databinding.ItemRequestBinding;
import com.example.flow.viewmodel.AuthViewModel;
import com.example.flow.viewmodel.RequestViewModel;
import com.google.android.material.divider.MaterialDividerItemDecoration;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class ArchiveFragment extends Fragment {

    private FragmentArchiveBinding b;
    private RequestViewModel rvm;
    private AuthViewModel avm;
    private final Adapter adapter = new Adapter();
    private boolean isAdmin = false;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentArchiveBinding.inflate(inflater, container, false);
        rvm = new ViewModelProvider(requireActivity()).get(RequestViewModel.class);
        avm = new ViewModelProvider(requireActivity()).get(AuthViewModel.class);

        b.rvArchive.setLayoutManager(new LinearLayoutManager(getContext()));
        b.rvArchive.setAdapter(adapter);

        MaterialDividerItemDecoration div =
                new MaterialDividerItemDecoration(requireContext(), RecyclerView.VERTICAL);
        div.setLastItemDecorated(false);
        b.rvArchive.addItemDecoration(div);

        adapter.setOnClick(r -> {
            Bundle a = new Bundle();
            a.putString("requestId", r.getId());
            NavHostFragment.findNavController(this).navigate(R.id.requestDetailsFragment, a);
        });

        b.etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                rvm.setArchiveFilter(s == null ? "" : s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        String uid = avm.uid();
        if (uid != null) {
            FirebaseFirestore.getInstance().collection("users").document(uid).get()
                    .addOnSuccessListener(doc -> {
                        String position = doc.getString("position");
                        isAdmin = position != null &&
                                (position.equalsIgnoreCase("Admin") || position.equalsIgnoreCase("Администратор"));

                        // Подписываемся ОДИН раз на поток архива (VM кэширует и фильтрует)
                        rvm.archiveUi(isAdmin, uid).observe(getViewLifecycleOwner(), adapter::submit);

                        // Разрешаем свайп-удаление в архиве тоже (если админ)
                        if (isAdmin) attachSwipeToDelete(b.rvArchive);
                    });
        }
        return b.getRoot();
    }

    private void attachSwipeToDelete(RecyclerView rv) {
        ItemTouchHelper ith = new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0,
                ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override public boolean onMove(@NonNull RecyclerView recyclerView,
                                            @NonNull RecyclerView.ViewHolder viewHolder,
                                            @NonNull RecyclerView.ViewHolder target) { return false; }

            @Override public void onSwiped(@NonNull RecyclerView.ViewHolder vh, int dir) {
                int pos = vh.getBindingAdapterPosition();
                Request item = adapter.getItem(pos);
                new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                        .setTitle("Удалить заявку?")
                        .setMessage("Действие необратимо.")
                        .setPositiveButton("Удалить", (d, w) -> {
                            FirebaseFirestore.getInstance().collection("requests")
                                    .document(item.getId()).delete()
                                    .addOnFailureListener(e ->
                                            Toast.makeText(getContext(), "Ошибка: " + e.getMessage(), Toast.LENGTH_LONG).show());
                        })
                        .setNegativeButton("Отмена", (d, w) -> adapter.notifyItemChanged(pos))
                        .show();
            }
        });
        ith.attachToRecyclerView(rv);
    }

    @Override public void onDestroyView() {
        b = null;
        super.onDestroyView();
    }

    // ---- адаптер ----
    static class Adapter extends RecyclerView.Adapter<Adapter.VH> {
        interface OnClick { void onClick(Request r); }
        private final List<Request> data = new ArrayList<>();
        private OnClick onClick;

        void submit(List<Request> list){ data.clear(); if(list!=null) data.addAll(list); notifyDataSetChanged(); }
        void setOnClick(OnClick c){ onClick = c; }
        Request getItem(int position){ return data.get(position); }

        static class VH extends RecyclerView.ViewHolder {
            final ItemRequestBinding b;
            VH(ItemRequestBinding b){ super(b.getRoot()); this.b = b; }
        }

        @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int v) {
            return new VH(ItemRequestBinding.inflate(LayoutInflater.from(p.getContext()), p, false));
        }

        @Override public void onBindViewHolder(@NonNull VH h, int i) {
            Request r = data.get(i);
            h.b.tvTitle.setText(r.getType());
            h.b.tvSubtitle.setText(r.getSubtitle());
            h.b.tvStatus.setText(r.getStatus() == null ? "—" : r.getStatus());
            h.itemView.setOnClickListener(v -> { if (onClick != null) onClick.onClick(r); });
        }

        @Override public int getItemCount() { return data.size(); }
    }
}
