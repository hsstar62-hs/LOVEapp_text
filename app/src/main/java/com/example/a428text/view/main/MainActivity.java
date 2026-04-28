package com.example.a428text.view.main;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.AccelerateDecelerateInterpolator;
import java.util.Calendar;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.a428text.LoveStationApp;
import com.example.a428text.R;
import com.example.a428text.databinding.ActivityMainBinding;
import com.example.a428text.view.auth.LoginActivity;
import com.example.a428text.view.fragment.AlbumFragment;
import com.example.a428text.view.fragment.AnniversaryFragment;
import com.example.a428text.view.fragment.DiaryFragment;
import com.example.a428text.view.fragment.HealthFragment;
import com.example.a428text.view.fragment.ProfileFragment;

public class MainActivity extends AppCompatActivity {

    private static final String STATE_SELECTED_NAV = "selected_nav";
    private static final long MESSAGE_INTERVAL_MS = 3600L;

    private ActivityMainBinding binding;
    private Handler warmHandler;
    private String[] warmMessages;
    private int warmMessageIndex = 0;
    private final Runnable messageRunnable = new Runnable() {
        @Override
        public void run() {
            if (binding == null || warmMessages == null || warmMessages.length == 0) {
                return;
            }
            warmMessageIndex = (warmMessageIndex + 1) % warmMessages.length;
            binding.warmMessage.animate().alpha(0f).translationY(10f).setDuration(180L)
                    .withEndAction(() -> {
                        if (binding == null) {
                            return;
                        }
                        binding.warmMessage.setText(warmMessages[warmMessageIndex]);
                        binding.warmMessage.setTranslationY(10f);
                        binding.warmMessage.animate()
                                .alpha(1f)
                                .translationY(0f)
                                .setDuration(240L)
                                .start();
                    })
                    .start();
            warmHandler.postDelayed(this, MESSAGE_INTERVAL_MS);
        }
    };

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!((LoveStationApp) getApplication()).getRepository().getSessionManager().isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        EdgeToEdge.enable(this);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        warmHandler = new Handler(Looper.getMainLooper());
        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        binding.toolbar.setTitle(R.string.app_name);
        updateToolbarSubtitle();
        setupWarmHeader();

        binding.bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            Fragment target;
            if (id == R.id.nav_album) {
                target = new AlbumFragment();
            } else if (id == R.id.nav_anniversary) {
                target = new AnniversaryFragment();
            } else if (id == R.id.nav_diary) {
                target = new DiaryFragment();
            } else if (id == R.id.nav_health) {
                target = new HealthFragment();
            } else if (id == R.id.nav_profile) {
                target = new ProfileFragment();
            } else {
                return false;
            }
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, target)
                    .commit();
            return true;
        });

        if (savedInstanceState == null) {
            binding.bottomNav.setSelectedItemId(R.id.nav_album);
        } else {
            binding.bottomNav.setSelectedItemId(
                    savedInstanceState.getInt(STATE_SELECTED_NAV, R.id.nav_album));
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_SELECTED_NAV, binding.bottomNav.getSelectedItemId());
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateToolbarSubtitle();
        warmHandler.removeCallbacks(messageRunnable);
        warmHandler.postDelayed(messageRunnable, MESSAGE_INTERVAL_MS);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (warmHandler != null) {
            warmHandler.removeCallbacks(messageRunnable);
        }
    }

    private void updateToolbarSubtitle() {
        String nick = ((LoveStationApp) getApplication()).getRepository()
                .getSessionManager().getNickname();
        if (nick != null && !nick.isEmpty()) {
            binding.toolbar.setSubtitle(getString(R.string.main_subtitle_fmt, nick));
        } else {
            binding.toolbar.setSubtitle(R.string.main_subtitle_default);
        }
    }

    private void setupWarmHeader() {
        warmMessages = getResources().getStringArray(R.array.daily_quotes);
        warmMessageIndex = pickDailyIndex(warmMessages.length);
        binding.warmMessage.setText(warmMessages[warmMessageIndex]);

        binding.warmHeader.setOnClickListener(v -> {
            if (warmMessages == null || warmMessages.length == 0) return;
            warmMessageIndex = (warmMessageIndex + 1) % warmMessages.length;
            binding.warmMessage.setText(warmMessages[warmMessageIndex]);
        });

        binding.warmHeader.setAlpha(0f);
        binding.warmHeader.setTranslationY(22f);
        binding.warmHeader.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(420L)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .start();

        binding.warmIcon.animate()
                .rotationBy(360f)
                .setDuration(9000L)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .withEndAction(this::loopWarmIcon)
                .start();

        binding.warmIcon.animate()
                .scaleX(1.08f)
                .scaleY(1.08f)
                .setDuration(900L)
                .withEndAction(() -> {
                    if (binding == null) {
                        return;
                    }
                    binding.warmIcon.animate().scaleX(1f).scaleY(1f).setDuration(900L).start();
                })
                .start();
    }

    private void loopWarmIcon() {
        if (binding == null) {
            return;
        }
        binding.warmIcon.animate()
                .rotationBy(360f)
                .setDuration(9000L)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .withEndAction(this::loopWarmIcon)
                .start();
    }

    private static int pickDailyIndex(int size) {
        if (size <= 0) return 0;
        Calendar c = Calendar.getInstance();
        int day = c.get(Calendar.DAY_OF_YEAR);
        return Math.abs(day) % size;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (warmHandler != null) {
            warmHandler.removeCallbacks(messageRunnable);
        }
        binding = null;
    }
}
