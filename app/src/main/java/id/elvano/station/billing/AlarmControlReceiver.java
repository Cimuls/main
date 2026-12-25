package id.elvano.station.billing;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class AlarmControlReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (AlarmService.ACTION_STOP.equals(intent.getAction())) {
            AlarmService.stop(context);
            for (int id = 1; id <= 6; id++) AlarmNotifications.dismiss(context, id);
        }
    }
}
