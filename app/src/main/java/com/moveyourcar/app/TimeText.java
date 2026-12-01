package com.moveyourcar.app;

import java.util.Calendar;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// 저장 형식("11월 30일", "18시 30분")을 화면용 글자로 바꿔주는 도우미
public final class TimeText {
    private TimeText() {}

    private static final Pattern TIME = Pattern.compile("(\\d{1,2})시\\s*(\\d{1,2})분");
    private static final Pattern DATE = Pattern.compile("(\\d{1,2})월\\s*(\\d{1,2})일");

    // "18시 30분" → "오후 6:30"
    public static String time(String raw) {
        if (raw == null) return "";
        Matcher m = TIME.matcher(raw);
        if (!m.find()) return raw;
        int h = Integer.parseInt(m.group(1));
        int min = Integer.parseInt(m.group(2));
        return (h < 12 ? "오전 " : "오후 ") + (h % 12 == 0 ? 12 : h % 12) + String.format(Locale.KOREA, ":%02d", min);
    }

    // "11월 30일" → "오늘 · 11월 30일" / "내일 · 12월 1일" / "11월 28일"
    public static String date(String raw) {
        if (raw == null) return "";
        Calendar c = Calendar.getInstance();
        if (raw.equals(fmt(c))) return "오늘 · " + raw;
        c.add(Calendar.DAY_OF_MONTH, 1);
        if (raw.equals(fmt(c))) return "내일 · " + raw;
        return raw;
    }

    // "오늘" / "내일" / "11월 30일" (앞에 붙는 짧은 날짜)
    public static String day(String raw) {
        if (raw == null) return "";
        Calendar c = Calendar.getInstance();
        if (raw.equals(fmt(c))) return "오늘";
        c.add(Calendar.DAY_OF_MONTH, 1);
        if (raw.equals(fmt(c))) return "내일";
        return raw;
    }

    // "2시간 10분 남았어요" / "출차 예정시간이 지났어요" / 알 수 없으면 ""
    public static String remaining(String rawDate, String rawTime) {
        if (rawDate == null || rawTime == null) return "";
        Matcher d = DATE.matcher(rawDate);
        Matcher t = TIME.matcher(rawTime);
        if (!d.find() || !t.find()) return "";
        Calendar now = Calendar.getInstance();
        Calendar at = Calendar.getInstance();
        at.set(Calendar.MONTH, Integer.parseInt(d.group(1)) - 1);
        at.set(Calendar.DAY_OF_MONTH, Integer.parseInt(d.group(2)));
        at.set(Calendar.HOUR_OF_DAY, Integer.parseInt(t.group(1)));
        at.set(Calendar.MINUTE, Integer.parseInt(t.group(2)));
        at.set(Calendar.SECOND, 0);
        // 12월에 1월 날짜를 고른 경우: 내년으로
        if (now.getTimeInMillis() - at.getTimeInMillis() > 180L * 24 * 60 * 60 * 1000) at.add(Calendar.YEAR, 1);
        long mins = (at.getTimeInMillis() - now.getTimeInMillis()) / 60000;
        if (mins < 0) return "출차 예정시간이 지났어요";
        if (mins < 1) return "곧 출차해요";
        long h = mins / 60, m = mins % 60;
        if (h >= 24) return (h / 24) + "일 " + (h % 24) + "시간 남았어요";
        if (h == 0) return m + "분 남았어요";
        return m == 0 ? h + "시간 남았어요" : h + "시간 " + m + "분 남았어요";
    }

    private static String fmt(Calendar c) {
        return (c.get(Calendar.MONTH) + 1) + "월 " + c.get(Calendar.DAY_OF_MONTH) + "일";
    }
}
