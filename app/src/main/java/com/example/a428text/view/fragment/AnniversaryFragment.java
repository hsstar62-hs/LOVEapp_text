package com.example.a428text.view.fragment;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.a428text.LoveStationApp;
import com.example.a428text.databinding.FragmentAnniversaryBinding;
import com.example.a428text.model.entity.Anniversary;
import com.example.a428text.view.adapter.AnniversaryAdapter;
import com.example.a428text.viewmodel.AnniversaryViewModel;

import java.util.Calendar;

public class AnniversaryFragment extends Fragment {

    private FragmentAnniversaryBinding binding;
    private AnniversaryViewModel vm;
    private AnniversaryAdapter adapter;
    private long userId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAnniversaryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        userId = ((LoveStationApp) requireActivity().getApplication()).getRepository()
                .getSessionManager().getUserId();
        vm = new ViewModelProvider(this).get(AnniversaryViewModel.class);
        adapter = new AnniversaryAdapter(a -> new AlertDialog.Builder(requireContext())
                .setTitle("删除该纪念日？")
                .setPositiveButton("删除", (d, w) -> vm.remove(a))
                .setNegativeButton(android.R.string.cancel, null)
                .show());
        binding.recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recycler.setAdapter(adapter);
        vm.items(userId).observe(getViewLifecycleOwner(), adapter::submitList);
        vm.countdown(userId).observe(getViewLifecycleOwner(), ui -> {
            if (ui == null) return;
            binding.textCountdownTag.setText(ui.tag);
            binding.textCountdownTitle.setText(ui.title);
            binding.textCountdownSubtitle.setText(ui.subtitle);
        });
        binding.fabAdd.setOnClickListener(v -> showAddDialog());
    }

    private void showAddDialog() {
        final EditText titleInput = new EditText(requireContext());
        titleInput.setHint(com.example.a428text.R.string.anniversary_title_hint);
        new AlertDialog.Builder(requireContext())
                .setTitle("新建纪念日")
                .setView(titleInput)
                .setPositiveButton("选日期", (d, w) -> {
                    String title = titleInput.getText() != null
                            ? titleInput.getText().toString().trim() : "";
                    if (title.isEmpty()) {
                        Toast.makeText(requireContext(), "请填写名称", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    pickDate(title);
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void pickDate(String title) {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(requireContext(), (view, year, month, dayOfMonth) -> {
            Calendar x = Calendar.getInstance();
            x.set(year, month, dayOfMonth, 0, 0, 0);
            x.set(Calendar.MILLISECOND, 0);
            vm.add(userId, title, x.getTimeInMillis());
            Toast.makeText(requireContext(), "已添加", Toast.LENGTH_SHORT).show();
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
