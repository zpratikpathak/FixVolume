package com.fixvolume.app;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.service.quicksettings.TileService;
import android.widget.Toast;

/** Handles the one-tap fix action when invoked as a broadcast. */
public final class FixSoundReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || !SoundFixer.ACTION_FIX.equals(intent.getAction())) {
            return;
        }

        Prefs prefs = new Prefs(context);
        if (!SoundFixer.hasPolicyAccess(context)) {
            Toast.makeText(context, R.string.toast_permission_needed,
                    Toast.LENGTH_LONG).show();
            launchSetup(context, true);
            return;
        }
        if (prefs.enabledVolumeCount() == 0) {
            Toast.makeText(context, R.string.toast_enable_slider,
                    Toast.LENGTH_LONG).show();
            launchSetup(context, false);
            return;
        }

        SoundFixer.Result result = SoundFixer.fix(context);
        if (result.success) {
            if (result.ringPercent >= 0) {
                Toast.makeText(context,
                        context.getString(R.string.toast_sound_restored,
                                result.ringPercent),
                        Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(context, R.string.toast_sounds_restored,
                        Toast.LENGTH_SHORT).show();
            }
        } else if (result.noVolumes) {
            Toast.makeText(context, R.string.toast_enable_slider,
                    Toast.LENGTH_LONG).show();
            launchSetup(context, false);
        } else {
            Toast.makeText(context,
                    context.getString(R.string.toast_fix_failed,
                            result.error == null
                                    ? context.getString(R.string.unknown_error)
                                    : result.error),
                    Toast.LENGTH_LONG).show();
        }

        // Keep the Quick Settings tile and home-screen widget in sync.
        FixSoundWidgetProvider.refreshAll(context);
        try {
            TileService.requestListeningState(context,
                    new ComponentName(context, FixSoundTileService.class));
        } catch (RuntimeException ignored) {
            // The tile may never have been added; refreshing it is optional.
        }
    }

    private void launchSetup(Context context, boolean needsPermission) {
        Intent intent = new Intent(context, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TOP)
                .putExtra(MainActivity.EXTRA_CONFIGURE_SOUNDS, true);
        if (needsPermission) {
            intent.putExtra(MainActivity.EXTRA_NEEDS_PERMISSION, true);
        }
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                41,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        try {
            pendingIntent.send();
        } catch (PendingIntent.CanceledException ignored) {
            // Nothing else to do; the toast above still tells the user where to go.
        }
    }
}
