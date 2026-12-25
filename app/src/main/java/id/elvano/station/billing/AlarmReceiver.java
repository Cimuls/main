package id.elvano.station.billing;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class AlarmReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        int unitId = intent.getIntExtra("unit_id", 0);
        String label = intent.getStringExtra("unit_label");
        if (unitId < 1 || unitId > 6) return;

        context.getSharedPreferences("elvano_alarm_schedule", Context.MODE_PRIVATE).edit()
                .remove("at_" + unitId).remove("label_" + unitId).apply();
        AlarmService.add(context, unitId, label == null ? "Unit " + unitId : label);
    }
}
