package com.wadsiajdioas.healthmate.util;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.SystemClock;

import com.wadsiajdioas.healthmate.receiver.WaterReminderReceiver;

/** 使用 AlarmManager 设置/取消循环喝水提醒。 */
public final class ReminderScheduler {
    private static final int REQUEST_CODE = 2001;

    private ReminderScheduler() {}

    private static PendingIntent pending(Context context) {
        Intent intent = new Intent(context, WaterReminderReceiver.class);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) flags |= PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getBroadcast(context, REQUEST_CODE, intent, flags);
    }

    public static void schedule(Context context, int intervalMinutes) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        long interval = Math.max(15, intervalMinutes) * 60L * 1000L;
        long first = SystemClock.elapsedRealtime() + interval;
        am.setInexactRepeating(AlarmManager.ELAPSED_REALTIME_WAKEUP, first, interval, pending(context));
    }

    public static void cancel(Context context) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am != null) am.cancel(pending(context));
    }

    public static void reschedule(Context context) {
        HealthPrefs prefs = new HealthPrefs(context);
        if (prefs.isReminderOn()) schedule(context, prefs.getReminderMinutes());
    }
}
