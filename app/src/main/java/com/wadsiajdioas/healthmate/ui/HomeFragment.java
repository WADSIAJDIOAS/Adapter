package com.wadsiajdioas.healthmate.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.wadsiajdioas.healthmate.R;
import com.wadsiajdioas.healthmate.data.HealthDatabase;
import com.wadsiajdioas.healthmate.model.HealthRecord;
import com.wadsiajdioas.healthmate.util.HealthPrefs;
import com.wadsiajdioas.healthmate.util.HealthUtils;
import com.wadsiajdioas.healthmate.util.WeatherRepository;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/** 首页：今日健康概览 + 快速记录。 */
public class HomeFragment extends Fragment {

    private HealthDatabase db;
    private HealthPrefs prefs;

    private TextView tvGreeting, tvDate, tvSteps, tvStepsGoal, tvWater, tvWaterGoal;
    private TextView tvSleep, tvSleepGoal, tvBmi, tvBmiCategory, tvWeight, tvTip;
    private TextView tvWeather, tvWeatherAdvice, tvWeatherMeta;
    private ProgressBar pbSteps, pbWater, pbSleep;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_home, container, false);
        db = new HealthDatabase(requireContext());
        prefs = new HealthPrefs(requireContext());

        tvGreeting = v.findViewById(R.id.tvGreeting);
        tvDate = v.findViewById(R.id.tvDate);
        tvSteps = v.findViewById(R.id.tvSteps);
        tvStepsGoal = v.findViewById(R.id.tvStepsGoal);
        tvWater = v.findViewById(R.id.tvWater);
        tvWaterGoal = v.findViewById(R.id.tvWaterGoal);
        tvSleep = v.findViewById(R.id.tvSleep);
        tvSleepGoal = v.findViewById(R.id.tvSleepGoal);
        tvBmi = v.findViewById(R.id.tvBmi);
        tvBmiCategory = v.findViewById(R.id.tvBmiCategory);
        tvWeight = v.findViewById(R.id.tvWeight);
        tvTip = v.findViewById(R.id.tvTip);
        tvWeather = v.findViewById(R.id.tvWeather);
        tvWeatherAdvice = v.findViewById(R.id.tvWeatherAdvice);
        tvWeatherMeta = v.findViewById(R.id.tvWeatherMeta);
        pbSteps = v.findViewById(R.id.pbSteps);
        pbWater = v.findViewById(R.id.pbWater);
        pbSleep = v.findViewById(R.id.pbSleep);

        v.<Button>findViewById(R.id.btnChangeCity).setOnClickListener(x -> showCityPicker());
        v.<Button>findViewById(R.id.btnAddSteps).setOnClickListener(x -> quickAdd("steps"));
        v.<Button>findViewById(R.id.btnAddWater).setOnClickListener(x -> addValues("water", 200f, "一杯水"));
        v.<Button>findViewById(R.id.btnAddSleep).setOnClickListener(x -> quickAdd("sleep"));
        v.<Button>findViewById(R.id.btnAddWeight).setOnClickListener(x -> quickAdd("weight"));

        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        tvGreeting.setText(getString(R.string.hello_dashboard, prefs.getName()));
        tvDate.setText(getString(R.string.today_date, HealthUtils.todayText()));
        tvTip.setText(HealthUtils.dailyTip(requireContext()));

        Calendar cal = Calendar.getInstance();
        long[] bounds = HealthUtils.dayBounds(cal);

        float steps = db.sumByTypeAndDay(HealthRecord.TYPE_STEPS, bounds[0], bounds[1]);
        float water = db.sumByTypeAndDay(HealthRecord.TYPE_WATER, bounds[0], bounds[1]);
        float sleep = db.sumByTypeAndDay(HealthRecord.TYPE_SLEEP, bounds[0], bounds[1]);

        int goalSteps = prefs.getGoalSteps();
        int goalWater = prefs.getGoalWater();
        float goalSleep = prefs.getGoalSleep();

        tvSteps.setText(String.format(Locale.getDefault(), "%,d", (int) steps));
        tvStepsGoal.setText(getString(R.string.goal_steps) + " " + goalSteps);
        pbSteps.setProgress(percent(steps, goalSteps));

        tvWater.setText(String.format(Locale.getDefault(), "%,d ml", (int) water));
        tvWaterGoal.setText(getString(R.string.goal_water) + " " + goalWater + " ml");
        pbWater.setProgress(percent(water, goalWater));

        tvSleep.setText(String.format(Locale.getDefault(), "%.1f h", sleep));
        tvSleepGoal.setText(getString(R.string.goal_sleep) + " " + goalSleep + " h");
        pbSleep.setProgress(percent(sleep, goalSleep));

        float bmi = HealthUtils.calcBmi(prefs.getHeight(), prefs.getWeight());
        tvBmi.setText(bmi > 0 ? String.format(Locale.getDefault(), "%.1f", bmi) : "--");
        tvBmiCategory.setText(HealthUtils.bmiCategory(bmi));

        List<HealthRecord> all = db.getAll();
        float latestWeight = prefs.getWeight();
        for (HealthRecord r : all) {
            if (HealthRecord.TYPE_WEIGHT.equals(r.getType())) {
                latestWeight = r.getValue();
                break;
            }
        }
        tvWeight.setText(String.format(Locale.getDefault(), "最近体重 %.1f kg", latestWeight));
        loadWeather();
    }

    /** 弹出城市列表，选择后按所选地区重新获取天气（当天同城市不重复联网）。 */
    private void showCityPicker() {
        final String[] cities = WeatherRepository.getCities();
        String current = WeatherRepository.getCity(requireContext());
        int checked = 0;
        for (int i = 0; i < cities.length; i++) {
            if (cities[i].equals(current)) checked = i;
        }
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("选择天气城市")
                .setSingleChoiceItems(cities, checked, (dialog, which) -> {
                    WeatherRepository.setCity(requireContext(), cities[which]);
                    dialog.dismiss();
                    tvWeather.setText(R.string.weather_loading);
                    loadWeather();
                })
                .setNegativeButton(R.string.record_cancel, null)
                .show();
    }

    /** 每日仅联网更新一次天气，当天再次进入直接读缓存。 */
    private void loadWeather() {
        WeatherRepository.load(requireContext(), info -> {
            if (!isAdded() || getContext() == null) return;
            if (info == null) {
                tvWeather.setText(R.string.weather_empty);
                tvWeatherAdvice.setText("");
                tvWeatherMeta.setText("");
                return;
            }
            tvWeather.setText(String.format(Locale.getDefault(), "%s · %.1f℃ %s",
                    info.city, info.temp, WeatherRepository.weatherText(info.code)));
            tvWeatherAdvice.setText(WeatherRepository.healthAdvice(info.temp, info.code));
            boolean isToday = WeatherRepository.hasTodayData(requireContext());
            if (!isToday) {
                tvWeatherMeta.setText(getString(R.string.weather_offline)
                        + " · " + info.updateDate + " " + info.time);
            } else if (info.fromCache) {
                tvWeatherMeta.setText(getString(R.string.weather_cached)
                        + " · " + info.updateDate + " " + info.time);
            } else {
                tvWeatherMeta.setText(getString(R.string.weather_fetched)
                        + " · " + info.updateDate + " " + info.time);
            }
        });
    }

    private int percent(float value, float goal) {
        if (goal <= 0) return 0;
        return Math.min(100, Math.max(0, (int) (value / goal * 100)));
    }

    private void addValues(String type, float value, String note) {
        db.insert(new HealthRecord(type, value, note, System.currentTimeMillis()));
        Toast.makeText(requireContext(), R.string.record_saved, Toast.LENGTH_SHORT).show();
        refresh();
    }

    /** 弹出输入框填写数值后记录。 */
    private void quickAdd(String type) {
        final android.widget.EditText input = new android.widget.EditText(requireContext());
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER
                | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setHint(type.equals("steps") ? "例如 3000" :
                type.equals("sleep") ? "例如 7.5" : "例如 65.0");
        input.setPadding(48, 24, 48, 24);

        String title = type.equals("steps") ? "记录步数" :
                type.equals("sleep") ? "记录睡眠（小时）" : "记录体重（kg）";

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(title)
                .setView(input)
                .setNegativeButton(R.string.record_cancel, null)
                .setPositiveButton(R.string.record_save, (d, w) -> {
                    String s = input.getText().toString().trim();
                    if (s.isEmpty()) {
                        Toast.makeText(requireContext(), R.string.record_invalid, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    try {
                        float value = Float.parseFloat(s);
                        if (value <= 0) throw new NumberFormatException();
                        addValues(type, value, type.equals("steps") ? "手动记录" : "");
                    } catch (NumberFormatException e) {
                        Toast.makeText(requireContext(), R.string.record_invalid, Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }
}
