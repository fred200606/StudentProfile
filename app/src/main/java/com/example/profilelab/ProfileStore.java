package com.example.profilelab;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public final class ProfileStore {
    private static final String FILE = "profiles";
    private static final String KEY = "list";
    private static final List<Profile> PROFILES = new ArrayList<>();
    private static SharedPreferences prefs;

    private ProfileStore() { }

    /** Loads saved profiles once per app process. */
    public static void init(Context context) {
        if (prefs != null) return;
        prefs = context.getApplicationContext()
                .getSharedPreferences(FILE, Context.MODE_PRIVATE);
        try {
            JSONArray array = new JSONArray(prefs.getString(KEY, "[]"));
            for (int i = 0; i < array.length(); i++) {
                JSONObject o = array.getJSONObject(i);
                PROFILES.add(new Profile(
                        o.optString("name"), o.optString("email"),
                        o.optString("program"), o.optString("level"),
                        o.optString("interests"), o.optBoolean("notifications"),
                        o.optInt("experience")));
            }
        } catch (JSONException e) {
            PROFILES.clear();
        }
    }

    public static List<Profile> getAll() {
        return PROFILES;
    }

    public static void add(Profile profile) {
        PROFILES.add(0, profile); // newest first
        persist();
    }

    public static void remove(int position) {
        PROFILES.remove(position);
        persist();
    }

    private static void persist() {
        JSONArray array = new JSONArray();
        try {
            for (Profile p : PROFILES) {
                array.put(new JSONObject()
                        .put("name", p.getName())
                        .put("email", p.getEmail())
                        .put("program", p.getProgram())
                        .put("level", p.getLevel())
                        .put("interests", p.getInterests())
                        .put("notifications", p.isNotifications())
                        .put("experience", p.getExperience()));
            }
        } catch (JSONException e) {
            return;
        }
        prefs.edit().putString(KEY, array.toString()).apply();
    }
}
