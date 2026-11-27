package com.example.lyfta;

import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends LyftaActivity {
    @Override
    protected void onDataReady(Bundle b) {
        if (!Store.onboarded(this)) {
            startActivity(new Intent(this, OnboardingActivity.class));
            finish();
            return;
        }
        setContentView(R.layout.activity_main);
        BottomNavigationView nav = findViewById(R.id.nav);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            Fragment f = id == R.id.nav_home ? new HomeFragment()
                    : id == R.id.nav_explore ? new ExploreFragment()
                    : id == R.id.nav_train ? new TrainFragment()
                    : id == R.id.nav_library ? new LibraryFragment() : new ProfileFragment();
            getSupportFragmentManager().beginTransaction().replace(R.id.container, f).commit();
            return true;
        });
        if (b == null) nav.setSelectedItemId(R.id.nav_home);
    }

    void select(int menuId) {
        ((BottomNavigationView) findViewById(R.id.nav)).setSelectedItemId(menuId);
    }
}
