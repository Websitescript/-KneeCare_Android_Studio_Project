package com.kneecare.rehab;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class ReminderReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) {
        Reminders.notifyNow(c, i.getIntExtra("which", 0));
        Reminders.scheduleAll(c);
    }
}
