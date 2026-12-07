package com.tzswitch.zone;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/* loaded from: classes.dex */
public class TzRestoreReceiver extends BroadcastReceiver {
    public static final String ACTION_RESTORE = "com.tzswitch.zone.ACTION_RESTORE_ZONE";

    @Override // android.content.BroadcastReceiver
    public void onReceive(final Context context, Intent intent) {
        if (context == null) {
            return;
        }
        final String strReturnZone = TzStore.returnZone(context);
        TzStore.clearRestore(context);
        if (strReturnZone.length() == 0 || TzStore.ipAuto(context)) {
            return;
        }
        final BroadcastReceiver.PendingResult pendingResultGoAsync = goAsync();
        new Thread(new Runnable() { // from class: com.tzswitch.zone.TzRestoreReceiver.1
            @Override // java.lang.Runnable
            public void run() {
                try {
                    L10n.setLang(TzStore.appLang(context));
                    if (!strReturnZone.equals(TzBackend.readSystemZone())) {
                        TzBackend.setTimeZone(context, strReturnZone, "定时恢复");
                    }
                } catch (Throwable unused) {
                }
                pendingResultGoAsync.finish();
            }
        }, "tz-auto-restore").start();
    }
}
