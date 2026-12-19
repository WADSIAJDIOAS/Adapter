package com.wadsiajdioas.healthmate;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.wadsiajdioas.healthmate.ui.HomeFragment;
import com.wadsiajdioas.healthmate.ui.ProfileFragment;
import com.wadsiajdioas.healthmate.ui.RecordFragment;
import com.wadsiajdioas.healthmate.ui.StatsFragment;

/** 主容器：底部导航切换四个 Fragment。 */
public class MainActivity extends AppCompatActivity {

    private static final int REQ_NOTIFICATION = 3001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        BottomNavigationView nav = findViewById(R.id.bottom_nav);
        nav.setOnItemSelectedListener(item -> {
            Fragment fragment;
            int id = item.getItemId();
            if (id == R.id.nav_record) fragment = new RecordFragment();
            else if (id == R.id.nav_stats) fragment = new StatsFragment();
            else if (id == R.id.nav_profile) fragment = new ProfileFragment();
            else fragment = new HomeFragment();
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .commit();
            return true;
        });
        nav.setSelectedItemId(R.id.nav_home);

        requestNotificationPermissionIfNeeded();
    }

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQ_NOTIFICATION);
            }
        }
    }
}
