package com.fixvolume.app;

import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;
import android.widget.Toast;

/** One tap from the Quick Settings panel, including while a call is active. */
public final class FixSoundTileService extends TileService {

    @Override
    public void onStartListening() {
        super.onStartListening();
        updateTile();
    }

    @Override
    public void onClick() {
        super.onClick();

        Prefs prefs = new Prefs(this);

        if (!SoundFixer.hasPolicyAccess(this)) {
            openApp(true);
            return;
        }
        if (prefs.enabledVolumeCount() == 0) {
            Toast.makeText(this, R.string.toast_enable_slider, Toast.LENGTH_LONG).show();
            openApp(false);
            return;
        }

        SoundFixer.Result result = SoundFixer.fix(this);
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
            openApp(false);
            return;
        } else {
            Toast.makeText(this,
                    getString(R.string.toast_fix_failed,
                            result.error == null
                                    ? getString(R.string.unknown_error)
                                    : result.error),
                    Toast.LENGTH_LONG).show();
        }
        updateTile();
        FixSoundWidgetProvider.refreshAll(this);
    }

    private void openApp(boolean needsPermission) {
        Intent intent = new Intent(this, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                .putExtra(MainActivity.EXTRA_CONFIGURE_SOUNDS, true);
        if (needsPermission) {
            intent.putExtra(MainActivity.EXTRA_NEEDS_PERMISSION, true);
        }
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                42,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        if (Build.VERSION.SDK_INT >= 34) {
            startActivityAndCollapse(pendingIntent);
        } else {
            startActivityAndCollapse(intent);
        }
    }

    private void updateTile() {
        Tile tile = getQsTile();
        if (tile == null) {
            return;
        }

        boolean access = SoundFixer.hasPolicyAccess(this);
        Prefs prefs = new Prefs(this);
        boolean noVolumes = prefs.enabledVolumeCount() == 0;
        boolean ready = access && !noVolumes && SoundFixer.isSoundReady(this, prefs);

        tile.setState(ready ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        tile.setContentDescription(getString(
                !access ? R.string.tile_desc_access
                        : noVolumes ? R.string.tile_desc_setup
                        : ready ? R.string.tile_desc_ready
                        : R.string.tile_desc_silent));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.setSubtitle(getString(
                    !access ? R.string.tile_subtitle_access
                            : noVolumes ? R.string.tile_subtitle_setup
                            : ready ? R.string.tile_subtitle_ready
                            : R.string.tile_subtitle_silent));
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            tile.setStateDescription(getString(
                    !access ? R.string.tile_desc_access
                            : noVolumes ? R.string.tile_desc_setup
                            : ready ? R.string.tile_desc_ready
                            : R.string.tile_desc_silent));
        }
        tile.updateTile();
    }
}
