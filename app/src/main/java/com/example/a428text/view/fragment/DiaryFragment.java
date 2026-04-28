package com.example.a428text.view.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.a428text.LoveStationApp;
import com.example.a428text.databinding.FragmentDiaryBinding;
import com.example.a428text.view.adapter.DiaryAdapter;
import com.example.a428text.viewmodel.DiaryViewModel;

public class DiaryFragment extends Fragment {

    private FragmentDiaryBinding binding;
    private DiaryViewModel vm;
    private DiaryAdapter adapter;
    private long userId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDiaryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        userId = ((LoveStationApp) requireActivity().getApplication()).getRepository()
                .getSessionManager().getUserId();
        vm = new ViewModelProvider(this).get(DiaryViewModel.class);
        adapter = new DiaryAdapter(e -> new AlertDialog.Builder(requireContext())
                .setTitle("删除这篇日记？")
                .setPositiveButton("删除", (d, w) -> vm.remove(e))
                .setNegativeButton(android.R.string.cancel, null)
                .show());
        binding.recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recycler.setAdapter(adapter);
        vm.entries(userId).observe(getViewLifecycleOwner(), adapter::submitList);
        binding.fabAdd.setOnClickListener(v -> showDiaryDialog());
    }

    private void showDiaryDialog() {
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        layout.setPadding(pad, pad, pad, 0);
        EditText title = new EditText(requireContext());
        title.setHint(com.example.a428text.R.string.diary_title_hint);
        EditText content = new EditText(requireContext());
        content.setHint(com.example.a428text.R.string.diary_content_hint);
        content.setMinLines(4);
        layout.addView(title);
        layout.addView(content);
        new AlertDialog.Builder(requireContext())
                .setTitle("写日记")
                .setView(layout)
                .setPositiveButton(android.R.string.ok, (d, w) -> {
                    String t = title.getText() != null ? title.getText().toString().trim() : "";
                    String c = content.getText() != null ? content.getText().toString().trim() : "";
                    if (t.isEmpty()) {
                        Toast.makeText(requireContext(), "请填写标题", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    vm.add(userId, t, c.isEmpty() ? " " : c);
                    Toast.makeText(requireContext(), "已保存", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
