package io.github.mrshin0212.trovi;

import android.app.Notification;
import android.content.ComponentName;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import io.github.mrshin0212.trovi.core.MicLesson;
import java.util.ArrayList;
import java.util.List;

/**
 * Hệ thống nối với lớp này nhờ quyền đọc thông báo, và báo cho nó khi trợ lý của vivo treo thông báo. Android vì thế ưu tiên giữ app
 * chạy; riêng vivo vẫn cho app ngủ như thường. Không đọc nội dung thông báo. Việc nhận ra trợ lý nằm ở Watch.
 */
public class AssistantWatcher extends NotificationListenerService {
    /** App vừa chạy mà quá chừng này máy vẫn chưa nối thì xin nối lại. */
    private static final long CONNECT_MS = 3000;

    /** null khi máy chưa nối với app. */
    private static AssistantWatcher running;

    private final Handler handler = new Handler(Looper.getMainLooper());

    /** Hệ thống đang nối và sẽ báo khi có việc. */
    static boolean connected() {
        return running != null;
    }

    /**
     * Gọi mỗi lần app được mở hay được đánh thức. Có lúc quyền vẫn còn mà máy đã bỏ hẳn lớp này, không tự nối lại nữa. Khi đó phải ngắt
     * rồi mới xin nối: chỉ xin nối thì máy bỏ qua, vì sổ của nó vẫn ghi là đang nối.
     */
    static void mend(Context c) {
        Context app = c.getApplicationContext();
        if (running != null || Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) return;
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (running != null || !Voice.mayRead(app)) return;
            ComponentName me = new ComponentName(app, AssistantWatcher.class);
            requestUnbind(me);
            requestRebind(me);
            Voice.log(app, "máy không nối với app, đã xin nối lại");
        }, CONNECT_MS);
    }

    @Override
    public void onListenerConnected() {
        StatusBarNotification[] all = active(null);
        if (all == null) {
            // Nối lại được thật thì máy sẽ báo lần nữa; không thì lần tới app được đánh thức, mend() lo.
            Voice.log(this, "máy nối với app rồi bỏ ngay");
            return;
        }
        running = this;
        List<String> hanging = new ArrayList<>();
        for (StatusBarNotification n : all) if (Voice.isAssistant(this, n.getPackageName())) hanging.add(n.getKey());
        Watch.get(this).connected(hanging);
        Voice.log(this, "máy nối với app" + (hanging.isEmpty() ? "" : ", trợ lý đang treo sẵn " + hanging.size() + " thông báo"));
    }

    /**
     * Các thông báo đang treo có khoá này, hay tất cả khi không nêu khoá. Trả về null khi máy đã bỏ app mà lời báo bỏ chưa tới: quyền vừa bật
     * lại bị tắt ngay, hoặc app vừa xin nối lại. Lúc đó Android báo lỗi bảo mật, để vậy thì app văng (gặp trên máy ảo).
     */
    private StatusBarNotification[] active(String key) {
        try {
            return key == null ? getActiveNotifications() : getActiveNotifications(new String[] {key});
        } catch (SecurityException e) {
            return null;
        }
    }

    @Override
    public void onListenerDisconnected() {
        stop();
        Voice.log(this, "máy ngắt app");
    }

    @Override
    public void onDestroy() {
        stop();
        super.onDestroy();
    }

    private void stop() {
        if (running == this) running = null;
        handler.removeCallbacksAndMessages(null);
        // Người dùng vừa thu lại quyền thì thôi, không canh nữa.
        Watch.get(this).settle();
    }

    @Override
    public void onNotificationPosted(StatusBarNotification n) {
        String pkg = n.getPackageName();
        if (!Voice.isAssistant(this, pkg)) {
            if (Voice.screen != null) stranger(pkg);
            return;
        }
        long age = System.currentTimeMillis() - n.getPostTime();
        if (Voice.screen == null && !Voice.byMic(this)) notice(n, age);
        else handler.postDelayed(() -> {
            // Đang trông vào micro thì đợi xem micro có cho biết trước không. Trong lúc đợi mà thông báo đã bị gỡ thì thôi.
            StatusBarNotification[] still = active(n.getKey());
            if (still != null && still.length > 0) notice(n, age);
        }, MicLesson.CALL);
    }

    private void notice(StatusBarNotification n, long age) {
        Watch.get(this).notice(Voice.named(this, n.getPackageName()) + " " + describe(n.getNotification()), n.getKey(), age);
    }

    @Override
    public void onNotificationRemoved(StatusBarNotification n) {
        Watch.get(this).noticeGone(n.getKey());
    }

    /**
     * App khác vừa treo thông báo trong lúc gọi thử: có thể là trợ lý dưới một tên gói chưa biết. Chỉ ghi tên các app có sẵn trong
     * máy, vì trợ lý chắc chắn nằm trong số đó; app người dùng tự cài thì không ghi.
     */
    private void stranger(String pkg) {
        try {
            if ((getPackageManager().getApplicationInfo(pkg, 0).flags & ApplicationInfo.FLAG_SYSTEM) == 0) return;
        } catch (PackageManager.NameNotFoundException e) {
            return;
        }
        Voice.log(this, "app khác: " + Voice.named(this, pkg) + " (" + pkg + ")");
    }

    private static String describe(Notification n) {
        return "(kênh " + n.getChannelId() + ((n.flags & Notification.FLAG_FOREGROUND_SERVICE) != 0 ? ", đang chạy" : "") + ")";
    }
}
