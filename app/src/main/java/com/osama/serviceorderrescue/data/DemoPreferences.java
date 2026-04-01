package com.osama.serviceorderrescue.data;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

public class DemoPreferences {
    private static final String PREFS = "demo_prefs";
    private static final String KEY_DARK_MODE = "dark_mode";
    private static final String KEY_ERROR_NEXT = "error_next";

    private final SharedPreferences preferences;

    public DemoPreferences(Context context) {
        preferences = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public void setDarkMode(boolean enabled) {
        preferences.edit().putBoolean(KEY_DARK_MODE, enabled).apply();
        AppCompatDelegate.setDefaultNightMode(enabled
                ? AppCompatDelegate.MODE_NIGHT_YES
                : AppCompatDelegate.MODE_NIGHT_NO);
    }

    public boolean isDarkModeEnabled() {
        return preferences.getBoolean(KEY_DARK_MODE, false);
    }

    public void applySavedTheme() {
        AppCompatDelegate.setDefaultNightMode(isDarkModeEnabled()
                ? AppCompatDelegate.MODE_NIGHT_YES
                : AppCompatDelegate.MODE_NIGHT_NO);
    }

    public void setSimulateErrorNextRefresh(boolean enabled) {
        preferences.edit().putBoolean(KEY_ERROR_NEXT, enabled).apply();
    }

    public boolean consumeSimulatedError() {
        boolean shouldError = preferences.getBoolean(KEY_ERROR_NEXT, false);
        if (shouldError) {
            preferences.edit().putBoolean(KEY_ERROR_NEXT, false).apply();
        }
        return shouldError;
    }
}
