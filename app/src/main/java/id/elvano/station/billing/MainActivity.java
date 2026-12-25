package id.elvano.station.billing;

import android.Manifest;
import android.app.Activity;
import android.app.AlarmManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {
    private WebView webView;
    private boolean askedExactAlarm = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        AlarmNotifications.createChannel(this);
        requestNotificationPermission();

        webView = new WebView(this);
        setContentView(webView);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);

        webView.addJavascriptInterface(new AlarmBridge(), "ElvanoAlarm");
        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient());
        webView.loadUrl("file:///android_asset/index.html");
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 &&
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 2201);
        }
    }

    private void requestExactAlarmAccessIfNeeded() {
        if (Build.VERSION.SDK_INT >= 31 && !askedExactAlarm) {
            AlarmManager manager = (AlarmManager) getSystemService(ALARM_SERVICE);
            if (manager != null && !manager.canScheduleExactAlarms()) {
                askedExactAlarm = true;
                try {
                    Intent intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                            Uri.parse("package:" + getPackageName()));
                    startActivity(intent);
                } catch (Exception ignored) { }
            }
        }
    }

    private class AlarmBridge {
        @JavascriptInterface
        public void schedule(int unitId, String label, long delayMillis) {
            runOnUiThread(() -> {
                requestExactAlarmAccessIfNeeded();
                AlarmNotifications.schedule(MainActivity.this, unitId, label, delayMillis);
            });
        }

        @JavascriptInterface
        public void cancel(int unitId) {
            runOnUiThread(() -> {
                AlarmNotifications.cancel(MainActivity.this, unitId);
                AlarmService.remove(MainActivity.this, unitId);
            });
        }

        @JavascriptInterface
        public void stopNotification(int unitId) {
            runOnUiThread(() -> {
                AlarmNotifications.dismiss(MainActivity.this, unitId);
                AlarmService.remove(MainActivity.this, unitId);
            });
        }

        @JavascriptInterface
        public void startAlarm(int unitId, String label) {
            AlarmService.add(MainActivity.this, unitId, label);
        }

        @JavascriptInterface
        public void stopAllAlarms() {
            AlarmService.stop(MainActivity.this);
        }

        @JavascriptInterface
        public void testAlarmSound() {
            AlarmService.test(MainActivity.this);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (webView != null) {
            webView.postDelayed(() -> webView.evaluateJavascript(
                    "if (typeof syncNativeAlarms === 'function') syncNativeAlarms();", null), 500);
        }
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.removeJavascriptInterface("ElvanoAlarm");
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}
