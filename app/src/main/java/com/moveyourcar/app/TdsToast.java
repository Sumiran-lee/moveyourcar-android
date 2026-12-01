package com.moveyourcar.app;

import android.content.Context;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

/**
 * A안 다크 플로팅 토스트. 하단 탭바 위에 떠서 상태색 아이콘 + 흰 글자로 보여준다.
 * 시스템 Toast 창을 쓰기 때문에 바로 finish()하는 팝업 액티비티에서 띄워도 사라지지 않는다.
 */
public final class TdsToast {

    private static final int BOTTOM_OFFSET_DP = 96; // 하단 탭바(72dp) 위로 띄움

    private static Toast current;

    private TdsToast() {}

    public static void success(Context c, CharSequence msg) { show(c, msg, R.drawable.ic_toast_success, Toast.LENGTH_SHORT); }
    public static void success(Context c, CharSequence msg, int duration) { show(c, msg, R.drawable.ic_toast_success, duration); }

    public static void error(Context c, CharSequence msg) { show(c, msg, R.drawable.ic_toast_error, Toast.LENGTH_SHORT); }
    public static void error(Context c, CharSequence msg, int duration) { show(c, msg, R.drawable.ic_toast_error, duration); }

    public static void info(Context c, CharSequence msg) { show(c, msg, R.drawable.ic_toast_info, Toast.LENGTH_SHORT); }
    public static void info(Context c, CharSequence msg, int duration) { show(c, msg, R.drawable.ic_toast_info, duration); }

    @SuppressWarnings("deprecation") // 커스텀 뷰 토스트: 앱이 화면에 떠 있을 때는 정상 동작
    private static void show(Context context, CharSequence msg, int iconRes, int duration) {
        Context app = context.getApplicationContext();
        View v = LayoutInflater.from(app).inflate(R.layout.tds_toast, null);
        ((ImageView) v.findViewById(R.id.tds_toast_icon)).setImageResource(iconRes);
        ((TextView) v.findViewById(R.id.tds_toast_text)).setText(msg);

        if (current != null) current.cancel(); // 연달아 뜰 때 쌓이지 않게
        Toast t = new Toast(app);
        t.setView(v);
        t.setDuration(duration);
        int y = Math.round(BOTTOM_OFFSET_DP * app.getResources().getDisplayMetrics().density);
        t.setGravity(Gravity.BOTTOM | Gravity.FILL_HORIZONTAL, 0, y);
        current = t;
        t.show();
    }
}
