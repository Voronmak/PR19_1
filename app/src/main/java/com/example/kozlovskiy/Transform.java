package com.example.kozlovskiy;

import android.content.SharedPreferences;

public class Transform {
    public static int parseIntOrDefault(String value, int defaultValue) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            return defaultValue;
        }
    }

    public static void SaveUser(SharedPreferences preferences, String login, String password) {
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString(UserStaticInfo.LOGIN, login);
        editor.putString(UserStaticInfo.PASSWORD, password);
        editor.apply();
    }
}
