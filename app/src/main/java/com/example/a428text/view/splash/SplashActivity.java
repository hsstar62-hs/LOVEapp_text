package com.example.a428text.view.splash;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.AccelerateDecelerateInterpolator;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.a428text.LoveStationApp;
import com.example.a428text.databinding.ActivitySplashBinding;
import com.example.a428text.view.auth.LoginActivity;
import com.example.a428text.view.main.MainActivity;

public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 1800L;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable navigateRunnable = this::navigateNext;

    private ActivitySplashBinding binding;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.splashRoot, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        startWarmAnimations();
        handler.postDelayed(navigateRunnable, SPLASH_DELAY_MS);
    }

    private void startWarmAnimations() {
        binding.logoHeart.setScaleX(0.6f);
        binding.logoHeart.setScaleY(0.6f);
        binding.logoHeart.setAlpha(0f);
        binding.splashTitle.setTranslationY(28f);
        binding.splashTitle.setAlpha(0f);
        binding.splashSubtitle.setTranslationY(28f);
        binding.splashSubtitle.setAlpha(0f);

        AnimatorSet introSet = new AnimatorSet();
        introSet.playTogether(
                ObjectAnimator.ofFloat(binding.logoHeart, "scaleX", 0.6f, 1f),
                ObjectAnimator.ofFloat(binding.logoHeart, "scaleY", 0.6f, 1f),
                ObjectAnimator.ofFloat(binding.logoHeart, "alpha", 0f, 1f),
                ObjectAnimator.ofFloat(binding.splashTitle, "translationY", 28f, 0f),
                ObjectAnimator.ofFloat(binding.splashTitle, "alpha", 0f, 1f),
                ObjectAnimator.ofFloat(binding.splashSubtitle, "translationY", 28f, 0f),
                ObjectAnimator.ofFloat(binding.splashSubtitle, "alpha", 0f, 1f)
        );
        introSet.setDuration(900L);
        introSet.setInterpolator(new AccelerateDecelerateInterpolator());
        introSet.start();

        ObjectAnimator pulseX = ObjectAnimator.ofFloat(binding.logoHeart, "scaleX", 1f, 1.08f, 1f);
        ObjectAnimator pulseY = ObjectAnimator.ofFloat(binding.logoHeart, "scaleY", 1f, 1.08f, 1f);
        pulseX.setDuration(1400L);
        pulseY.setDuration(1400L);
        pulseX.setRepeatCount(ObjectAnimator.INFINITE);
        pulseY.setRepeatCount(ObjectAnimator.INFINITE);
        pulseX.setStartDelay(700L);
        pulseY.setStartDelay(700L);
        pulseX.start();
        pulseY.start();

        ObjectAnimator floatLeft = ObjectAnimator.ofFloat(binding.floatingHeartLeft, "translationY", 0f, -22f, 0f);
        ObjectAnimator floatRight = ObjectAnimator.ofFloat(binding.floatingHeartRight, "translationY", 0f, -18f, 0f);
        floatLeft.setDuration(2200L);
        floatRight.setDuration(2000L);
        floatLeft.setRepeatCount(ObjectAnimator.INFINITE);
        floatRight.setRepeatCount(ObjectAnimator.INFINITE);
        floatLeft.start();
        floatRight.start();
    }

    private void navigateNext() {
        Intent intent;
        boolean loggedIn = ((LoveStationApp) getApplication()).getRepository()
                .getSessionManager().isLoggedIn();
        if (loggedIn) {
            intent = new Intent(this, MainActivity.class);
        } else {
            intent = new Intent(this, LoginActivity.class);
        }
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(navigateRunnable);
    }
}
