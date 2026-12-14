package com.fixvolume.app;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.service.quicksettings.TileService;
import android.widget.Toast;

/**
 * Transparent, no-history trampoline activity for the home-screen widget.
 * Running as a foreground Activity avoids OEM background-freezer limits
 * (e.g. realme OplusHansManager) when restoring all audio streams.
 */
public final class FixSoundActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Prefs prefs = new Prefs(this);

        if (!SoundFixer.hasPolicyAccess(this)) {
            openSetup(true);
            return;
        }
        if (prefs.enabledVolumeCount() == 0) {
            Toast.makeText(this, R.string.toast_enable_slider, Toast.LENGTH_LONG).show();
            openSetup(false);
            return;
        }

        SoundFixer.Result result = SoundFixer.fix(getApplicationContext());
        if (result.success) {
            if (result.ringPercent >= 0) {
                Toast.makeText(this,
                        getString(R.string.toast_sound_restored, result.ringPercent),
                        Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, R.string.toast_sounds_restored,
                        Toast.LENGTH_SHORT).show();
            }
        } else if (result.noVolumes) {
            Toast.makeText(this, R.string.toast_enable_slider, Toast.LENGTH_LONG).show();
            openSetup(false);
            return;
        } else {
            Toast.makeText(this,
                    getString(R.string.toast_fix_failed,
                            result.error == null
                                    ? getString(R.string.unknown_error)
                                    : result.error),
                    Toast.LENGTH_LONG).show();
        }

        FixSoundWidgetProvider.refreshAll(getApplicationContext());
        try {
            TileService.requestListeningState(getApplicationContext(),
                    new ComponentName(this, FixSoundTileService.class));
        } catch (RuntimeException ignored) {
        }

        finish();
        overridePendingTransition(0, 0);
    }

    private void openSetup(boolean needsPermission) {
        Intent intent = new Intent(this, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TOP)
                .putExtra(MainActivity.EXTRA_CONFIGURE_SOUNDS, true);
        if (needsPermission) {
            intent.putExtra(MainActivity.EXTRA_NEEDS_PERMISSION, true);
        }
        startActivity(intent);
        finish();
        overridePendingTransition(0, 0);
    }
}
