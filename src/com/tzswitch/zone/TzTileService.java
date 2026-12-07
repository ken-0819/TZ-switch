package com.tzswitch.zone;

import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;
import android.widget.Toast;
import com.tzswitch.zone.TzBackend;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

/* loaded from: classes.dex */
public class TzTileService extends TileService {
    private final Handler ui = new Handler(Looper.getMainLooper());

    public static void requestRefresh(Context context) {
        if (context == null) {
            return;
        }
        try {
            TileService.requestListeningState(context, new ComponentName(context, (Class<?>) TzTileService.class));
        } catch (Throwable unused) {
        }
    }

    @Override // android.service.quicksettings.TileService
    public void onStartListening() {
        super.onStartListening();
        updateTileState(null);
    }

    @Override // android.service.quicksettings.TileService
    public void onClick() {
        super.onClick();
        L10n.setLang(TzStore.appLang(this));
        if (TzStore.ipAuto(this)) {
            updateTileState(L10n.t("检测中"));
            try {
                Intent intent = new Intent(this, (Class<?>) IpWatchService.class);
                if (Build.VERSION.SDK_INT >= 26) {
                    startForegroundService(intent);
                } else {
                    startService(intent);
                }
            } catch (Throwable unused) {
            }
            this.ui.postDelayed(new Runnable() { // from class: com.tzswitch.zone.TzTileService.1
                @Override // java.lang.Runnable
                public void run() {
                    TzTileService.this.updateTileState(null);
                }
            }, 1800L);
            return;
        }
        List<String> listLoad = TzStore.load(this);
        if (listLoad.isEmpty()) {
            Intent intent2 = new Intent(this, (Class<?>) MainActivity.class);
            intent2.addFlags(805306368);
            try {
                if (Build.VERSION.SDK_INT >= 34) {
                    startActivityAndCollapse(PendingIntent.getActivity(this, 39461, intent2, 201326592));
                    return;
                } else {
                    startActivityAndCollapse(intent2);
                    return;
                }
            } catch (Throwable unused2) {
                return;
            }
        }
        final String str = listLoad.get((listLoad.indexOf(TzBackend.readSystemZone()) + 1) % listLoad.size());
        updateTileState(TzCatalog.name(str) + "…");
        new Thread(new Runnable() { // from class: com.tzswitch.zone.TzTileService.2
            @Override // java.lang.Runnable
            public void run() {
                final TzBackend.Result timeZone = TzBackend.setTimeZone(TzTileService.this, str, "快捷磁贴");
                TzTileService.this.ui.post(new Runnable() { // from class: com.tzswitch.zone.TzTileService.2.1
                    @Override // java.lang.Runnable
                    public void run() {
                        TzTileService.this.updateTileState(null);
                        if (timeZone.ok || str.equals(TzBackend.readSystemZone())) {
                            return;
                        }
                        Toast.makeText(TzTileService.this, L10n.t("切换失败，请打开应用检查权限"), 0).show();
                    }
                });
            }
        }, "tz-tile-switch").start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateTileState(String str) {
        String strUtcLabel;
        Tile qsTile = getQsTile();
        if (qsTile == null) {
            return;
        }
        L10n.setLang(TzStore.appLang(this));
        String systemZone = TzBackend.readSystemZone();
        if (systemZone == null || systemZone.length() == 0) {
            systemZone = TimeZone.getDefault().getID();
        }
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("HH:mm", Locale.US);
        simpleDateFormat.setTimeZone(TimeZone.getTimeZone(systemZone));
        String str2 = simpleDateFormat.format(new Date());
        String strName = TzCatalog.name(systemZone);
        qsTile.setIcon(Icon.createWithResource(this, R.drawable.ic_stat_tz));
        qsTile.setState((!TzStore.load(this).isEmpty() || TzStore.ipAuto(this)) ? 2 : 1);
        if (str != null && str.length() > 0) {
            qsTile.setLabel(str);
        } else {
            qsTile.setLabel(strName + " · " + str2);
        }
        if (Build.VERSION.SDK_INT >= 29) {
            if (TzStore.ipAuto(this)) {
                strUtcLabel = L10n.t("IP自动") + " · " + TzCatalog.utcLabel(systemZone);
            } else {
                strUtcLabel = TzCatalog.utcLabel(systemZone);
            }
            qsTile.setSubtitle(strUtcLabel);
        }
        try {
            qsTile.updateTile();
        } catch (Throwable unused) {
        }
    }
}
