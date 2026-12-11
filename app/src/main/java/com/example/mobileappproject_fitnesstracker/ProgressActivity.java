package com.example.mobileappproject_fitnesstracker;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

public class ProgressActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_progress);

        ImageView backArrow = findViewById(R.id.backArrow);
        backArrow.setOnClickListener(v -> finish());

        Button todayButton = findViewById(R.id.todayButton);
        Button weekButton = findViewById(R.id.weekButton);

        todayButton.setOnClickListener(v -> showFragment(new DailyProgressFragment()));
        weekButton.setOnClickListener(v -> showFragment(new WeeklyProgressFragment()));

        showFragment(new DailyProgressFragment());
    }

    private void showFragment(Fragment fragment) {
        FragmentManager manager = getSupportFragmentManager();
        FragmentTransaction transaction = manager.beginTransaction();
        transaction.replace(R.id.fragment_container, fragment);
        transaction.commit();
    }
}
