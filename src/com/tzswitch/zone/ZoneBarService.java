package com.tzswitch.zone;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

/* loaded from: classes.dex */
public class ZoneBarService extends Service {
    private static final String CHANNEL = "zone_bar";
    private static final long MINUTE = 60000;
    private static final int NOTI_ID = 39448;
    public static volatile boolean running;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private final SimpleDateFormat fmt = new SimpleDateFormat("HH:mm", Locale.US);
    private final BroadcastReceiver clockReceiver = new BroadcastReceiver() { // from class: com.tzswitch.zone.ZoneBarService.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            ZoneBarService.this.push();
        }
    };
    private final Runnable tick = new Runnable() { // from class: com.tzswitch.zone.ZoneBarService.2
        @Override // java.lang.Runnable
        public void run() {
            if (TzStore.notifyBar(ZoneBarService.this) && !TzStore.ipAuto(ZoneBarService.this)) {
                ZoneBarService.this.push();
                ZoneBarService.this.ui.postDelayed(this, ZoneBarService.this.delayToNextMinute());
            } else {
                ZoneBarService.this.stopSelf();
            }
        }
    };

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public long delayToNextMinute() {
        return 60200 - (System.currentTimeMillis() % MINUTE);
    }

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
        L10n.setLang(TzStore.appLang(this));
        running = true;
        createChannel();
        startForeground(NOTI_ID, build());
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.intent.action.TIMEZONE_CHANGED");
        intentFilter.addAction("android.intent.action.TIME_SET");
        intentFilter.addAction("android.intent.action.TIME_TICK");
        try {
            int i = Build.VERSION.SDK_INT;
            BroadcastReceiver broadcastReceiver = this.clockReceiver;
            if (i >= 33) {
                registerReceiver(broadcastReceiver, intentFilter, 4);
            } else {
                registerReceiver(broadcastReceiver, intentFilter);
            }
        } catch (Throwable unused) {
        }
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int i, int i2) {
        L10n.setLang(TzStore.appLang(this));
        String action = intent == null ? null : intent.getAction();
        if ("stop".equals(action)) {
            stopSelf();
            return 2;
        }
        if ("refresh".equals(action)) {
            createChannel();
            push();
            return 1;
        }
        if ("prev".equals(action)) {
            switchStep(-1);
        } else if ("next".equals(action)) {
            switchStep(1);
        }
        startForeground(NOTI_ID, build());
        this.ui.removeCallbacks(this.tick);
        this.ui.postDelayed(this.tick, delayToNextMinute());
        return 1;
    }

    @Override // android.app.Service
    public void onDestroy() {
        running = false;
        this.ui.removeCallbacks(this.tick);
        try {
            unregisterReceiver(this.clockReceiver);
        } catch (Throwable unused) {
        }
        super.onDestroy();
    }

    private void switchStep(int i) {
        int size;
        if (TzStore.ipAuto(this)) {
            return;
        }
        List<String> listLoad = TzStore.load(this);
        if (listLoad.isEmpty()) {
            return;
        }
        int iIndexOf = listLoad.indexOf(TzBackend.readSystemZone());
        if (iIndexOf < 0) {
            size = i >= 0 ? 0 : listLoad.size() - 1;
        } else {
            size = ((iIndexOf + i) + listLoad.size()) % listLoad.size();
        }
        final String str = listLoad.get(size);
        new Thread(new Runnable() { // from class: com.tzswitch.zone.ZoneBarService.3
            @Override // java.lang.Runnable
            public void run() {
                TzBackend.setTimeZone(ZoneBarService.this, str, "通知栏");
                ZoneBarService.this.ui.post(new Runnable() { // from class: com.tzswitch.zone.ZoneBarService.3.1
                    @Override // java.lang.Runnable
                    public void run() {
                        ZoneBarService.this.push();
                    }
                });
            }
        }, "zone-bar-switch").start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void push() {
        NotificationManager notificationManager = (NotificationManager) getSystemService("notification");
        if (notificationManager != null) {
            notificationManager.notify(NOTI_ID, build());
        }
    }

    private void createChannel() {
        NotificationManager notificationManager;
        if (Build.VERSION.SDK_INT < 26 || (notificationManager = (NotificationManager) getSystemService("notification")) == null) {
            return;
        }
        notificationManager.deleteNotificationChannel("zone_bar_v2");
        NotificationChannel notificationChannel = new NotificationChannel(CHANNEL, L10n.t("通知栏常驻"), 2);
        notificationChannel.setShowBadge(false);
        notificationChannel.setSound(null, null);
        notificationChannel.enableVibration(false);
        notificationManager.createNotificationChannel(notificationChannel);
    }

    private Notification build() {
        Notification.Builder builder;
        String strT;
        L10n.setLang(TzStore.appLang(this));
        String systemZone = TzBackend.readSystemZone();
        if (systemZone == null || systemZone.length() == 0) {
            systemZone = TimeZone.getDefault().getID();
        }
        this.fmt.setTimeZone(TimeZone.getTimeZone(systemZone));
        String str = this.fmt.format(new Date());
        boolean zIpAuto = TzStore.ipAuto(this);
        Intent intent = new Intent(this, (Class<?>) MainActivity.class);
        intent.setFlags(603979776);
        PendingIntent activity = PendingIntent.getActivity(this, 0, intent, 201326592);
        PendingIntent service = PendingIntent.getService(this, 2, new Intent(this, (Class<?>) ZoneBarService.class).setAction("prev"), 201326592);
        PendingIntent service2 = PendingIntent.getService(this, 1, new Intent(this, (Class<?>) ZoneBarService.class).setAction("next"), 201326592);
        if (Build.VERSION.SDK_INT >= 26) {
            builder = new Notification.Builder(this, CHANNEL);
        } else {
            builder = new Notification.Builder(this);
        }
        if (zIpAuto) {
            strT = L10n.t("自动检测中 · 已锁定手动切换");
        } else {
            strT = TzCatalog.utcLabel(systemZone) + " · " + systemZone;
        }
        builder.setSmallIcon(R.drawable.ic_stat_tz).setColor(TzStore.accentColor(this)).setContentTitle(TzCatalog.name(systemZone) + " · " + str).setContentText(strT).setContentIntent(activity).setOngoing(true).setOnlyAlertOnce(true).setShowWhen(false);
        if (!zIpAuto) {
            List<String> listLoad = TzStore.load(this);
            if (listLoad.size() > 1) {
                builder.addAction(new Notification.Action.Builder((Icon) null, L10n.t("上一个"), service).build());
            }
            if (!listLoad.isEmpty()) {
                builder.addAction(new Notification.Action.Builder((Icon) null, L10n.t("下一个"), service2).build());
            }
        }
        return builder.build();
    }
}
