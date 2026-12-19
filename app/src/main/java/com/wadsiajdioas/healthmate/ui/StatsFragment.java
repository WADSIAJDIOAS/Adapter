package com.wadsiajdioas.healthmate.ui;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.tabs.TabLayout;
import com.wadsiajdioas.healthmate.R;
import com.wadsiajdioas.healthmate.data.HealthDatabase;
import com.wadsiajdioas.healthmate.model.HealthRecord;
import com.wadsiajdioas.healthmate.util.HealthUtils;

import java.util.Calendar;
import java.util.Locale;

/** 统计页：近 7 天柱状图 + 汇总数据。 */
public class StatsFragment extends Fragment {

    private static final String[] TABS = {"步数", "饮水", "睡眠", "体重"};
    private static final int[] COLORS = {
            Color.parseColor("#2E9E8F"), Color.parseColor("#4A90E2"),
            Color.parseColor("#E8708B"), Color.parseColor("#F4A544")
    };

    private HealthDatabase db;
    private BarChartView chart;
    private TextView tvTotal, tvAvg, tvDays, tvRecords;
    private int currentType = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_stats, container, false);
        db = new HealthDatabase(requireContext());
        chart = v.findViewById(R.id.barChart);
        tvTotal = v.findViewById(R.id.tvTotal);
        tvAvg = v.findViewById(R.id.tvAvg);
        tvDays = v.findViewById(R.id.tvDays);
        tvRecords = v.findViewById(R.id.tvRecords);

        TabLayout tabs = v.findViewById(R.id.tabLayout);
        for (String t : TABS) tabs.addTab(tabs.newTab().setText(t));
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) { currentType = tab.getPosition(); refresh(); }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });
        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        refresh();
    }

    private String typeKey() {
        switch (currentType) {
            case 1: return HealthRecord.TYPE_WATER;
            case 2: return HealthRecord.TYPE_SLEEP;
            case 3: return HealthRecord.TYPE_WEIGHT;
            default: return HealthRecord.TYPE_STEPS;
        }
    }

    private void refresh() {
        String type = typeKey();
        float[] values = new float[7];
        String[] labels = new String[7];
        Calendar cal = Calendar.getInstance();

        int activeDays = 0;
        float total = 0f;
        for (int i = 6; i >= 0; i--) {
            Calendar day = (Calendar) cal.clone();
            day.add(Calendar.DAY_OF_YEAR, -i);
            long[] bounds = HealthUtils.dayBounds(day);
            float sum = db.sumByTypeAndDay(type, bounds[0], bounds[1]);
            int index = 6 - i;
            values[index] = sum;
            labels[index] = new java.text.SimpleDateFormat("E", Locale.CHINA).format(day.getTime());
            if (sum > 0) activeDays++;
            total += sum;
        }
        chart.setData(values, labels, COLORS[currentType]);

        tvTotal.setText(format(total));
        tvAvg.setText(format(total / 7f));
        tvDays.setText(activeDays + " 天");
        tvRecords.setText(String.valueOf(db.getAll().size()));
    }

    private String format(float v) {
        if (currentType == 2) return String.format(Locale.getDefault(), "%.1f h", v);
        if (currentType == 3) return String.format(Locale.getDefault(), "%.1f kg", v);
        return String.format(Locale.getDefault(), "%,d", (int) v);
    }
}
