package com.fixvolume.app;

import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.app.job.JobService;
import android.content.ComponentName;
import android.provider.Settings;
import android.content.Context;

/**
 * Watches system ringer/DND/volume settings via JobScheduler content URI
 * triggers so the home-screen widget updates without any background service.
 */
public final class SoundWatchJobService extends JobService {

    private static final int JOB_ID = 4102;

    @Override
    public boolean onStartJob(JobParameters params) {
        FixSoundWidgetProvider.refreshAll(getApplicationContext());
        if (FixSoundWidgetProvider.hasWidgets(getApplicationContext())) {
            schedule(getApplicationContext());
        }
        return false;
    }

    @Override
    public boolean onStopJob(JobParameters params) {
        return false;
    }

    public static void schedule(Context context) {
        JobScheduler scheduler = context.getSystemService(JobScheduler.class);
        if (scheduler == null) {
            return;
        }
        JobInfo.Builder builder = new JobInfo.Builder(
                JOB_ID, new ComponentName(context, SoundWatchJobService.class))
                .addTriggerContentUri(new JobInfo.TriggerContentUri(
                        Settings.Global.CONTENT_URI,
                        JobInfo.TriggerContentUri.FLAG_NOTIFY_FOR_DESCENDANTS))
                .addTriggerContentUri(new JobInfo.TriggerContentUri(
                        Settings.System.CONTENT_URI,
                        JobInfo.TriggerContentUri.FLAG_NOTIFY_FOR_DESCENDANTS))
                .setTriggerContentUpdateDelay(0)
                .setTriggerContentMaxDelay(500);
        try {
            scheduler.schedule(builder.build());
        } catch (RuntimeException ignored) {
        }
    }

    public static void cancel(Context context) {
        JobScheduler scheduler = context.getSystemService(JobScheduler.class);
        if (scheduler != null) {
            scheduler.cancel(JOB_ID);
        }
    }
}
