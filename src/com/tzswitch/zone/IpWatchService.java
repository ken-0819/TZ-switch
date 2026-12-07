package com.tzswitch.zone;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.TrafficStats;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import com.tzswitch.zone.IpLocator;

/* loaded from: classes.dex */
public class IpWatchService extends Service {
    private static final String CHANNEL = "ip_watch";
    private static final long FAST = 2000;
    private static final long NET_DEBOUNCE = 1200;
    private static final int NOTI_ID = 39447;
    private static final long SLOW = 6000;
    private static final long TRAFFIC_COOLDOWN = 15000;
    private static final long TRAFFIC_SAMPLE = 30000;
    private static final long TRAFFIC_THRESHOLD = 1048576;
    public static volatile boolean running;
    private ConnectivityManager connectivityManager;
    private Handler handler;
    private long lastSwitchAt;
    private long lastTrafficCheckAt;
    private Network lastValidatedNetwork;
    private boolean lastVpnState;
    private volatile long networkWatchArmedAt;
    private boolean networkWatchRegistered;
    private volatile String pendingNetworkReason;
    private volatile boolean stopped;
    private HandlerThread thread;
    private boolean trafficWatchRegistered;
    private boolean vpnStateKnown;
    private long interval = FAST;
    private String lastText = "";
    private String lastLang = "";
    private final Object networkLock = new Object();
    private long lastTrafficBytes = -1;
    private final Runnable poll = new Runnable() { // from class: com.tzswitch.zone.IpWatchService.1
        @Override // java.lang.Runnable
        public void run() {
            if (IpWatchService.this.stopped) {
                return;
            }
            boolean zIpAuto = TzStore.ipAuto(IpWatchService.this);
            IpWatchService ipWatchService = IpWatchService.this;
            if (!zIpAuto) {
                ipWatchService.stopSelf();
                return;
            }
            L10n.setLang(TzStore.appLang(ipWatchService));
            boolean zDetectTimer = TzStore.detectTimer(IpWatchService.this);
            long jIpInterval = TzStore.ipInterval(IpWatchService.this);
            if (jIpInterval <= 0) {
                jIpInterval = IpWatchService.FAST;
            }
            IpLocator.Result resultLookup = IpLocator.lookup();
            IpWatchService ipWatchService2 = IpWatchService.this;
            if (resultLookup != null) {
                ipWatchService2.interval = jIpInterval;
                String str = resultLookup.zone;
                String strDefaultCity = TzStore.defaultCity(IpWatchService.this, TzCatalog.offsetMinutes(resultLookup.zone));
                if (strDefaultCity.length() > 0) {
                    str = strDefaultCity;
                }
                TzStore.setIpZone(IpWatchService.this, str);
                TzStore.setIpCheckedAt(IpWatchService.this, System.currentTimeMillis());
                if (!str.equals(TzBackend.readSystemZone()) && System.currentTimeMillis() - IpWatchService.this.lastSwitchAt > 8000) {
                    IpWatchService.this.lastSwitchAt = System.currentTimeMillis();
                    TzBackend.setTimeZone(IpWatchService.this, str, "IP自动");
                }
                IpWatchService.this.updateNotification(str);
            } else {
                ipWatchService2.interval = Math.max(jIpInterval * 3, IpWatchService.SLOW);
                if (!zDetectTimer) {
                    IpWatchService.this.updateNotificationText(L10n.t("检测失败，等待下一次触发重试"));
                }
            }
            if (!zDetectTimer || IpWatchService.this.handler == null) {
                return;
            }
            IpWatchService.this.handler.postDelayed(this, IpWatchService.this.interval);
        }
    };
    private final ConnectivityManager.NetworkCallback networkCallback = new ConnectivityManager.NetworkCallback() { // from class: com.tzswitch.zone.IpWatchService.2
        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onCapabilitiesChanged(Network network, NetworkCapabilities networkCapabilities) {
            boolean z;
            if (networkCapabilities == null) {
                return;
            }
            boolean[] zArrDetectFlags = TzStore.detectFlags(IpWatchService.this);
            boolean z2 = true;
            if (zArrDetectFlags[1] && networkCapabilities.hasCapability(16)) {
                synchronized (IpWatchService.this.networkLock) {
                    if (network != null) {
                        if (!network.equals(IpWatchService.this.lastValidatedNetwork)) {
                            IpWatchService.this.lastValidatedNetwork = network;
                            z = true;
                        }
                    }
                    z = false;
                }
                if (z) {
                    IpWatchService.this.scheduleNetworkCheck("网络已变化，正在重新检测…");
                }
            }
            if (zArrDetectFlags[3]) {
                boolean zHasTransport = networkCapabilities.hasTransport(4);
                synchronized (IpWatchService.this.networkLock) {
                    boolean z3 = IpWatchService.this.vpnStateKnown;
                    IpWatchService ipWatchService = IpWatchService.this;
                    if (!z3) {
                        ipWatchService.vpnStateKnown = true;
                        IpWatchService.this.lastVpnState = zHasTransport;
                    } else if (zHasTransport != ipWatchService.lastVpnState) {
                        IpWatchService.this.lastVpnState = zHasTransport;
                    }
                    z2 = false;
                }
                if (z2) {
                    IpWatchService.this.scheduleNetworkCheck("VPN状态变化，正在重新检测…");
                }
            }
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onLost(Network network) {
            boolean z;
            boolean[] zArrDetectFlags = TzStore.detectFlags(IpWatchService.this);
            if (zArrDetectFlags[1]) {
                synchronized (IpWatchService.this.networkLock) {
                    if (network != null) {
                        if (network.equals(IpWatchService.this.lastValidatedNetwork)) {
                            IpWatchService.this.lastValidatedNetwork = null;
                        }
                    }
                }
            }
            if (zArrDetectFlags[3]) {
                synchronized (IpWatchService.this.networkLock) {
                    z = IpWatchService.this.vpnStateKnown && IpWatchService.this.lastVpnState;
                    IpWatchService.this.vpnStateKnown = true;
                    IpWatchService.this.lastVpnState = false;
                }
                if (z) {
                    IpWatchService.this.scheduleNetworkCheck("VPN状态变化，正在重新检测…");
                }
            }
        }
    };
    private final Runnable networkCheck = new Runnable() { // from class: com.tzswitch.zone.IpWatchService.3
        @Override // java.lang.Runnable
        public void run() {
            if (IpWatchService.this.stopped || IpWatchService.this.handler == null) {
                return;
            }
            boolean[] zArrDetectFlags = TzStore.detectFlags(IpWatchService.this);
            if (zArrDetectFlags[1] || zArrDetectFlags[3]) {
                String str = IpWatchService.this.pendingNetworkReason;
                if (str == null) {
                    str = "网络已变化，正在重新检测…";
                }
                IpWatchService.this.updateNotificationText(L10n.t(str));
                IpWatchService.this.handler.removeCallbacks(IpWatchService.this.poll);
                IpWatchService.this.handler.post(IpWatchService.this.poll);
            }
        }
    };
    private final Runnable trafficTick = new Runnable() { // from class: com.tzswitch.zone.IpWatchService.4
        @Override // java.lang.Runnable
        public void run() {
            if (IpWatchService.this.stopped || IpWatchService.this.handler == null || !TzStore.detectTraffic(IpWatchService.this)) {
                return;
            }
            long jCurrentTimeMillis = System.currentTimeMillis();
            long jTrafficBytes = IpWatchService.this.trafficBytes();
            if (jTrafficBytes >= 0) {
                if (IpWatchService.this.lastTrafficBytes < 0 || jTrafficBytes < IpWatchService.this.lastTrafficBytes) {
                    IpWatchService.this.lastTrafficBytes = jTrafficBytes;
                } else if (jTrafficBytes - IpWatchService.this.lastTrafficBytes >= IpWatchService.TRAFFIC_THRESHOLD && jCurrentTimeMillis - IpWatchService.this.lastTrafficCheckAt >= IpWatchService.TRAFFIC_COOLDOWN) {
                    IpWatchService.this.lastTrafficBytes = jTrafficBytes;
                    IpWatchService.this.lastTrafficCheckAt = jCurrentTimeMillis;
                    IpWatchService.this.updateNotificationText(L10n.t("流量变化，正在重新检测…"));
                    IpWatchService.this.handler.removeCallbacks(IpWatchService.this.poll);
                    IpWatchService.this.handler.post(IpWatchService.this.poll);
                }
            }
            IpWatchService.this.handler.postDelayed(this, IpWatchService.TRAFFIC_SAMPLE);
        }
    };

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void scheduleNetworkCheck(String str) {
        if (this.stopped || this.handler == null || System.currentTimeMillis() - this.networkWatchArmedAt < FAST) {
            return;
        }
        this.pendingNetworkReason = str;
        this.handler.removeCallbacks(this.networkCheck);
        this.handler.postDelayed(this.networkCheck, NET_DEBOUNCE);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public long trafficBytes() {
        long totalRxBytes = TrafficStats.getTotalRxBytes();
        long totalTxBytes = TrafficStats.getTotalTxBytes();
        if (totalRxBytes < 0 || totalTxBytes < 0) {
            return -1L;
        }
        return totalRxBytes + totalTxBytes;
    }

    private void updateNetworkWatch() {
        boolean[] zArrDetectFlags = TzStore.detectFlags(this);
        boolean z = TzStore.ipAuto(this) && (zArrDetectFlags[1] || zArrDetectFlags[3]);
        if (z == this.networkWatchRegistered) {
            return;
        }
        if (!z) {
            stopNetworkWatch();
            return;
        }
        try {
            ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService("connectivity");
            this.connectivityManager = connectivityManager;
            if (connectivityManager == null) {
                return;
            }
            synchronized (this.networkLock) {
                this.lastValidatedNetwork = null;
                this.vpnStateKnown = false;
                this.lastVpnState = false;
            }
            this.networkWatchRegistered = true;
            this.networkWatchArmedAt = System.currentTimeMillis();
            this.connectivityManager.registerDefaultNetworkCallback(this.networkCallback);
        } catch (Throwable unused) {
            this.networkWatchRegistered = false;
        }
    }

    private void stopNetworkWatch() {
        if (this.networkWatchRegistered) {
            try {
                ConnectivityManager connectivityManager = this.connectivityManager;
                if (connectivityManager != null) {
                    connectivityManager.unregisterNetworkCallback(this.networkCallback);
                }
            } catch (Throwable unused) {
            }
            this.networkWatchRegistered = false;
            synchronized (this.networkLock) {
                this.lastValidatedNetwork = null;
                this.vpnStateKnown = false;
                this.lastVpnState = false;
            }
            Handler handler = this.handler;
            if (handler != null) {
                handler.removeCallbacks(this.networkCheck);
            }
        }
    }

    private void updateTrafficWatch() {
        boolean z = TzStore.ipAuto(this) && TzStore.detectTraffic(this);
        if (z == this.trafficWatchRegistered) {
            return;
        }
        this.trafficWatchRegistered = z;
        if (z) {
            this.lastTrafficBytes = trafficBytes();
            this.lastTrafficCheckAt = System.currentTimeMillis();
            Handler handler = this.handler;
            if (handler != null) {
                handler.removeCallbacks(this.trafficTick);
                this.handler.postDelayed(this.trafficTick, TRAFFIC_SAMPLE);
                return;
            }
            return;
        }
        Handler handler2 = this.handler;
        if (handler2 != null) {
            handler2.removeCallbacks(this.trafficTick);
        }
    }

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
        L10n.setLang(TzStore.appLang(this));
        this.lastLang = L10n.lang();
        running = true;
        createChannel();
        startForeground(NOTI_ID, notification(L10n.t("正在检测网络 IP…")));
        HandlerThread handlerThread = new HandlerThread("ip-watch");
        this.thread = handlerThread;
        handlerThread.start();
        this.handler = new Handler(this.thread.getLooper());
        updateNetworkWatch();
        updateTrafficWatch();
        this.handler.post(this.poll);
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int i, int i2) {
        L10n.setLang(TzStore.appLang(this));
        String action = intent == null ? null : intent.getAction();
        if ("stop".equals(action)) {
            stopSelf();
            return 2;
        }
        if ("refresh_lang".equals(action) || "refresh".equals(action)) {
            createChannel();
            this.lastLang = L10n.lang();
            this.lastText = "";
            String strIpZone = TzStore.ipZone(this);
            if (strIpZone.length() > 0) {
                updateNotification(strIpZone);
            } else {
                updateNotificationText(L10n.t("正在检测网络 IP…"));
            }
            return 1;
        }
        startForeground(NOTI_ID, notification(this.lastText.length() == 0 ? L10n.t("正在检测网络 IP…") : this.lastText));
        if (this.handler == null) {
            return 1;
        }
        updateNetworkWatch();
        updateTrafficWatch();
        this.handler.removeCallbacks(this.poll);
        this.handler.post(this.poll);
        return 1;
    }

    @Override // android.app.Service
    public void onDestroy() {
        this.stopped = true;
        stopNetworkWatch();
        this.trafficWatchRegistered = false;
        running = false;
        Handler handler = this.handler;
        if (handler != null) {
            handler.removeCallbacks(this.poll);
            this.handler.removeCallbacks(this.networkCheck);
            this.handler.removeCallbacks(this.trafficTick);
        }
        HandlerThread handlerThread = this.thread;
        if (handlerThread != null) {
            handlerThread.quitSafely();
        }
        super.onDestroy();
    }

    private void createChannel() {
        NotificationManager notificationManager;
        if (Build.VERSION.SDK_INT < 26 || (notificationManager = (NotificationManager) getSystemService("notification")) == null) {
            return;
        }
        notificationManager.deleteNotificationChannel("ip_watch_v2");
        NotificationChannel notificationChannel = new NotificationChannel(CHANNEL, L10n.t("自动时区"), 2);
        notificationChannel.setShowBadge(false);
        notificationChannel.setSound(null, null);
        notificationChannel.enableVibration(false);
        notificationManager.createNotificationChannel(notificationChannel);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateNotification(String str) {
        updateNotificationText(TzCatalog.name(str) + " · " + TzCatalog.utcLabel(str) + " · " + str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateNotificationText(String str) {
        String strLang = L10n.lang();
        if (str != null) {
            if (str.equals(this.lastText) && strLang.equals(this.lastLang)) {
                return;
            }
            this.lastText = str;
            this.lastLang = strLang;
            NotificationManager notificationManager = (NotificationManager) getSystemService("notification");
            if (notificationManager != null) {
                notificationManager.notify(NOTI_ID, notification(str));
            }
        }
    }

    private Notification notification(String str) {
        Notification.Builder builder;
        Intent intent = new Intent(this, (Class<?>) MainActivity.class);
        intent.setFlags(603979776);
        PendingIntent activity = PendingIntent.getActivity(this, 0, intent, 201326592);
        if (Build.VERSION.SDK_INT >= 26) {
            builder = new Notification.Builder(this, CHANNEL);
        } else {
            builder = new Notification.Builder(this);
        }
        builder.setSmallIcon(R.drawable.ic_stat_tz).setColor(TzStore.accentColor(this)).setContentTitle(L10n.t("按 IP 自动切换时区")).setContentText(str).setContentIntent(activity).setOngoing(true).setOnlyAlertOnce(true).setShowWhen(false);
        return builder.build();
    }
}
