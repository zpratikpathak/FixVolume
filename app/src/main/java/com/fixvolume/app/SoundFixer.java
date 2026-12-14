package com.fixvolume.app;

import android.app.NotificationManager;
import android.content.Context;
import android.media.AudioManager;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;

/**
 * All sound restoration lives here so the activity, the widget and the
 * Quick Settings tile behave identically.
 */
public final class SoundFixer {

    public static final String ACTION_FIX = "com.fixvolume.app.action.FIX_SOUND";

    private SoundFixer() {
    }

    public static boolean hasPolicyAccess(Context context) {
        NotificationManager manager =
                context.getSystemService(NotificationManager.class);
        return manager != null && manager.isNotificationPolicyAccessGranted();
    }

    public static boolean isDndActive(Context context) {
        NotificationManager manager =
                context.getSystemService(NotificationManager.class);
        if (manager == null || !manager.isNotificationPolicyAccessGranted()) {
            return false;
        }
        try {
            int filter = manager.getCurrentInterruptionFilter();
            return filter != NotificationManager.INTERRUPTION_FILTER_ALL
                    && filter != NotificationManager.INTERRUPTION_FILTER_UNKNOWN;
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    public static boolean isRingerModeQuiet(Context context) {
        AudioManager audio = context.getSystemService(AudioManager.class);
        return audio == null
                || audio.getRingerMode() != AudioManager.RINGER_MODE_NORMAL;
    }

    public static boolean isSilent(Context context) {
        AudioManager audio = context.getSystemService(AudioManager.class);
        if (audio == null) {
            return true;
        }
        return isRingerModeQuiet(context)
                || audio.getStreamVolume(AudioManager.STREAM_RING) == 0;
    }

    public static boolean isMediaMuted(Context context) {
        AudioManager audio = context.getSystemService(AudioManager.class);
        return audio != null && audio.getStreamVolume(AudioManager.STREAM_MUSIC) == 0;
    }

    public static boolean isSoundReady(Context context, Prefs prefs) {
        if (!hasPolicyAccess(context) || prefs.enabledVolumeCount() == 0) {
            return false;
        }
        boolean ringQuiet = prefs.ringEnabled()
                ? isSilent(context)
                : isRingerModeQuiet(context);
        if (ringQuiet) {
            return false;
        }
        if (prefs.mediaEnabled() && prefs.getMediaLevel() > 0 && isMediaMuted(context)) {
            return false;
        }
        return !prefs.turnOffDnd() || !isDndActive(context);
    }

    public static int ringVolumePercent(Context context) {
        AudioManager audio = context.getSystemService(AudioManager.class);
        if (audio == null) {
            return 0;
        }
        int max = audio.getStreamMaxVolume(AudioManager.STREAM_RING);
        if (max <= 0) {
            return 0;
        }
        int current = audio.getStreamVolume(AudioManager.STREAM_RING);
        return Math.max(0, Math.min(100, Math.round(current * 100f / max)));
    }

    /**
     * Turns off Do Not Disturb (when enabled in settings), switches the ringer
     * to normal and applies only the volume streams the user enabled.
     */
    public static Result fix(Context context) {
        Context app = context.getApplicationContext();
        NotificationManager notifications =
                app.getSystemService(NotificationManager.class);

        if (notifications == null || !notifications.isNotificationPolicyAccessGranted()) {
            return Result.noAccess();
        }

        AudioManager audio = app.getSystemService(AudioManager.class);
        if (audio == null) {
            return Result.failure("The audio service is unavailable.");
        }

        Prefs prefs = new Prefs(app);
        boolean ringOn = prefs.ringEnabled();
        boolean callOn = prefs.callEnabled();
        boolean mediaOn = prefs.mediaEnabled();
        boolean alarmOn = prefs.alarmEnabled();

        if (!ringOn && !callOn && !mediaOn && !alarmOn) {
            return Result.noVolumes();
        }

        int level = prefs.getLevel();

        try {
            if (prefs.turnOffDnd()) {
                notifications.setInterruptionFilter(
                        NotificationManager.INTERRUPTION_FILTER_ALL);
            }

            // Setting the mode can be rejected by some OEMs until the volume
            // is non-zero, so apply both and then verify below.
            audio.setRingerMode(AudioManager.RINGER_MODE_NORMAL);

            int ringMax = Math.max(1,
                    audio.getStreamMaxVolume(AudioManager.STREAM_RING));
            int ringTarget = Math.max(1, Math.round(ringMax * level / 100f));

            if (ringOn) {
                audio.setStreamVolume(AudioManager.STREAM_RING, ringTarget, 0);

                int notificationMax = Math.max(1,
                        audio.getStreamMaxVolume(AudioManager.STREAM_NOTIFICATION));
                int notificationTarget =
                        Math.max(1, Math.round(notificationMax * level / 100f));
                audio.setStreamVolume(
                        AudioManager.STREAM_NOTIFICATION, notificationTarget, 0);

                setStreamLevel(audio, AudioManager.STREAM_SYSTEM, level);
            }

            int callPercent = -1;
            if (callOn) {
                try {
                    int callLevel = prefs.getCallLevel();
                    int callMax = Math.max(1,
                            audio.getStreamMaxVolume(AudioManager.STREAM_VOICE_CALL));
                    int callTarget =
                            Math.max(1, Math.round(callMax * callLevel / 100f));
                    audio.setStreamVolume(
                            AudioManager.STREAM_VOICE_CALL, callTarget, 0);
                    callPercent = Math.round(
                            audio.getStreamVolume(AudioManager.STREAM_VOICE_CALL)
                                    * 100f / callMax);
                } catch (RuntimeException ignored) {
                    // Some devices do not expose the voice-call stream while
                    // idle. The ring fix still succeeds.
                }
            }

            if (mediaOn) {
                setStreamLevel(audio, AudioManager.STREAM_MUSIC, prefs.getMediaLevel());
            }
            if (alarmOn) {
                setStreamLevel(audio, AudioManager.STREAM_ALARM, prefs.getAlarmLevel());
            }

            // A few OEM builds silently zero the ringer when the mode changes.
            if (ringOn && audio.getStreamVolume(AudioManager.STREAM_RING) == 0) {
                audio.setStreamVolume(AudioManager.STREAM_RING, ringTarget, 0);
            }
            if (audio.getRingerMode() != AudioManager.RINGER_MODE_NORMAL) {
                audio.setRingerMode(AudioManager.RINGER_MODE_NORMAL);
            }

            boolean ringerOn = audio.getRingerMode() == AudioManager.RINGER_MODE_NORMAL;
            boolean volumeOn = !ringOn
                    || audio.getStreamVolume(AudioManager.STREAM_RING) > 0;

            if (!ringerOn || !volumeOn) {
                return Result.failure(
                        "The phone did not accept the change. Try again, or check "
                                + "Do Not Disturb access.");
            }

            int actualPercent = ringOn
                    ? Math.round(audio.getStreamVolume(AudioManager.STREAM_RING)
                            * 100f / ringMax)
                    : -1;
            prefs.setLastFixedAt(System.currentTimeMillis());
            if (prefs.vibrate()) {
                vibrate(app);
            }
            return Result.success(actualPercent, callPercent);
        } catch (SecurityException e) {
            return Result.failure(
                    "Android blocked the change. Check Do Not Disturb access.");
        } catch (RuntimeException e) {
            String detail = e.getMessage();
            if (detail == null || detail.trim().isEmpty()) {
                detail = "The phone did not accept the change.";
            }
            return Result.failure(detail);
        }
    }

    private static void setStreamLevel(AudioManager audio, int stream, int level) {
        try {
            int max = audio.getStreamMaxVolume(stream);
            if (max > 0) {
                int target = level <= 0 ? 0 : Math.max(1, Math.round(max * level / 100f));
                audio.setStreamVolume(stream, target, 0);
            }
        } catch (RuntimeException ignored) {
        }
    }

    private static void vibrate(Context context) {
        try {
            Vibrator vibrator;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                VibratorManager manager =
                        context.getSystemService(VibratorManager.class);
                vibrator = manager == null ? null : manager.getDefaultVibrator();
            } else {
                vibrator = context.getSystemService(Vibrator.class);
            }
            if (vibrator != null && vibrator.hasVibrator()) {
                vibrator.vibrate(VibrationEffect.createOneShot(
                        45, VibrationEffect.DEFAULT_AMPLITUDE));
            }
        } catch (RuntimeException ignored) {
            // Haptic confirmation is optional; never fail the fix over it.
        }
    }

    public static final class Result {
        public final boolean success;
        public final boolean noAccess;
        public final boolean noVolumes;
        public final String error;
        public final int ringPercent;
        public final int callPercent;

        private Result(boolean success, boolean noAccess, boolean noVolumes,
                       String error, int ringPercent, int callPercent) {
            this.success = success;
            this.noAccess = noAccess;
            this.noVolumes = noVolumes;
            this.error = error;
            this.ringPercent = ringPercent;
            this.callPercent = callPercent;
        }

        static Result success(int ringPercent, int callPercent) {
            return new Result(true, false, false, null, ringPercent, callPercent);
        }

        static Result failure(String error) {
            return new Result(false, false, false, error, 0, -1);
        }

        static Result noAccess() {
            return new Result(false, true, false, null, 0, -1);
        }

        static Result noVolumes() {
            return new Result(false, false, true, null, 0, -1);
        }
    }
}
