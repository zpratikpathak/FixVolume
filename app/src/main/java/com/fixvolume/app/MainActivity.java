package com.fixvolume.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.StatusBarManager;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.text.DateFormat;
import java.util.Date;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class MainActivity extends Activity {

    public static final String EXTRA_NEEDS_PERMISSION =
            "com.fixvolume.app.extra.NEEDS_PERMISSION";
    public static final String EXTRA_CONFIGURE_SOUNDS =
            "com.fixvolume.app.extra.CONFIGURE_SOUNDS";

    private Prefs prefs;
    private ExecutorService worker;
    private Boolean hadPolicyAccess;
    private boolean fixing;

    private View statusPill;
    private TextView statusTitle;
    private TextView statusDetail;
    private ImageView statusIcon;
    private View fixHalo;
    private Button fixButton;
    private TextView lastFixed;
    private View permissionCard;
    private SeekBar levelSeek;
    private TextView levelBadge;
    private Switch ringSwitch;
    private SeekBar callSeek;
    private TextView callBadge;
    private Switch callSwitch;
    private SeekBar mediaSeek;
    private TextView mediaBadge;
    private Switch mediaSwitch;
    private SeekBar alarmSeek;
    private TextView alarmBadge;
    private Switch alarmSwitch;
    private CheckBox dndCheck;
    private CheckBox vibrateCheck;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        configureSystemBars();
        prefs = new Prefs(this);
        worker = Executors.newSingleThreadExecutor();

        bindViews();

        levelSeek.setProgress(prefs.getLevel());
        callSeek.setProgress(prefs.getCallLevel());
        mediaSeek.setProgress(prefs.getMediaLevel());
        alarmSeek.setProgress(prefs.getAlarmLevel());
        dndCheck.setChecked(prefs.turnOffDnd());
        vibrateCheck.setChecked(prefs.vibrate());
        ringSwitch.setChecked(prefs.ringEnabled());
        callSwitch.setChecked(prefs.callEnabled());
        mediaSwitch.setChecked(prefs.mediaEnabled());
        alarmSwitch.setChecked(prefs.alarmEnabled());
        syncRows();

        fixButton.setOnClickListener(v -> {
            if (!SoundFixer.hasPolicyAccess(this)) {
                openNotificationPolicySettings();
            } else if (prefs.enabledVolumeCount() == 0) {
                showEnableSliderHint();
            } else {
                runFix();
            }
        });
        findViewById(R.id.permissionButton).setOnClickListener(
                v -> openNotificationPolicySettings());
        findViewById(R.id.widgetButton).setOnClickListener(v -> addHomeWidget());
        findViewById(R.id.tileButton).setOnClickListener(v -> addQuickSettingsTile());

        bindSlider(levelSeek, levelBadge, value -> {
            prefs.setLevel(value);
            renderStatus();
        });
        bindSlider(callSeek, callBadge, value -> prefs.setCallLevel(value));
        bindSlider(mediaSeek, mediaBadge, value -> prefs.setMediaLevel(value));
        bindSlider(alarmSeek, alarmBadge, value -> prefs.setAlarmLevel(value));

        ringSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.setRingEnabled(isChecked);
            syncRow(levelSeek, levelBadge, isChecked, prefs.getLevel());
            renderStatus();
        });
        callSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.setCallEnabled(isChecked);
            syncRow(callSeek, callBadge, isChecked, prefs.getCallLevel());
            renderStatus();
        });
        mediaSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.setMediaEnabled(isChecked);
            syncRow(mediaSeek, mediaBadge, isChecked, prefs.getMediaLevel());
            renderStatus();
        });
        alarmSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.setAlarmEnabled(isChecked);
            syncRow(alarmSeek, alarmBadge, isChecked, prefs.getAlarmLevel());
            renderStatus();
        });

        dndCheck.setOnCheckedChangeListener(
                (buttonView, isChecked) -> {
                    prefs.setTurnOffDnd(isChecked);
                    renderStatus();
                });
        vibrateCheck.setOnCheckedChangeListener(
                (buttonView, isChecked) -> prefs.setVibrate(isChecked));

        renderStatus();

        handleIntent(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleIntent(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        boolean access = SoundFixer.hasPolicyAccess(this);
        if (hadPolicyAccess != null && !hadPolicyAccess && access) {
            Toast.makeText(this, R.string.toast_access_granted, Toast.LENGTH_SHORT).show();
        }
        hadPolicyAccess = access;
        renderStatus();
    }

    @Override
    protected void onDestroy() {
        if (worker != null) {
            worker.shutdownNow();
        }
        super.onDestroy();
    }

    private void configureSystemBars() {
        Window window = getWindow();
        window.setStatusBarColor(getColor(R.color.bg));
        window.setNavigationBarColor(getColor(R.color.bg));
        int flags = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        window.getDecorView().setSystemUiVisibility(flags);
    }

    private void bindViews() {
        statusPill = findViewById(R.id.statusPill);
        statusTitle = findViewById(R.id.statusTitle);
        statusDetail = findViewById(R.id.statusDetail);
        statusIcon = findViewById(R.id.statusIcon);
        fixHalo = findViewById(R.id.fixHalo);
        fixButton = findViewById(R.id.fixButton);
        lastFixed = findViewById(R.id.lastFixed);
        permissionCard = findViewById(R.id.permissionCard);
        levelSeek = findViewById(R.id.levelSeek);
        levelBadge = findViewById(R.id.levelBadge);
        ringSwitch = findViewById(R.id.ringSwitch);
        callSeek = findViewById(R.id.callSeek);
        callBadge = findViewById(R.id.callBadge);
        callSwitch = findViewById(R.id.callSwitch);
        mediaSeek = findViewById(R.id.mediaSeek);
        mediaBadge = findViewById(R.id.mediaBadge);
        mediaSwitch = findViewById(R.id.mediaSwitch);
        alarmSeek = findViewById(R.id.alarmSeek);
        alarmBadge = findViewById(R.id.alarmBadge);
        alarmSwitch = findViewById(R.id.alarmSwitch);
        dndCheck = findViewById(R.id.dndCheck);
        vibrateCheck = findViewById(R.id.vibrateCheck);
    }

    private void renderStatus() {
        if (statusTitle == null || fixing) {
            return;
        }

        boolean access = SoundFixer.hasPolicyAccess(this);
        boolean hasVolumes = prefs.enabledVolumeCount() > 0;
        boolean silent = prefs.ringEnabled()
                ? SoundFixer.isSilent(this)
                : SoundFixer.isRingerModeQuiet(this);
        boolean dndBlocking = prefs.turnOffDnd() && SoundFixer.isDndActive(this);
        boolean mediaMuted = prefs.mediaEnabled() && prefs.getMediaLevel() > 0
                && SoundFixer.isMediaMuted(this);
        int level = prefs.getLevel();
        int actualRing = SoundFixer.ringVolumePercent(this);

        permissionCard.setVisibility(access ? View.GONE : View.VISIBLE);

        if (!access) {
            setStatus(
                    R.drawable.bg_pill_amber,
                    R.drawable.bg_hero_halo_amber,
                    R.color.amber,
                    R.drawable.bg_circle_amber,
                    R.drawable.ic_warning_white,
                    getString(R.string.status_access_title),
                    getString(R.string.status_access_detail));
            fixButton.setText(R.string.allow_access);
            fixButton.setBackgroundResource(R.drawable.bg_fix_button_amber);
        } else if (!hasVolumes) {
            setStatus(
                    R.drawable.bg_pill_amber,
                    R.drawable.bg_hero_halo_amber,
                    R.color.amber,
                    R.drawable.bg_circle_amber,
                    R.drawable.ic_warning_white,
                    getString(R.string.status_setup_title),
                    getString(R.string.status_setup_detail));
            fixButton.setText(R.string.set_up_sounds);
            fixButton.setBackgroundResource(R.drawable.bg_fix_button_amber);
        } else if (silent) {
            String silentDetail = prefs.ringEnabled()
                    ? getString(R.string.status_silent_detail, level)
                    : getString(R.string.status_silent_detail_no_ring);
            setStatus(
                    R.drawable.bg_pill_red,
                    R.drawable.bg_hero_halo_red,
                    R.color.red,
                    R.drawable.bg_circle_red,
                    R.drawable.ic_warning_white,
                    getString(R.string.status_silent_title),
                    silentDetail);
            fixButton.setText(R.string.fix_sound);
            fixButton.setBackgroundResource(R.drawable.bg_fix_button);
        } else if (dndBlocking) {
            setStatus(
                    R.drawable.bg_pill_red,
                    R.drawable.bg_hero_halo_red,
                    R.color.red,
                    R.drawable.bg_circle_red,
                    R.drawable.ic_warning_white,
                    getString(R.string.status_dnd_title),
                    getString(R.string.status_dnd_detail));
            fixButton.setText(R.string.fix_sound);
            fixButton.setBackgroundResource(R.drawable.bg_fix_button);
        } else if (mediaMuted) {
            setStatus(
                    R.drawable.bg_pill_red,
                    R.drawable.bg_hero_halo_red,
                    R.color.red,
                    R.drawable.bg_circle_red,
                    R.drawable.ic_warning_white,
                    getString(R.string.status_media_title),
                    getString(R.string.status_media_detail));
            fixButton.setText(R.string.fix_sound);
            fixButton.setBackgroundResource(R.drawable.bg_fix_button);
        } else {
            String detail = prefs.ringEnabled()
                    ? getString(R.string.status_ready_detail, actualRing)
                    : getString(R.string.status_ready_detail_selected);
            setStatus(
                    R.drawable.bg_pill_green,
                    R.drawable.bg_hero_halo_green,
                    R.color.green_dark,
                    R.drawable.bg_circle_green,
                    R.drawable.ic_check_white,
                    getString(R.string.status_ready_title),
                    detail);
            fixButton.setText(R.string.fix_sound);
            fixButton.setBackgroundResource(R.drawable.bg_fix_button);
        }

        long last = prefs.getLastFixedAt();
        if (last > 0L) {
            String formatted = DateFormat.getDateTimeInstance(
                    DateFormat.MEDIUM, DateFormat.SHORT).format(new Date(last));
            lastFixed.setText(getString(R.string.last_fixed, formatted));
            lastFixed.setVisibility(View.VISIBLE);
        } else {
            lastFixed.setVisibility(View.GONE);
        }

        if (hadPolicyAccess == null) {
            hadPolicyAccess = access;
        }
        FixSoundWidgetProvider.refreshAll(this);
    }

    private void setStatus(int pillBg, int haloBg, int titleColor,
                           int iconBackground, int icon,
                           String title, String detail) {
        statusPill.setBackgroundResource(pillBg);
        fixHalo.setBackgroundResource(haloBg);
        statusTitle.setTextColor(getColor(titleColor));
        statusIcon.setBackgroundResource(iconBackground);
        statusIcon.setImageResource(icon);
        statusTitle.setText(title);
        statusDetail.setText(detail);
        statusIcon.setContentDescription(title);
    }

    private interface IntConsumer {
        void accept(int value);
    }

    private void bindSlider(SeekBar seekBar, TextView badge, IntConsumer onChange) {
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                if (bar.isEnabled()) {
                    badge.setText(progress + "%");
                    if (fromUser) {
                        onChange.accept(progress);
                    }
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar bar) {
            }
        });
    }

    private void syncRows() {
        syncRow(levelSeek, levelBadge, prefs.ringEnabled(), prefs.getLevel());
        syncRow(callSeek, callBadge, prefs.callEnabled(), prefs.getCallLevel());
        syncRow(mediaSeek, mediaBadge, prefs.mediaEnabled(), prefs.getMediaLevel());
        syncRow(alarmSeek, alarmBadge, prefs.alarmEnabled(), prefs.getAlarmLevel());
    }

    private void syncRow(SeekBar seekBar, TextView badge, boolean enabled, int value) {
        seekBar.setEnabled(enabled);
        seekBar.setAlpha(enabled ? 1f : 0.35f);
        badge.setText(enabled ? value + "%" : getString(R.string.slider_off));
        badge.setBackgroundResource(
                enabled ? R.drawable.bg_pill_green : R.drawable.bg_pill_neutral);
        badge.setTextColor(getColor(
                enabled ? R.color.green_dark : R.color.text_muted));
    }

    private void showEnableSliderHint() {
        Toast.makeText(this, R.string.toast_enable_slider, Toast.LENGTH_SHORT).show();
        scrollToLevels();
    }

    private void handleIntent(Intent intent) {
        if (intent == null) {
            return;
        }
        if (intent.getBooleanExtra(EXTRA_NEEDS_PERMISSION, false)
                && !SoundFixer.hasPolicyAccess(this)) {
            Toast.makeText(this, R.string.toast_permission_needed, Toast.LENGTH_LONG).show();
        }
        if (intent.getBooleanExtra(EXTRA_CONFIGURE_SOUNDS, false)) {
            View levels = findViewById(R.id.levelsCard);
            levels.post(this::scrollToLevels);
        }
    }

    private void scrollToLevels() {
        View levels = findViewById(R.id.levelsCard);
        ScrollView scroll = findViewById(R.id.rootScroll);
        scroll.smoothScrollTo(0, levels.getTop());
    }

    private void setFixBusy(boolean busy) {
        fixing = busy;
        fixButton.setEnabled(!busy);
        fixButton.setAlpha(busy ? 0.82f : 1f);
        if (busy) {
            fixButton.setText(R.string.fixing_sound);
        } else {
            renderStatus();
        }
    }

    private void runFix() {
        if (fixing) {
            return;
        }
        if (!SoundFixer.hasPolicyAccess(this)) {
            openNotificationPolicySettings();
            return;
        }
        if (prefs.enabledVolumeCount() == 0) {
            showEnableSliderHint();
            return;
        }

        setFixBusy(true);
        worker.execute(() -> {
            SoundFixer.Result result = SoundFixer.fix(getApplicationContext());
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                setFixBusy(false);
                if (result.success) {
                    successBounce();
                    if (result.ringPercent >= 0) {
                        Toast.makeText(MainActivity.this,
                                getString(R.string.toast_sound_restored,
                                        result.ringPercent),
                                Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(MainActivity.this,
                                R.string.toast_sounds_restored,
                                Toast.LENGTH_SHORT).show();
                    }
                } else if (result.noAccess) {
                    Toast.makeText(MainActivity.this,
                            R.string.toast_permission_needed, Toast.LENGTH_LONG).show();
                    renderStatus();
                } else if (result.noVolumes) {
                    showEnableSliderHint();
                    renderStatus();
                } else {
                    new AlertDialog.Builder(MainActivity.this)
                            .setTitle(R.string.dialog_error_title)
                            .setMessage(result.error == null
                                    ? getString(R.string.unknown_error)
                                    : result.error)
                            .setPositiveButton(R.string.dialog_ok, null)
                            .show();
                    renderStatus();
                }
            });
        });
    }

    private void successBounce() {
        fixButton.animate()
                .scaleX(0.94f)
                .scaleY(0.94f)
                .setDuration(90)
                .withEndAction(() -> fixButton.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(170)
                        .start())
                .start();
    }

    private void openNotificationPolicySettings() {
        Intent intent = new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS);
        try {
            startActivity(intent);
        } catch (RuntimeException e) {
            showInfoDialog(
                    R.string.dialog_settings_failed_title,
                    R.string.dialog_settings_failed_message);
        }
    }

    private void addHomeWidget() {
        AppWidgetManager manager = AppWidgetManager.getInstance(this);
        ComponentName provider = new ComponentName(this, FixSoundWidgetProvider.class);
        try {
            if (manager.isRequestPinAppWidgetSupported()) {
                manager.requestPinAppWidget(provider, null, null);
                Toast.makeText(this, R.string.toast_widget_prompt, Toast.LENGTH_LONG).show();
            } else {
                showInfoDialog(R.string.dialog_widget_title, R.string.dialog_widget_message);
            }
        } catch (RuntimeException e) {
            showInfoDialog(R.string.dialog_widget_title, R.string.dialog_widget_message);
        }
    }

    private void addQuickSettingsTile() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            showInfoDialog(R.string.dialog_tile_title, R.string.dialog_tile_message);
            return;
        }

        StatusBarManager statusBar = getSystemService(StatusBarManager.class);
        if (statusBar == null) {
            showInfoDialog(R.string.dialog_tile_title, R.string.dialog_tile_message);
            return;
        }

        try {
            statusBar.requestAddTileService(
                    new ComponentName(this, FixSoundTileService.class),
                    getString(R.string.tile_label),
                    Icon.createWithResource(this, R.drawable.ic_tile_speaker),
                    getMainExecutor(),
                    result -> {
                        if (result
                                == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED) {
                            Toast.makeText(this, R.string.toast_tile_added,
                                    Toast.LENGTH_SHORT).show();
                        } else if (result
                                == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED) {
                            Toast.makeText(this, R.string.toast_tile_already,
                                    Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, R.string.toast_tile_denied,
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
        } catch (RuntimeException e) {
            showInfoDialog(R.string.dialog_tile_title, R.string.dialog_tile_message);
        }
    }

    private void showInfoDialog(int title, int message) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton(R.string.dialog_ok, null)
                .show();
    }
}
