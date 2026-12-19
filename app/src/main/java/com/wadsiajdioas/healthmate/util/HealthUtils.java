package com.wadsiajdioas.healthmate.util;

import android.content.Context;

import com.wadsiajdioas.healthmate.R;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/** 通用计算工具：BMI、日期边界、小贴士。 */
public final class HealthUtils {
    private HealthUtils() {}

    /** 一天的开始时间戳（本地时区 00:00:00.000）。 */
    public static long startOfDay(Calendar cal) {
        Calendar c = (Calendar) cal.clone();
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    public static long[] dayBounds(Calendar cal) {
        long start = startOfDay(cal);
        Calendar endCal = (Calendar) cal.clone();
        endCal.add(Calendar.DAY_OF_YEAR, 1);
        return new long[]{start, endCal.getTimeInMillis()};
    }

    public static String formatDate(long millis) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(millis);
    }

    public static String formatDateTime(long millis) {
        return new SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(millis);
    }

    public static String todayText() {
        return new SimpleDateFormat("yyyy年M月d日 EEEE", Locale.CHINA).format(System.currentTimeMillis());
    }

    /** 根据身高(cm)、体重(kg) 返回 BMI 数值。 */
    public static float calcBmi(float heightCm, float weightKg) {
        if (heightCm <= 0 || weightKg <= 0) return 0f;
        float m = heightCm / 100f;
        return weightKg / (m * m);
    }

    public static String bmiCategory(float bmi) {
        if (bmi <= 0) return "";
        if (bmi < 18.5f) return "偏瘦";
        if (bmi < 24f) return "正常";
        if (bmi < 28f) return "超重";
        return "肥胖";
    }

    /** 根据当天序号返回一条健康小贴士，保证每天固定、每天不同。 */
    public static String dailyTip(Context context) {
        String[] tips = context.getResources().getStringArray(R.array.health_tips);
        int day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR);
        return tips[day % tips.length];
    }
}
