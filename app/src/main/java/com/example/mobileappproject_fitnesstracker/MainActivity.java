package com.example.mobileappproject_fitnesstracker;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import android.widget.LinearLayout;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    Button btnWorkout, btnIntake, btnGoal, btnProgress;

    // Broadcast Receiver for date changes
    private final BroadcastReceiver dateChangeReceiver =
            new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    if (Intent.ACTION_DATE_CHANGED.equals(intent.getAction())) {
                        Toast.makeText(
                                context,
                                "New day! Remember to track your fitness progress.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
            };

    LinearLayout btnMap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                });

        btnWorkout = findViewById(R.id.btnWorkout);
        btnIntake = findViewById(R.id.btnIntake);
        btnGoal = findViewById(R.id.btnGoal);
        btnProgress = findViewById(R.id.btnProgress);

        // Map button
        btnMap = findViewById(R.id.btnMap);

        btnWorkout.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this, WorkoutActivity.class);
            startActivity(intent);
        });

        btnIntake.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this, IntakeActivity.class);
            startActivity(intent);
        });

        btnGoal.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this, GoalActivity.class);
            startActivity(intent);
        });

        btnProgress.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this, ProgressActivity.class);
            startActivity(intent);
        });

        // Open Map Activity
        btnMap.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this, MapActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onStart() {
        super.onStart();

        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_DATE_CHANGED);

        ContextCompat.registerReceiver(
                this,
                dateChangeReceiver,
                filter,
                ContextCompat.RECEIVER_EXPORTED
        );
    }

    @Override
    protected void onStop() {
        super.onStop();

        unregisterReceiver(dateChangeReceiver);
    }
}
