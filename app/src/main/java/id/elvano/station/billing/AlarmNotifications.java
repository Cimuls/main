package id.elvano.station.billing;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.SystemClock;
import android.provider.Settings;

public final class AlarmNotifications {
    static final String CHANNEL_ID = "elvano_billing_alarm";
    private static final String PREFS = "elvano_alarm_schedule";

    private AlarmNotifications() {}

    public static void createChannel(Context context) {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null && manager.getNotificationChannel(CHANNEL_ID) == null) {
                NotificationChannel channel = new NotificationChannel(
                        CHANNEL_ID, "Alarm Billing Elvano", NotificationManager.IMPORTANCE_HIGH);
                channel.setDescription("Peringatan ketika waktu bermain unit PS habis");
                channel.enableVibration(true);
                channel.setVibrationPattern(new long[]{0, 500, 250, 500, 250, 900});
                channel.setLockscreenVisibility(android.app.Notification.VISIBILITY_PUBLIC);
                manager.createNotificationChannel(channel);
            }
        }
    }

    public static void schedule(Context context, int unitId, String label, long delayMillis) {
        if (unitId < 1 || unitId > 6) return;
        long triggerAt = System.currentTimeMillis() + Math.max(1000L, delayMillis);
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putLong("at_" + unitId, triggerAt)
                .putString("label_" + unitId, label == null ? "PS" + unitId : label)
                .apply();

        AlarmManager manager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (manager == null) return;
        PendingIntent pending = pendingIntent(context, unitId, label);
        if (Build.VERSION.SDK_INT >= 31 && manager.canScheduleExactAlarms()) {
            manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending);
        } else if (Build.VERSION.SDK_INT >= 23) {
            manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending);
        } else {
            manager.set(AlarmManager.RTC_WAKEUP, triggerAt, pending);
        }
    }

    public static void cancel(Context context, int unitId) {
        if (unitId < 1 || unitId > 6) return;
        AlarmManager manager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (manager != null) manager.cancel(pendingIntent(context, unitId, "PS" + unitId));
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .remove("at_" + unitId).remove("label_" + unitId).apply();
        dismiss(context, unitId);
    }

    public static void dismiss(Context context, int unitId) {
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) manager.cancel(4100 + unitId);
    }

    static void restoreAfterBoot(Context context) {
        android.content.SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        for (int id = 1; id <= 6; id++) {
            long at = prefs.getLong("at_" + id, 0L);
            if (at > 0L) {
                String label = prefs.getString("label_" + id, "PS" + id);
                schedule(context, id, label, Math.max(1000L, at - System.currentTimeMillis()));
            }
        }
    }

    private static PendingIntent pendingIntent(Context context, int unitId, String label) {
        Intent intent = new Intent(context, AlarmReceiver.class);
        intent.putExtra("unit_id", unitId);
        intent.putExtra("unit_label", label == null ? "PS" + unitId : label);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getBroadcast(context, 4100 + unitId, intent, flags);
    }
}
