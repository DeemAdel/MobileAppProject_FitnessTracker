package com.example.mobileappproject_fitnesstracker;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

public class GoalActivity extends AppCompatActivity {
    EditText exerciseGoal;
    EditText waterGoal;
    EditText calorieGoal;
    Button saveButton;
    ImageView backButton;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_goal);

        exerciseGoal = findViewById(R.id.etExerciseGoal);
        waterGoal = findViewById(R.id.etWaterGoal);
        calorieGoal = findViewById(R.id.etCalorieGoal);
        saveButton = findViewById(R.id.btnSaveGoal);
        backButton = findViewById(R.id.btnBack);
        db = new DatabaseHelper(this);

        if (db.getWorkoutGoal() > 0) {
            exerciseGoal.setText(String.valueOf(db.getWorkoutGoal()));
            waterGoal.setText(String.valueOf(db.getWaterGoal()));
            calorieGoal.setText(String.valueOf(db.getCalorieGoal()));
        }

        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                String exercise = exerciseGoal.getText().toString().trim();
                String water = waterGoal.getText().toString().trim();
                String calories = calorieGoal.getText().toString().trim();

                if (exercise.isEmpty() || water.isEmpty() || calories.isEmpty()) {
                    Toast.makeText(
                            GoalActivity.this,
                            "Please enter all goals",
                            Toast.LENGTH_SHORT
                    ).show();

                } else {
                    db.saveGoals(Integer.parseInt(exercise),
                            Integer.parseInt(water),
                            Integer.parseInt(calories));

                    Toast.makeText(
                            GoalActivity.this,
                            "Goal information entered successfully",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            }
        });
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
    }
}