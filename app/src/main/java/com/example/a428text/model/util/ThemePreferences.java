package com.example.a428text.model.util;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

public final class ThemePreferences {

    private static final String PREFS = "lovestation_theme";
    private static final String KEY_MODE = "night_mode";

    private ThemePreferences() {
    }

    public static void applyFromStorage(Context context) {
        AppCompatDelegate.setDefaultNightMode(getStoredMode(context));
    }

    public static int getStoredMode(Context context) {
        return getPrefs(context).getInt(
                KEY_MODE,
                AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        );
    }

    public static void saveAndApply(Context context, int mode) {
        getPrefs(context).edit().putInt(KEY_MODE, mode).apply();
        AppCompatDelegate.setDefaultNightMode(mode);
    }

    private static SharedPreferences getPrefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
