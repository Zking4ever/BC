package com.hubc.app;

import android.content.Context;
import android.content.SharedPreferences;

public final class UserPrefs {
    private static final String PREF_NAME = "HubcPrefs";
    private static final String KEY_CURRENT_NAME = "current_name";
    private static final String KEY_CURRENT_PHONE = "current_phone";
    private static final String KEY_CURRENT_EMAIL = "current_email";
    private static final String KEY_AVATAR_URI = "avatar_uri";
    private UserPrefs() {}
    public static void saveAvatarUri(Context context, String uriString) {
        String phone = getCurrentPhone(context);
        getPrefs(context).edit().putString(KEY_AVATAR_URI + "_" + phone, uriString).apply();
    }

    public static String getAvatarUri(Context context) {
        String phone = getCurrentPhone(context);
        return getPrefs(context).getString(KEY_AVATAR_URI + "_" + phone, null);
    }
    public static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static void saveUser(Context context, String fullName, String phone, String email, String password) {
        SharedPreferences.Editor editor = getPrefs(context).edit();
        editor.putString("user_name_" + phone, fullName);
        editor.putString("user_email_" + phone, email);
        editor.putString("user_password_" + phone, password);

        if (email != null && !email.isEmpty()) {
            editor.putString("email_to_phone_" + email.toLowerCase(), phone);
        }
        editor.putString("last_registered_phone", phone);
        editor.putString("last_registered_name", fullName);
        editor.putString("last_registered_email", email);
        editor.apply();
    }
    public static boolean validateLogin(Context context, String identifier, String password) {
        SharedPreferences prefs = getPrefs(context);
        if (identifier == null || identifier.isEmpty()) return false;

        // Check password by phone
        String passByPhone = prefs.getString("user_password_" + identifier, null);
        if (passByPhone != null) {
            return passByPhone.equals(password);
        }

        // Check password by email
        String phoneByEmail = prefs.getString("email_to_phone_" + identifier.toLowerCase(), null);
        if (phoneByEmail != null) {
            String passByEmail = prefs.getString("user_password_" + phoneByEmail, null);
            return passByEmail != null && passByEmail.equals(password);
        }

        // Fallback check against last registered user
        String lastPhone = prefs.getString("last_registered_phone", null);
        if (lastPhone != null) {
            String lastEmail = prefs.getString("user_email_" + lastPhone, "");
            String lastPass = prefs.getString("user_password_" + lastPhone, "");
            if ((identifier.equals(lastPhone) || (lastEmail != null && identifier.equalsIgnoreCase(lastEmail))) && password.equals(lastPass)) {
                return true;
            }
        }

        return false;
    }

    public static void loginUser(Context context, String identifier) {
        SharedPreferences prefs = getPrefs(context);
        String name = null;
        String phone = null;
        String email = null;

        name = prefs.getString("user_name_" + identifier, null);
        if (name != null) {
            phone = identifier;
            email = prefs.getString("user_email_" + identifier, "");
        } else {
            String phoneByEmail = prefs.getString("email_to_phone_" + identifier.toLowerCase(), null);
            if (phoneByEmail != null) {
                name = prefs.getString("user_name_" + phoneByEmail, null);
                phone = phoneByEmail;
                email = identifier;
            } else {
                String lastPhone = prefs.getString("last_registered_phone", null);
                if (lastPhone != null) {
                    name = prefs.getString("user_name_" + lastPhone, null);
                    phone = lastPhone;
                    email = prefs.getString("user_email_" + lastPhone, "");
                }
            }
        }

        if (name == null) {
            name = prefs.getString("last_registered_name", "Abigiya Eyasu");
            phone = prefs.getString("last_registered_phone", "+251 911 234 567");
            email = prefs.getString("last_registered_email", "");
        }

        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_CURRENT_NAME, name);
        editor.putString(KEY_CURRENT_PHONE, phone != null ? phone : "");
        editor.putString(KEY_CURRENT_EMAIL, email != null ? email : "");
        editor.apply();
    }



    public static String getCurrentName(Context context) {
        return getPrefs(context).getString(KEY_CURRENT_NAME, getPrefs(context).getString("last_registered_name", "Abigiya Eyasu"));
    }

    public static String getCurrentPhone(Context context) {
        return getPrefs(context).getString(KEY_CURRENT_PHONE, getPrefs(context).getString("last_registered_phone", "+251 911 234 567"));
    }

    public static void logout(Context context) {
        SharedPreferences.Editor editor = getPrefs(context).edit();
        editor.remove(KEY_CURRENT_NAME);
        editor.remove(KEY_CURRENT_PHONE);
        editor.remove(KEY_CURRENT_EMAIL);
        editor.apply();
    }
}
