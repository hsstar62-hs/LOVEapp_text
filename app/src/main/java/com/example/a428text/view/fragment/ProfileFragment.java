package com.example.a428text.view.fragment;

import android.content.Intent;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.a428text.BuildConfig;
import com.example.a428text.LoveStationApp;
import com.example.a428text.R;
import com.example.a428text.databinding.FragmentProfileBinding;
import com.example.a428text.model.entity.User;
import com.example.a428text.model.util.ThemePreferences;
import com.example.a428text.view.auth.LoginActivity;
import com.example.a428text.viewmodel.ProfileViewModel;
import com.google.android.material.snackbar.Snackbar;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private ProfileViewModel vm;
    private long userId;
    private ObjectAnimator glowMe;
    private ObjectAnimator glowTa;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        vm = new ViewModelProvider(this).get(ProfileViewModel.class);
        userId = ((LoveStationApp) requireActivity().getApplication()).getRepository()
                .getSessionManager().getUserId();

        binding.textVersion.setText(getString(R.string.version_label_fmt, BuildConfig.VERSION_NAME));
        binding.inputBroker.setText(vm.getBrokerUri());
        vm.getUser().observe(getViewLifecycleOwner(), this::bindUser);
        vm.loadUser(userId);

        setupThemeRadios();
        setupBreathingAvatars();

        binding.btnSaveProfile.setOnClickListener(v -> {
            String nick = binding.inputNickname.getText() != null
                    ? binding.inputNickname.getText().toString().trim() : "";
            String partner = binding.inputPartner.getText() != null
                    ? binding.inputPartner.getText().toString().trim() : "";
            vm.saveProfile(userId, nick, partner);
            Snackbar.make(binding.getRoot(), R.string.snackbar_profile_saved, Snackbar.LENGTH_SHORT).show();
        });
        binding.btnSaveBroker.setOnClickListener(v -> {
            String uri = binding.inputBroker.getText() != null
                    ? binding.inputBroker.getText().toString().trim() : "";
            if (!uri.isEmpty()) {
                vm.saveBrokerUri(uri);
                Snackbar.make(binding.getRoot(), R.string.snackbar_broker_saved, Snackbar.LENGTH_SHORT).show();
            }
        });
        binding.btnLogout.setOnClickListener(v -> {
            vm.logout();
            Intent i = new Intent(requireContext(), LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            requireActivity().finish();
        });
    }

    private void setupThemeRadios() {
        binding.themeGroup.setOnCheckedChangeListener(null);
        int mode = ThemePreferences.getStoredMode(requireContext());
        if (mode == AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM) {
            binding.radioThemeSystem.setChecked(true);
        } else if (mode == AppCompatDelegate.MODE_NIGHT_NO) {
            binding.radioThemeLight.setChecked(true);
        } else {
            binding.radioThemeDark.setChecked(true);
        }
        binding.themeGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == -1) {
                return;
            }
            int newMode;
            if (checkedId == R.id.radio_theme_system) {
                newMode = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
            } else if (checkedId == R.id.radio_theme_light) {
                newMode = AppCompatDelegate.MODE_NIGHT_NO;
            } else if (checkedId == R.id.radio_theme_dark) {
                newMode = AppCompatDelegate.MODE_NIGHT_YES;
            } else {
                return;
            }
            if (newMode == ThemePreferences.getStoredMode(requireContext())) {
                return;
            }
            ThemePreferences.saveAndApply(requireContext(), newMode);
            requireActivity().recreate();
        });
    }

    private void bindUser(User user) {
        if (user == null) return;
        binding.textUsername.setText(getString(R.string.profile_account_fmt, user.getUsername()));
        binding.inputNickname.setText(user.getNickname());
        binding.inputPartner.setText(user.getPartnerName());
        binding.avatarMe.setText(pickAvatarText(user.getNickname(), "我"));
        binding.avatarTa.setText(pickAvatarText(user.getPartnerName(), "Ta"));
    }

    private void setupBreathingAvatars() {
        glowMe = buildGlow(binding.glowMe);
        glowTa = buildGlow(binding.glowTa);
        glowTa.setStartDelay(350L);
    }

    private static ObjectAnimator buildGlow(View v) {
        PropertyValuesHolder sx = PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, 1.18f);
        PropertyValuesHolder sy = PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, 1.18f);
        PropertyValuesHolder a = PropertyValuesHolder.ofFloat(View.ALPHA, 0.55f, 0.0f);
        ObjectAnimator anim = ObjectAnimator.ofPropertyValuesHolder(v, sx, sy, a);
        anim.setDuration(1800L);
        anim.setRepeatCount(ObjectAnimator.INFINITE);
        anim.setRepeatMode(ObjectAnimator.RESTART);
        return anim;
    }

    private static String pickAvatarText(String name, String fallback) {
        if (name == null) return fallback;
        String t = name.trim();
        if (t.isEmpty()) return fallback;
        return t.substring(0, 1);
    }

    @Override
    public void onResume() {
        super.onResume();
        vm.loadUser(userId);
        if (glowMe != null) glowMe.start();
        if (glowTa != null) glowTa.start();
    }

    @Override
    public void onPause() {
        super.onPause();
        if (glowMe != null) glowMe.cancel();
        if (glowTa != null) glowTa.cancel();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
