package com.wadsiajdioas.healthmate.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.wadsiajdioas.healthmate.util.ReminderScheduler;

/** 设备重启后恢复喝水提醒闹钟。 */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            ReminderScheduler.reschedule(context);
        }
    }
}
