package com.fixvolume.app;

import android.content.Context;
import android.content.SharedPreferences;

/** Small, local-only settings store. Nothing leaves the phone. */
public final class Prefs {

    private static final String FILE = "fix_volume";
    private static final String KEY_LEVEL = "level";
    private static final String KEY_CALL_LEVEL = "call_level";
    private static final String KEY_MEDIA_LEVEL = "media_level";
    private static final String KEY_ALARM_LEVEL = "alarm_level";
    private static final String KEY_RING_ENABLED = "ring_enabled";
    private static final String KEY_CALL_ENABLED = "call_enabled";
    private static final String KEY_MEDIA_ENABLED = "media_enabled";
    private static final String KEY_ALARM_ENABLED = "alarm_enabled";
    private static final String KEY_TURN_OFF_DND = "turn_off_dnd";
    private static final String KEY_VIBRATE = "vibrate";
    private static final String KEY_LAST_FIXED = "last_fixed";

    private static final int DEFAULT_LEVEL = 75;

    private final SharedPreferences prefs;

    public Prefs(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public int getLevel() {
        int value = prefs.getInt(KEY_LEVEL, DEFAULT_LEVEL);
        return Math.max(20, Math.min(100, value));
    }

    public void setLevel(int value) {
        prefs.edit().putInt(KEY_LEVEL, Math.max(20, Math.min(100, value))).apply();
    }

    public int getCallLevel() {
        int value = prefs.getInt(KEY_CALL_LEVEL, DEFAULT_LEVEL);
        return Math.max(20, Math.min(100, value));
    }

    public void setCallLevel(int value) {
        prefs.edit().putInt(KEY_CALL_LEVEL, Math.max(20, Math.min(100, value))).apply();
    }

    public int getMediaLevel() {
        int value = prefs.getInt(KEY_MEDIA_LEVEL, DEFAULT_LEVEL);
        return Math.max(0, Math.min(100, value));
    }

    public void setMediaLevel(int value) {
        prefs.edit().putInt(KEY_MEDIA_LEVEL, Math.max(0, Math.min(100, value))).apply();
    }

    public int getAlarmLevel() {
        int value = prefs.getInt(KEY_ALARM_LEVEL, DEFAULT_LEVEL);
        return Math.max(20, Math.min(100, value));
    }

    public void setAlarmLevel(int value) {
        prefs.edit().putInt(KEY_ALARM_LEVEL, Math.max(20, Math.min(100, value))).apply();
    }

    public boolean ringEnabled() {
        return prefs.getBoolean(KEY_RING_ENABLED, false);
    }

    public void setRingEnabled(boolean value) {
        prefs.edit().putBoolean(KEY_RING_ENABLED, value).apply();
    }

    public boolean callEnabled() {
        return prefs.getBoolean(KEY_CALL_ENABLED, false);
    }

    public void setCallEnabled(boolean value) {
        prefs.edit().putBoolean(KEY_CALL_ENABLED, value).apply();
    }

    public boolean mediaEnabled() {
        return prefs.getBoolean(KEY_MEDIA_ENABLED, false);
    }

    public void setMediaEnabled(boolean value) {
        prefs.edit().putBoolean(KEY_MEDIA_ENABLED, value).apply();
    }

    public boolean alarmEnabled() {
        return prefs.getBoolean(KEY_ALARM_ENABLED, false);
    }

    public void setAlarmEnabled(boolean value) {
        prefs.edit().putBoolean(KEY_ALARM_ENABLED, value).apply();
    }

    public int enabledVolumeCount() {
        int count = 0;
        if (ringEnabled()) {
            count++;
        }
        if (callEnabled()) {
            count++;
        }
        if (mediaEnabled()) {
            count++;
        }
        if (alarmEnabled()) {
            count++;
        }
        return count;
    }

    public boolean turnOffDnd() {
        return prefs.getBoolean(KEY_TURN_OFF_DND, true);
    }

    public void setTurnOffDnd(boolean value) {
        prefs.edit().putBoolean(KEY_TURN_OFF_DND, value).apply();
    }

    public boolean vibrate() {
        return prefs.getBoolean(KEY_VIBRATE, true);
    }

    public void setVibrate(boolean value) {
        prefs.edit().putBoolean(KEY_VIBRATE, value).apply();
    }

    public long getLastFixedAt() {
        return prefs.getLong(KEY_LAST_FIXED, 0L);
    }

    public void setLastFixedAt(long value) {
        prefs.edit().putLong(KEY_LAST_FIXED, value).apply();
    }
}
