package io.github.mrshin0212.trovi;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Máy vừa khởi động lại thì chuông đã mất: cho app chạy một lần để đặt lại. */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        Watch.get(context);
    }
}
