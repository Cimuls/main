package id.elvano.station.billing;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public class AlarmReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        int unitId = intent.getIntExtra("unit_id", 0);
        String label = intent.getStringExtra("unit_label");
        if (unitId < 1 || unitId > 6) return;

        AlarmNotifications.createChannel(context);
        Intent openApp = new Intent(context, MainActivity.class);
        openApp.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent content = PendingIntent.getActivity(context, 5100 + unitId, openApp,
                PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0));

        Notification.Builder builder = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(context, AlarmNotifications.CHANNEL_ID)
                : new Notification.Builder(context).setPriority(Notification.PRIORITY_MAX)
                    .setDefaults(Notification.DEFAULT_ALL);
        Notification notification = builder
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle("Waktu bermain habis!")
                .setContentText((label == null ? "Unit PS" : label) + " telah selesai.")
                .setStyle(new Notification.BigTextStyle().bigText(
                        (label == null ? "Unit PS" : label) + " telah mencapai batas waktu. Buka ELVANO STATION BILLING untuk checkout."))
                .setCategory(Notification.CATEGORY_ALARM)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .setAutoCancel(false)
                .setContentIntent(content)
                .build();

        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) manager.notify(4100 + unitId, notification);
        context.getSharedPreferences("elvano_alarm_schedule", Context.MODE_PRIVATE).edit()
                .remove("at_" + unitId).remove("label_" + unitId).apply();
    }
}
