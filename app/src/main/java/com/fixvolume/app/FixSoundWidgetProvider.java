package com.fixvolume.app;

import android.app.NotificationManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.widget.RemoteViews;

/** The big, single-purpose home-screen button with live sound-state color. */
public final class FixSoundWidgetProvider extends AppWidgetProvider {

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (intent == null || intent.getAction() == null) {
            return;
        }
        String action = intent.getAction();
        if (AudioManager.RINGER_MODE_CHANGED_ACTION.equals(action)
                || NotificationManager.ACTION_INTERRUPTION_FILTER_CHANGED.equals(action)) {
            refreshAll(context);
        }
    }

    @Override
    public void onEnabled(Context context) {
        super.onEnabled(context);
        SoundWatchJobService.schedule(context.getApplicationContext());
    }

    @Override
    public void onDisabled(Context context) {
        super.onDisabled(context);
        SoundWatchJobService.cancel(context.getApplicationContext());
    }

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager,
                         int[] appWidgetIds) {
        Intent clickIntent = new Intent(context, FixSoundActivity.class)
                .setAction(SoundFixer.ACTION_FIX)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent action = PendingIntent.getActivity(
                context,
                1001,
                clickIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        RemoteViews views = buildViews(context, action);
        for (int id : appWidgetIds) {
            appWidgetManager.updateAppWidget(id, views);
        }
        SoundWatchJobService.schedule(context.getApplicationContext());
    }

    private static RemoteViews buildViews(Context context, PendingIntent action) {
        RemoteViews views = new RemoteViews(
                context.getPackageName(), R.layout.widget_fix_sound);
        views.setOnClickPendingIntent(R.id.widget_root, action);

        Prefs prefs = new Prefs(context);
        boolean access = SoundFixer.hasPolicyAccess(context);
        int selected = prefs.enabledVolumeCount();
        boolean silent = prefs.ringEnabled()
                ? SoundFixer.isSilent(context)
                : SoundFixer.isRingerModeQuiet(context);
        boolean dndBlocking = prefs.turnOffDnd() && SoundFixer.isDndActive(context);
        boolean mediaMuted = prefs.mediaEnabled() && prefs.getMediaLevel() > 0
                && SoundFixer.isMediaMuted(context);

        int bgRes;
        String title;
        String subtitle;

        if (!access) {
            bgRes = R.drawable.bg_widget_amber;
            title = context.getString(R.string.widget_title_access);
            subtitle = context.getString(R.string.widget_subtitle_access);
        } else if (selected == 0) {
            bgRes = R.drawable.bg_widget_amber;
            title = context.getString(R.string.widget_title_access);
            subtitle = context.getString(R.string.widget_subtitle_setup);
        } else if (silent) {
            bgRes = R.drawable.bg_widget_red;
            title = context.getString(R.string.widget_title_silent);
            subtitle = context.getString(R.string.widget_subtitle_silent);
        } else if (dndBlocking) {
            bgRes = R.drawable.bg_widget_red;
            title = context.getString(R.string.widget_title_silent);
            subtitle = context.getString(R.string.widget_subtitle_dnd);
        } else if (mediaMuted) {
            bgRes = R.drawable.bg_widget_red;
            title = context.getString(R.string.widget_title_silent);
            subtitle = context.getString(R.string.widget_subtitle_media);
        } else {
            bgRes = R.drawable.bg_widget;
            title = context.getString(R.string.widget_title);
            subtitle = prefs.ringEnabled()
                    ? context.getString(R.string.widget_subtitle,
                            SoundFixer.ringVolumePercent(context))
                    : context.getString(R.string.widget_subtitle_selected);
        }

        views.setInt(R.id.widget_root, "setBackgroundResource", bgRes);
        views.setTextViewText(R.id.widget_title, title);
        views.setTextViewText(R.id.widget_subtitle, subtitle);
        views.setContentDescription(R.id.widget_root, title + ". " + subtitle);
        return views;
    }

    public static boolean hasWidgets(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        if (manager == null) {
            return false;
        }
        int[] ids = manager.getAppWidgetIds(
                new ComponentName(context, FixSoundWidgetProvider.class));
        return ids != null && ids.length > 0;
    }

    public static void refreshAll(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        if (manager == null) {
            return;
        }
        ComponentName provider = new ComponentName(context, FixSoundWidgetProvider.class);
        int[] ids = manager.getAppWidgetIds(provider);
        if (ids != null && ids.length > 0) {
            new FixSoundWidgetProvider().onUpdate(context, manager, ids);
        }
    }
}
