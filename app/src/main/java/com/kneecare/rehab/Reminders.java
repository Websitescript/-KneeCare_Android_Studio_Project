package com.kneecare.rehab;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

import java.util.Calendar;

/** Two daily reminders (morning and evening). Settings live in "kneecare_settings". */
final class Reminders {
    private Reminders() { }
    static final String CHANNEL = "kneecare_reminders";

    static SharedPreferences sp(Context c) { return c.getSharedPreferences("kneecare_settings", Context.MODE_PRIVATE); }

    static boolean on(Context c, int which) { return sp(c).getBoolean("rem" + which + "_on", false); }
    static int hour(Context c, int which) { return sp(c).getInt("rem" + which + "_h", which == 0 ? 8 : 19); }
    static int minute(Context c, int which) { return sp(c).getInt("rem" + which + "_m", 0); }

    static void set(Context c, int which, boolean on, int h, int m) {
        sp(c).edit().putBoolean("rem" + which + "_on", on).putInt("rem" + which + "_h", h).putInt("rem" + which + "_m", m).apply();
        scheduleAll(c);
    }

    static String timeText(Context c, int which) {
        int h = hour(c, which), m = minute(c, which);
        int h12 = h % 12 == 0 ? 12 : h % 12;
        return h12 + ":" + (m < 10 ? "0" : "") + m + (h < 12 ? " AM" : " PM");
    }

    private static PendingIntent pending(Context c, int which) {
        Intent i = new Intent(c, ReminderReceiver.class);
        i.putExtra("which", which);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getBroadcast(c, 100 + which, i, flags);
    }

    static void scheduleAll(Context c) {
        try {
            AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
            if (am == null) return;
            for (int which = 0; which < 2; which++) {
                PendingIntent pi = pending(c, which);
                am.cancel(pi);
                if (!on(c, which)) continue;
                Calendar t = Calendar.getInstance();
                t.set(Calendar.HOUR_OF_DAY, hour(c, which)); t.set(Calendar.MINUTE, minute(c, which));
                t.set(Calendar.SECOND, 0); t.set(Calendar.MILLISECOND, 0);
                if (t.getTimeInMillis() <= System.currentTimeMillis() + 5000) t.add(Calendar.DAY_OF_MONTH, 1);
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, t.getTimeInMillis(), pi);
            }
        } catch (Exception e) { }
    }

    static void notifyNow(Context c, int which) {
        try {
            NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;
            Notification.Builder b;
            if (Build.VERSION.SDK_INT >= 26) {
                NotificationChannel ch = new NotificationChannel(CHANNEL, "Exercise reminders", NotificationManager.IMPORTANCE_DEFAULT);
                nm.createNotificationChannel(ch);
                b = new Notification.Builder(c, CHANNEL);
            } else {
                b = new Notification.Builder(c);
            }
            Intent open = new Intent(c, MainActivity.class);
            open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            PendingIntent pi = PendingIntent.getActivity(c, 200 + which, open,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            b.setSmallIcon(R.drawable.ic_notif)
                    .setContentTitle("KneeCare")
                    .setContentText(which == 0 ? "Time for your morning exercises." : "Time for your evening exercises.")
                    .setContentIntent(pi)
                    .setAutoCancel(true);
            nm.notify(300 + which, b.build());
        } catch (Exception e) { }
    }
}
