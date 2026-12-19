package com.wadsiajdioas.healthmate.util;

import android.content.Context;
import android.content.SharedPreferences;

/** 用 SharedPreferences 保存个人资料和每日目标。 */
public class HealthPrefs {
    private static final String PREF = "healthmate_prefs";

    private static final String KEY_NAME = "name";
    private static final String KEY_HEIGHT = "height";
    private static final String KEY_WEIGHT = "weight";
    private static final String KEY_AGE = "age";
    private static final String KEY_GENDER = "gender";
    private static final String KEY_GOAL_STEPS = "goal_steps";
    private static final String KEY_GOAL_WATER = "goal_water";
    private static final String KEY_GOAL_SLEEP = "goal_sleep";
    private static final String KEY_REMINDER_ON = "reminder_on";
    private static final String KEY_REMINDER_MIN = "reminder_min";

    private final SharedPreferences prefs;

    public HealthPrefs(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    public String getName() { return prefs.getString(KEY_NAME, "朋友"); }
    public float getHeight() { return prefs.getFloat(KEY_HEIGHT, 170f); }
    public float getWeight() { return prefs.getFloat(KEY_WEIGHT, 65f); }
    public int getAge() { return prefs.getInt(KEY_AGE, 25); }
    public String getGender() { return prefs.getString(KEY_GENDER, "女"); }

    public int getGoalSteps() { return prefs.getInt(KEY_GOAL_STEPS, 8000); }
    public int getGoalWater() { return prefs.getInt(KEY_GOAL_WATER, 2000); }
    public float getGoalSleep() { return prefs.getFloat(KEY_GOAL_SLEEP, 8f); }

    public boolean isReminderOn() { return prefs.getBoolean(KEY_REMINDER_ON, false); }
    public int getReminderMinutes() { return prefs.getInt(KEY_REMINDER_MIN, 60); }

    public void saveProfile(String name, float height, float weight, int age, String gender) {
        prefs.edit()
                .putString(KEY_NAME, name)
                .putFloat(KEY_HEIGHT, height)
                .putFloat(KEY_WEIGHT, weight)
                .putInt(KEY_AGE, age)
                .putString(KEY_GENDER, gender)
                .apply();
    }

    public void saveGoals(int steps, int water, float sleep) {
        prefs.edit()
                .putInt(KEY_GOAL_STEPS, steps)
                .putInt(KEY_GOAL_WATER, water)
                .putFloat(KEY_GOAL_SLEEP, sleep)
                .apply();
    }

    public void saveReminder(boolean on, int minutes) {
        prefs.edit()
                .putBoolean(KEY_REMINDER_ON, on)
                .putInt(KEY_REMINDER_MIN, minutes)
                .apply();
    }
}
