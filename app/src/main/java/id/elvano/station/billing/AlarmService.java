package id.elvano.station.billing;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class AlarmService extends Service {
    public static final String ACTION_ADD = "id.elvano.station.billing.ALARM_ADD";
    public static final String ACTION_REMOVE = "id.elvano.station.billing.ALARM_REMOVE";
    public static final String ACTION_TEST = "id.elvano.station.billing.ALARM_TEST";
    public static final String ACTION_STOP = "id.elvano.station.billing.ALARM_STOP";
    private static final int NOTIFICATION_ID = 4199;
    private static final String CHANNEL_ID = "elvano_billing_alarm_voice";
    private static final long REPEAT_MS = 4200L;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Map<Integer, String> activeUnits = new LinkedHashMap<>();
    private ToneGenerator tone;
    private TextToSpeech tts;
    private boolean ttsReady = false;
    private boolean testMode = false;
    private boolean testSpoken = false;
    private Runnable repeatTask;
    private Runnable debounceTask;

    public static void add(Context context, int unitId, String label) {
        Intent i = new Intent(context, AlarmService.class).setAction(ACTION_ADD)
                .putExtra("unit_id", unitId).putExtra("unit_label", label);
        start(context, i);
    }

    public static void remove(Context context, int unitId) {
        Intent i = new Intent(context, AlarmService.class).setAction(ACTION_REMOVE)
                .putExtra("unit_id", unitId);
        context.startService(i);
    }

    public static void test(Context context) {
        Intent i = new Intent(context, AlarmService.class).setAction(ACTION_TEST);
        start(context, i);
    }

    public static void stop(Context context) {
        context.stopService(new Intent(context, AlarmService.class));
    }

    private static void start(Context context, Intent intent) {
        if (Build.VERSION.SDK_INT >= 26) context.startForegroundService(intent);
        else context.startService(intent);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        try { tone = new ToneGenerator(AudioManager.STREAM_ALARM, 90); }
        catch (Exception ignored) { tone = null; }
        createChannel();
        tts = new TextToSpeech(getApplicationContext(), status -> {
            if (status == TextToSpeech.SUCCESS && tts != null) {
                try {
                    int result = tts.setLanguage(new Locale("id", "ID"));
                    ttsReady = result != TextToSpeech.LANG_MISSING_DATA &&
                            result != TextToSpeech.LANG_NOT_SUPPORTED;
                    if (ttsReady) tts.setSpeechRate(0.92f);
                    tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                        @Override public void onStart(String id) { }
                        @Override public void onDone(String id) { }
                        @Override public void onError(String id) { }
                    });
                    if (testMode && !testSpoken && ttsReady) {
                        testSpoken = true;
                        speak("Perhatian, Unit 1 sudah habis.");
                    }
                } catch (Exception ignored) {
                    ttsReady = false;
                }
            }
        });
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent == null ? ACTION_ADD : intent.getAction();
        if (ACTION_STOP.equals(action)) {
            stopAlarmNow();
            return START_NOT_STICKY;
        }

        if (ACTION_ADD.equals(action)) {
            int id = intent.getIntExtra("unit_id", 0);
            String label = intent.getStringExtra("unit_label");
            if (id >= 1 && id <= 6) {
                activeUnits.put(id, label == null || label.trim().isEmpty() ? "Unit " + id : label.trim());
                testMode = false;
            }
        } else if (ACTION_REMOVE.equals(action)) {
            activeUnits.remove(intent.getIntExtra("unit_id", 0));
            if (activeUnits.isEmpty()) {
                stopAlarmNow();
                return START_NOT_STICKY;
            }
        } else if (ACTION_TEST.equals(action)) {
            activeUnits.clear();
            activeUnits.put(0, "Unit 1");
            testMode = true;
            testSpoken = false;
        }

        startForeground(NOTIFICATION_ID, buildNotification());
        updateNotification();
        if (testMode) {
            handler.removeCallbacksAndMessages(null);
            playDoubleBeep();
            if (ttsReady && !testSpoken) {
                testSpoken = true;
                speak("Perhatian, Unit 1 sudah habis.");
            }
            handler.postDelayed(this::stopAlarmNow, 6500L);
        } else {
            scheduleAnnouncement(300L);
            scheduleRepeat();
        }
        return START_NOT_STICKY;
    }

    private void scheduleAnnouncement(long delay) {
        if (debounceTask != null) handler.removeCallbacks(debounceTask);
        debounceTask = () -> announceCurrentUnits();
        handler.postDelayed(debounceTask, delay);
    }

    private void scheduleRepeat() {
        if (repeatTask != null) handler.removeCallbacks(repeatTask);
        repeatTask = new Runnable() {
            @Override public void run() {
                if (activeUnits.isEmpty() || testMode) return;
                announceCurrentUnits();
                handler.postDelayed(this, REPEAT_MS);
            }
        };
        handler.postDelayed(repeatTask, REPEAT_MS);
    }

    private void announceCurrentUnits() {
        if (activeUnits.isEmpty() || testMode) return;
        StringBuilder names = new StringBuilder();
        for (String label : activeUnits.values()) {
            if (names.length() > 0) names.append(" dan ");
            names.append(label);
        }
        playDoubleBeep();
        speak("Perhatian, " + names + " sudah habis.");
        updateNotification();
    }

    private void playDoubleBeep() {
        try {
            if (tone != null) {
                tone.startTone(ToneGenerator.TONE_PROP_BEEP, 180);
                handler.postDelayed(() -> {
                    if (tone != null) tone.startTone(ToneGenerator.TONE_PROP_BEEP2, 180);
                }, 260L);
            }
        } catch (Exception ignored) { }
    }

    private void speak(String message) {
        try {
            if (ttsReady && tts != null) {
                tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "ELVANO_ALARM_" + System.currentTimeMillis());
            }
        } catch (Exception ignored) { /* Beep remains available without Indonesian voice data. */ }
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationManager nm = getSystemService(NotificationManager.class);
            if (nm != null && nm.getNotificationChannel(CHANNEL_ID) == null) {
                NotificationChannel channel = new NotificationChannel(
                        CHANNEL_ID, "Alarm Suara Billing Elvano", NotificationManager.IMPORTANCE_HIGH);
                channel.setDescription("Alarm suara ketika waktu bermain unit PS habis");
                channel.setSound(null, null);
                channel.enableVibration(true);
                channel.setVibrationPattern(new long[]{0, 300, 150, 300});
                nm.createNotificationChannel(channel);
            }
        }
    }

    private Notification buildNotification() {
        PendingIntent stopPending = PendingIntent.getBroadcast(this, 6199,
                new Intent(this, AlarmControlReceiver.class).setAction(ACTION_STOP),
                PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0));
        String names = activeUnits.isEmpty() ? "Tes suara alarm" : joinNames();
        Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, CHANNEL_ID)
                : new Notification.Builder(this).setPriority(Notification.PRIORITY_HIGH);
        return b.setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle(testMode ? "Tes Alarm + Suara" : "Waktu bermain habis!")
                .setContentText(names)
                .setCategory(Notification.CATEGORY_ALARM)
                .setOngoing(!testMode)
                .setAutoCancel(false)
                .addAction(android.R.drawable.ic_media_pause, "STOP", stopPending)
                .build();
    }

    private String joinNames() {
        StringBuilder names = new StringBuilder();
        for (String label : activeUnits.values()) {
            if (names.length() > 0) names.append(", ");
            names.append(label);
        }
        return names.toString();
    }

    private void updateNotification() {
        NotificationManager nm = getSystemService(NotificationManager.class);
        if (nm != null) nm.notify(NOTIFICATION_ID, buildNotification());
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(NOTIFICATION_ID, buildNotification(), android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
        } else {
            startForeground(NOTIFICATION_ID, buildNotification());
        }
    }

    private void stopAlarmNow() {
        handler.removeCallbacksAndMessages(null);
        activeUnits.clear();
        testMode = false;
        testSpoken = false;
        if (tts != null) {
            try { tts.stop(); } catch (Exception ignored) { }
        }
        if (tone != null) {
            try { tone.stopTone(); } catch (Exception ignored) { }
        }
        stopForeground(true);
        stopSelf();
    }

    @Override public IBinder onBind(Intent intent) { return null; }

    @Override
    public void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        if (tts != null) { tts.stop(); tts.shutdown(); tts = null; }
        if (tone != null) { tone.release(); tone = null; }
        super.onDestroy();
    }
}
