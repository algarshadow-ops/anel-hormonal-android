package com.algarshadow.anelhormonal;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Schedules native Android alarms for ring reminders (works even with the app fully closed).
 * Reminders are persisted to SharedPreferences so BootReceiver can re-schedule them after a
 * device restart, since AlarmManager alarms are cleared on reboot.
 */
public class AlarmScheduler {
    private static final String PREFS = "reminders_prefs";
    private static final String KEY_JSON = "reminders_json";
    private static final int MAX_REMINDERS = 24;

    public static void scheduleFromJson(Context context, String json) {
        persist(context, json);
        applySchedule(context, json);
    }

    public static void rescheduleFromPersisted(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String json = prefs.getString(KEY_JSON, null);
        if (json != null) applySchedule(context, json);
    }

    private static void persist(Context context, String json) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_JSON, json).apply();
    }

    private static void applySchedule(Context context, String json) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;

        // Clear any previously scheduled slots first (idempotent re-schedule on every data change).
        for (int i = 0; i < MAX_REMINDERS; i++) {
            cancelOne(context, am, i);
        }

        try {
            JSONArray arr = new JSONArray(json);
            int count = Math.min(arr.length(), MAX_REMINDERS);
            long now = System.currentTimeMillis();
            for (int i = 0; i < count; i++) {
                JSONObject item = arr.getJSONObject(i);
                long triggerAt = item.getLong("triggerAt");
                if (triggerAt <= now) continue;
                String title = item.optString("title", "Anel hormonal");
                String body = item.optString("body", "");
                scheduleOne(context, am, i, triggerAt, title, body);
            }
        } catch (Exception ignored) {
            // Malformed JSON from the web layer — nothing to schedule.
        }
    }

    private static void scheduleOne(Context context, AlarmManager am, int id, long triggerAt, String title, String body) {
        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.putExtra("title", title);
        intent.putExtra("body", body);
        intent.putExtra("notifId", id);
        PendingIntent pi = PendingIntent.getBroadcast(context, id, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        // Inexact-while-idle: fires even in Doze, doesn't require the special
        // "Alarms & reminders" permission that exact alarms need on Android 12+.
        // Fine for a "N day(s) before" heads-up, where to-the-minute precision doesn't matter.
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi);
    }

    private static void cancelOne(Context context, AlarmManager am, int id) {
        Intent intent = new Intent(context, ReminderReceiver.class);
        PendingIntent pi = PendingIntent.getBroadcast(context, id, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        am.cancel(pi);
    }
}
