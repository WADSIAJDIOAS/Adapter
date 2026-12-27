package com.wadsiajdioas.healthmate.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 天气与健康建议数据仓库：使用原生 HttpURLConnection + org.json 访问公开天气接口。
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
    private static final String KEY_CODE = "code";
    private static final String DEFAULT_CITY = "上海";

    /** 可选城市及经纬度，覆盖常见地区。 */
    private static final String[] CITIES = {
            "北京", "上海", "广州", "深圳", "杭州", "成都", "武汉", "西安", "南京", "重庆"
    };
    private static final double[][] COORDS = {
            {39.90, 116.41}, {31.23, 121.47}, {23.13, 113.26}, {22.54, 114.06}, {30.27, 120.15},
            {30.57, 104.07}, {30.59, 114.31}, {34.34, 108.94}, {32.06, 118.80}, {29.56, 106.55}
    };

    private static final ExecutorService EXEC = Executors.newSingleThreadExecutor();
    private static final android.os.Handler MAIN = new android.os.Handler(android.os.Looper.getMainLooper());

    public static final class WeatherInfo {
        public final float temp;
        public final int code;
        public final String time;
        public final String updateDate;
        public final String city;
        public final boolean fromCache;

        WeatherInfo(float temp, int code, String time, String updateDate, String city, boolean fromCache) {
            this.temp = temp;
            this.code = code;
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
        return new WeatherInfo(
                p.getFloat(KEY_TEMP, 0f), p.getInt(KEY_CODE, 0),
                p.getString(KEY_TIME, ""), date, city, date.equals(todayKey()));
    }

    /**
     * 加载当前城市天气：当天已更新则直接回调缓存（不联网）；否则在子线程请求网络并刷新缓存。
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
        final String api = apiFor(city);
        EXEC.execute(() -> {
            Log.d("HealthMateWeather", "fetch from network: " + city);
            WeatherInfo fresh = fetchFromNetwork(api, city);
            WeatherInfo result = fresh != null ? fresh : cached;
            if (fresh != null) saveCache(app, fresh);
            MAIN.post(() -> callback.onResult(result));
        });
    }

    private static SharedPreferences p(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    private static String apiFor(String city) {
        double lat = 31.23, lon = 121.47;
        for (int i = 0; i < CITIES.length; i++) {
            if (CITIES[i].equals(city)) {
                lat = COORDS[i][0];
                lon = COORDS[i][1];
                break;
            }
        }
        return "https://api.open-meteo.com/v1/forecast?latitude=" + lat + "&longitude=" + lon
                + "&current=temperature_2m,weather_code&timezone=Asia%2FShanghai";
    }

    private static WeatherInfo fetchFromNetwork(String api, String city) {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(api).openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(6000);
            conn.setReadTimeout(6000);
            conn.setDoInput(true);
            if (conn.getResponseCode() != HttpURLConnection.HTTP_OK) return null;
            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
            }
            JSONObject current = new JSONObject(sb.toString()).getJSONObject("current");
            float temp = (float) current.getDouble("temperature_2m");
            int code = current.getInt("weather_code");
            String time = current.optString("time", "");
            if (time.length() >= 16) time = time.substring(11, 16);
            return new WeatherInfo(temp, code, time, todayKey(), city, false);
        } catch (Exception e) {
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static void saveCache(Context app, WeatherInfo info) {
        p(app).edit()
                .putString(KEY_DATE, info.updateDate)
                .putString(KEY_CACHE_CITY, info.city)
                .putString(KEY_TIME, info.time)
                .putFloat(KEY_TEMP, info.temp)
                .putInt(KEY_CODE, info.code)
                .apply();
    }

    private static String todayKey() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(System.currentTimeMillis());
    }

    /** WMO 天气代码转中文描述。 */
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

    /** 根据气温和天气状况生成健康建议。 */
    public static String healthAdvice(float temp, int code) {
        StringBuilder sb = new StringBuilder();
        if (temp >= 30) sb.append("气温较高，建议增加饮水并避开正午户外运动");
        else if (temp >= 22) sb.append("天气温暖，适合快走、慢跑等户外锻炼");
        else if (temp >= 12) sb.append("气温舒适，户外运动前记得做好热身");
        else if (temp >= 0) sb.append("天气偏凉，注意保暖并适量补充温水");
        else sb.append("气温较低，建议室内运动，外出注意防寒");
        if (code >= 51) sb.append("；有降水，出门请带伞并注意防滑");
        return sb.append("。").toString();
    }
}
