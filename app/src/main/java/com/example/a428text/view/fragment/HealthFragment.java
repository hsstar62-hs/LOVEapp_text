package com.example.a428text.view.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.a428text.LoveStationApp;
import com.example.a428text.databinding.FragmentHealthBinding;
import com.example.a428text.view.adapter.HealthAdapter;
import com.example.a428text.viewmodel.HealthViewModel;

public class HealthFragment extends Fragment {

    private FragmentHealthBinding binding;
    private HealthViewModel vm;
    private HealthAdapter adapter;
    private long userId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentHealthBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        userId = ((LoveStationApp) requireActivity().getApplication()).getRepository()
                .getSessionManager().getUserId();
        vm = new ViewModelProvider(this).get(HealthViewModel.class);
        adapter = new HealthAdapter();
        binding.recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recycler.setNestedScrollingEnabled(false);
        binding.recycler.setAdapter(adapter);
        vm.records(userId).observe(getViewLifecycleOwner(), adapter::submitList);
        vm.getMqttStatus().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null && !msg.isEmpty()) {
                binding.mqttHint.setText(msg);
                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show();
            }
        });
        binding.btnSaveLocal.setOnClickListener(v -> {
            int steps = parseInt(binding.inputSteps.getText() != null ? binding.inputSteps.getText().toString() : "0");
            int heart = parseInt(binding.inputHeart.getText() != null ? binding.inputHeart.getText().toString() : "0");
            vm.saveLocal(userId, steps, heart);
            Toast.makeText(requireContext(), "已保存到本地", Toast.LENGTH_SHORT).show();
        });
        binding.btnSyncMqtt.setOnClickListener(v -> {
            int steps = parseInt(binding.inputSteps.getText() != null ? binding.inputSteps.getText().toString() : "0");
            int heart = parseInt(binding.inputHeart.getText() != null ? binding.inputHeart.getText().toString() : "0");
            vm.saveAndPublishMqtt(userId, steps, heart);
        });
    }

    private static int parseInt(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return 0;
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
