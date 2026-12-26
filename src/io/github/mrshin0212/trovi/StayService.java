package io.github.mrshin0212.trovi;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.IBinder;

/** Nút "Giữ app luôn thức": treo một thông báo nhỏ, đổi lại Android để yên cho app chạy. Dùng khi chuông của WakeJob không ăn thua. */
public class StayService extends Service {
    private static final String CHANNEL = "giu_thuc";

    private static StayService running;

    static void settle(Context c, boolean wanted) {
        boolean stay = wanted && Voice.stay(c);
        if (stay == (running != null)) return;
        if (!stay) {
            running.stopSelf();
            running = null;
        } else try {
            c.startForegroundService(new Intent(c, StayService.class));
        } catch (IllegalStateException | SecurityException e) {
            Voice.log(c, "máy chưa cho giữ app thức lúc này");
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        running = this;
        Watch.get(this);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int id) {
        getSystemService(NotificationManager.class).createNotificationChannel(
                new NotificationChannel(CHANNEL, "Giữ app luôn thức", NotificationManager.IMPORTANCE_LOW));
        startForeground(1, new Notification.Builder(this, CHANNEL)
                .setSmallIcon(android.R.drawable.ic_btn_speak_now)
                .setContentTitle("Trovi đang chờ câu gọi")
                .setContentText("Bấm vào đây để tắt.")
                .setShowWhen(false)
                .setForegroundServiceBehavior(Notification.FOREGROUND_SERVICE_IMMEDIATE)
                .setContentIntent(PendingIntent.getActivity(this, 0, new Intent(this, VoiceActivity.class), PendingIntent.FLAG_IMMUTABLE))
                .build());
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        if (running == this) running = null;
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
