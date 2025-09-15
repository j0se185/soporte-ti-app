package com.soporteti.app.util;

import android.content.Context;
import android.content.SharedPreferences;

public final class TokenStore {
    private static final String PREF = "auth_prefs";
    private static final String KEY  = "token";

    private TokenStore() {}

    public static void saveToken(Context ctx, String token) {
        if (ctx == null) return;
        SharedPreferences sp = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        sp.edit().putString(KEY, token).apply();
    }

    public static String getToken(Context ctx) {
        if (ctx == null) return null;
        SharedPreferences sp = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        return sp.getString(KEY, null);
    }

    public static void clear(Context ctx) {
        if (ctx == null) return;
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE)
                .edit().remove(KEY).apply();
    }

    public static boolean isLoggedIn(Context ctx) {
        String t = getToken(ctx);
        return t != null && !t.isEmpty();
    }
}
