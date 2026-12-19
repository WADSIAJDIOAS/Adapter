package com.wadsiajdioas.healthmate.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Switch;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.Fragment;

import com.wadsiajdioas.healthmate.QuizActivity;
import com.wadsiajdioas.healthmate.R;
import com.wadsiajdioas.healthmate.util.HealthPrefs;
import com.wadsiajdioas.healthmate.util.ReminderScheduler;

/** 我的：个人资料、每日目标、喝水提醒开关。 */
public class ProfileFragment extends Fragment {

    private HealthPrefs prefs;
    private EditText etName, etHeight, etWeight, etAge;
    private EditText etGoalSteps, etGoalWater, etGoalSleep, etReminderMin;
    private RadioGroup rgGender;
    private SwitchCompat switchReminder;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_profile, container, false);
        prefs = new HealthPrefs(requireContext());

        etName = v.findViewById(R.id.etName);
        etHeight = v.findViewById(R.id.etHeight);
        etWeight = v.findViewById(R.id.etWeight);
        etAge = v.findViewById(R.id.etAge);
        rgGender = v.findViewById(R.id.rgGender);
        etGoalSteps = v.findViewById(R.id.etGoalSteps);
        etGoalWater = v.findViewById(R.id.etGoalWater);
        etGoalSleep = v.findViewById(R.id.etGoalSleep);
        etReminderMin = v.findViewById(R.id.etReminderMin);
        switchReminder = v.findViewById(R.id.switchReminder);

        v.findViewById(R.id.btnSaveProfile).setOnClickListener(x -> saveProfile());
        v.findViewById(R.id.btnSaveGoals).setOnClickListener(x -> saveGoals());
        v.findViewById(R.id.btnQuiz).setOnClickListener(x ->
                startActivity(new Intent(requireContext(), QuizActivity.class)));
        switchReminder.setOnCheckedChangeListener((button, checked) -> saveReminder(checked));

        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        etName.setText(prefs.getName());
        etHeight.setText(String.valueOf(prefs.getHeight()));
        etWeight.setText(String.valueOf(prefs.getWeight()));
        etAge.setText(String.valueOf(prefs.getAge()));
        rgGender.check("男".equals(prefs.getGender()) ? R.id.rbMale : R.id.rbFemale);

        etGoalSteps.setText(String.valueOf(prefs.getGoalSteps()));
        etGoalWater.setText(String.valueOf(prefs.getGoalWater()));
        etGoalSleep.setText(String.valueOf(prefs.getGoalSleep()));
        etReminderMin.setText(String.valueOf(prefs.getReminderMinutes()));
        switchReminder.setChecked(prefs.isReminderOn());
    }

    private void saveProfile() {
        try {
            String name = etName.getText().toString().trim();
            if (name.isEmpty()) name = "朋友";
            float height = Float.parseFloat(etHeight.getText().toString());
            float weight = Float.parseFloat(etWeight.getText().toString());
            int age = Integer.parseInt(etAge.getText().toString());
            String gender = rgGender.getCheckedRadioButtonId() == R.id.rbMale ? "男" : "女";
            if (height <= 0 || weight <= 0 || age <= 0) throw new NumberFormatException();
            prefs.saveProfile(name, height, weight, age, gender);
            Toast.makeText(requireContext(), R.string.profile_saved, Toast.LENGTH_SHORT).show();
        } catch (NumberFormatException e) {
            Toast.makeText(requireContext(), R.string.record_invalid, Toast.LENGTH_SHORT).show();
        }
    }

    private void saveGoals() {
        try {
            int steps = Integer.parseInt(etGoalSteps.getText().toString());
            int water = Integer.parseInt(etGoalWater.getText().toString());
            float sleep = Float.parseFloat(etGoalSleep.getText().toString());
            if (steps <= 0 || water <= 0 || sleep <= 0) throw new NumberFormatException();
            prefs.saveGoals(steps, water, sleep);
            Toast.makeText(requireContext(), R.string.profile_goal_saved, Toast.LENGTH_SHORT).show();
        } catch (NumberFormatException e) {
            Toast.makeText(requireContext(), R.string.record_invalid, Toast.LENGTH_SHORT).show();
        }
    }

    private void saveReminder(boolean on) {
        int minutes;
        try {
            minutes = Integer.parseInt(etReminderMin.getText().toString());
        } catch (NumberFormatException e) {
            minutes = 60;
        }
        if (minutes < 15) minutes = 15;
        prefs.saveReminder(on, minutes);
        if (on) ReminderScheduler.schedule(requireContext(), minutes);
        else ReminderScheduler.cancel(requireContext());
        Toast.makeText(requireContext(), on ? "喝水提醒已开启" : "喝水提醒已关闭", Toast.LENGTH_SHORT).show();
    }
}
