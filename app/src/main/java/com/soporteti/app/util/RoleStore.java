package com.soporteti.app.util;

import android.content.Context;
import android.content.SharedPreferences;

public final class RoleStore {
    private static final String PREF = "auth_prefs";
    private static final String KEY  = "role";

    private RoleStore() {}

    public static void save(Context ctx, String role) {
        if (ctx == null) return;
        SharedPreferences sp = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        sp.edit().putString(KEY, role).apply();
    }

    public static String get(Context ctx) {
        if (ctx == null) return "USER";
        SharedPreferences sp = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        String r = sp.getString(KEY, "USER");
        return (r == null || r.trim().isEmpty()) ? "USER" : r.trim().toUpperCase();
    }

    public static void clear(Context ctx) {
        if (ctx == null) return;
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE)
                .edit().remove(KEY).apply();
    }
}

