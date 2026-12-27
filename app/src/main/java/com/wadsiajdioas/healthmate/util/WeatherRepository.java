package com.wadsiajdioas.healthmate.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;
import android.util.Log;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 天气与健康建议数据仓库：从 MSN 中国天气网页读取内嵌的当前天气 JSON。
 * 缓存策略：每个自然日、每个城市只联网更新一次；当天再次打开应用（或切回同一城市）直接读缓存，
 * 不重复请求网络；用户主动切换城市时才重新获取该城市的天气。
 */
public final class WeatherRepository {
    private static final String PREF = "healthmate_weather";
    private static final String KEY_DATE = "date";
    private static final String KEY_SELECTED_CITY = "selected_city";
    private static final String KEY_CACHE_CITY = "cache_city";
    private static final String KEY_TIME = "time";
    private static final String KEY_TEMP = "temp";
    private static final String KEY_CONDITION = "condition";
    private static final String KEY_CODE = "code"; // 兼容旧版缓存

    private static final String DEFAULT_CITY = "上海";

    /** 可选城市（显示名）、MSN 地区全名及经纬度。 */
    private static final String[] CITIES = {
            "北京", "上海", "广州", "深圳", "杭州", "成都", "武汉", "西安", "南京", "重庆"
    };
    private static final String[] FULL_CITIES = {
            "北京市", "上海市", "广州市", "深圳市", "杭州市", "成都市", "武汉市", "西安市", "南京市", "重庆市"
    };
    private static final double[][] COORDS = {
            {39.904172, 116.407417}, {31.230416, 121.473701}, {23.129110, 113.264385},
            {22.543099, 114.057868}, {30.274085, 120.155070}, {30.572815, 104.066801},
            {30.592849, 114.305539}, {34.341568, 108.940174}, {32.060255, 118.796877},
            {29.563761, 106.550464}
    };

    private static final String CONDITION_MARKER = "\"currentCondition\":{";
    private static final String USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) "
            + "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Safari/537.36";

    private static final ExecutorService EXEC = Executors.newSingleThreadExecutor();
    private static final android.os.Handler MAIN = new android.os.Handler(android.os.Looper.getMainLooper());

    public static final class WeatherInfo {
        public final float temp;
        public final String condition;
        public final String time;
        public final String updateDate;
        public final String city;
        public final boolean fromCache;

        WeatherInfo(float temp, String condition, String time, String updateDate, String city, boolean fromCache) {
            this.temp = temp;
            this.condition = condition;
            this.time = time;
            this.updateDate = updateDate;
            this.city = city;
            this.fromCache = fromCache;
        }
    }

    public interface Callback {
        void onResult(WeatherInfo info);
    }

    private WeatherRepository() {}

    public static String[] getCities() {
        return CITIES;
    }

    /** 当前选择的城市，默认上海。 */
    public static String getCity(Context context) {
        return p(context).getString(KEY_SELECTED_CITY, DEFAULT_CITY);
    }

    /** 切换城市并持久化选择（缓存按城市区分，不会串数据）。 */
    public static void setCity(Context context, String city) {
        p(context).edit().putString(KEY_SELECTED_CITY, city).apply();
    }

    /** 当前城市今天是否已成功更新过天气数据。 */
    public static boolean hasTodayData(Context context) {
        SharedPreferences p = p(context);
        return todayKey().equals(p.getString(KEY_DATE, ""))
                && getCity(context).equals(p.getString(KEY_CACHE_CITY, ""));
    }

    /** 读取当前城市缓存；当天已更新则 fromCache=true，否则返回上次缓存（如有）。 */
    public static WeatherInfo getCached(Context context) {
        SharedPreferences p = p(context);
        String date = p.getString(KEY_DATE, "");
        String city = p.getString(KEY_CACHE_CITY, "");
        if (date.isEmpty() || !getCity(context).equals(city)) return null;
        String condition = p.getString(KEY_CONDITION, "");
        if (condition.isEmpty()) condition = weatherText(p.getInt(KEY_CODE, 0));
        return new WeatherInfo(
                p.getFloat(KEY_TEMP, 0f), condition,
                p.getString(KEY_TIME, ""), date, city, date.equals(todayKey()));
    }

    /**
     * 加载当前城市天气：当天已更新则直接回调缓存（不联网）；否则在子线程请求 MSN 天气网页并刷新缓存。
     * 请求失败时回调上一次缓存（如有），保证离线可用。
     */
    public static void load(final Context context, final Callback callback) {
        final Context app = context.getApplicationContext();
        final WeatherInfo cached = getCached(app);
        if (cached != null && cached.fromCache) {
            Log.d("HealthMateWeather", "hit today cache, skip network: " + cached.city + " " + cached.updateDate);
            callback.onResult(cached);
            return;
        }
        final String city = getCity(app);
        final String url = urlFor(city);
        EXEC.execute(() -> {
            Log.d("HealthMateWeather", "fetch from msn: " + city);
            WeatherInfo fresh = fetchFromNetwork(url, city);
            WeatherInfo result = fresh != null ? fresh : cached;
            if (fresh != null) saveCache(app, fresh);
            MAIN.post(() -> callback.onResult(result));
        });
    }

    private static SharedPreferences p(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    /** 构造带 loc 经纬度参数的 MSN 天气页面地址。 */
    private static String urlFor(String city) {
        double lat = 31.230416, lon = 121.473701;
        String full = "上海市";
        for (int i = 0; i < CITIES.length; i++) {
            if (CITIES[i].equals(city)) {
                full = FULL_CITIES[i];
                lat = COORDS[i][0];
                lon = COORDS[i][1];
                break;
            }
        }
        String loc;
        try {
            JSONObject location = new JSONObject()
                    .put("l", full).put("c", "中华人民共和国").put("i", "cn")
                    .put("t", 102).put("g", "zh-cn")
                    .put("x", String.format(Locale.US, "%.6f", lon))
                    .put("y", String.format(Locale.US, "%.6f", lat));
            loc = URLEncoder.encode(
                    Base64.encodeToString(location.toString().getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP),
                    "UTF-8");
        } catch (Exception e) {
            loc = "";
        }
        try {
            return "https://www.msn.cn/zh-cn/weather/forecast/in-"
                    + URLEncoder.encode(full, "UTF-8") + "?loc=" + loc + "&weadegreetype=C";
        } catch (Exception e) {
            return "https://www.msn.cn/zh-cn/weather/forecast/?weadegreetype=C";
        }
    }

    /** 请求 MSN 天气网页，提取内嵌 currentCondition JSON 并转换为 WeatherInfo。 */
    private static WeatherInfo fetchFromNetwork(String url, String city) {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(6000);
            conn.setReadTimeout(6000);
            conn.setDoInput(true);
            conn.setRequestProperty("User-Agent", USER_AGENT);
            conn.setRequestProperty("Accept-Language", "zh-CN,zh;q=0.9");
            if (conn.getResponseCode() != HttpURLConnection.HTTP_OK) return null;
            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                char[] buf = new char[4096];
                int n;
                while ((n = br.read(buf)) != -1 && sb.length() < 800000) sb.append(buf, 0, n);
            }
            JSONObject cond = parseCondition(sb.toString());
            if (cond == null) return null;
            String tempText = cond.optString("currentTemperature", "");
            float temp;
            try {
                temp = Float.parseFloat(tempText.trim());
            } catch (NumberFormatException e) {
                return null;
            }
            String condition = cond.optString("shortCap", "");
            if (condition.isEmpty() && cond.optJSONObject("skycode") != null) {
                condition = cond.optJSONObject("skycode").optString("children", "");
            }
            if (condition.isEmpty()) condition = "多云";
            String time = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(System.currentTimeMillis());
            return new WeatherInfo(temp, condition, time, todayKey(), city, false);
        } catch (Exception e) {
            Log.w("HealthMateWeather", "fetch failed: " + e.getMessage());
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    /** 按大括号配对从网页源码中截取 "currentCondition":{...} 对象。 */
    private static JSONObject parseCondition(String html) {
        int idx = html.indexOf(CONDITION_MARKER);
        if (idx < 0) return null;
        int start = idx + CONDITION_MARKER.length() - 1;
        int depth = 0;
        boolean inString = false, escaped = false;
        for (int i = start; i < html.length(); i++) {
            char c = html.charAt(i);
            if (inString) {
                if (escaped) escaped = false;
                else if (c == '\\') escaped = true;
                else if (c == '"') inString = false;
            } else {
                if (c == '"') inString = true;
                else if (c == '{') depth++;
                else if (c == '}') {
                    depth--;
                    if (depth == 0) {
                        try {
                            return new JSONObject(html.substring(start, i + 1));
                        } catch (Exception e) {
                            return null;
                        }
                    }
                }
            }
        }
        return null;
    }

    private static void saveCache(Context app, WeatherInfo info) {
        p(app).edit()
                .putString(KEY_DATE, info.updateDate)
                .putString(KEY_CACHE_CITY, info.city)
                .putString(KEY_TIME, info.time)
                .putFloat(KEY_TEMP, info.temp)
                .putString(KEY_CONDITION, info.condition)
                .remove(KEY_CODE)
                .apply();
    }

    private static String todayKey() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(System.currentTimeMillis());
    }

    /** 兼容旧版缓存中的 WMO 天气代码。 */
    public static String weatherText(int code) {
        if (code == 0) return "晴";
        if (code == 1 || code == 2) return "多云";
        if (code == 3) return "阴";
        if (code == 45 || code == 48) return "雾";
        if (code >= 51 && code <= 57) return "毛毛雨";
        if (code >= 61 && code <= 67) return "降雨";
        if (code >= 71 && code <= 77) return "降雪";
        if (code >= 80 && code <= 82) return "阵雨";
        if (code >= 85 && code <= 86) return "阵雪";
        if (code >= 95) return "雷阵雨";
        return "多云";
    }

    /** 根据气温和天气描述生成健康建议。 */
    public static String healthAdvice(float temp, String condition) {
        StringBuilder sb = new StringBuilder();
        if (temp >= 30) sb.append("气温较高，建议增加饮水并避开正午户外运动");
        else if (temp >= 22) sb.append("天气温暖，适合快走、慢跑等户外锻炼");
        else if (temp >= 12) sb.append("气温舒适，户外运动前记得做好热身");
        else if (temp >= 0) sb.append("天气偏凉，注意保暖并适量补充温水");
        else sb.append("气温较低，建议室内运动，外出注意防寒");
        String c = condition == null ? "" : condition;
        if (c.contains("雨") || c.contains("雪") || c.contains("雷")) {
            sb.append("；有降水，出门请带伞并注意防滑");
        } else if (c.contains("雾")) {
            sb.append("；有雾，出行注意能见度与交通安全");
        } else if (c.contains("霾") || c.contains("沙尘")) {
            sb.append("；空气质量不佳，建议减少户外活动并佩戴口罩");
        }
        return sb.append("。").toString();
    }
}
