package com.example.mobileappproject_fitnesstracker;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.widget.ImageView;
import android.content.SharedPreferences;
import android.widget.RadioGroup;
import android.widget.TextView;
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
        RadioGroup waterUnitGroup = findViewById(R.id.waterUnitGroup);
        TextView savedWaterGoal = findViewById(R.id.savedWaterGoal);

        SharedPreferences preferences = getSharedPreferences("GoalSettings", MODE_PRIVATE);
        String savedUnit = preferences.getString("waterUnit", "ml");

        if (savedUnit.equals("L")) {
            waterUnitGroup.check(R.id.unitL);
        } else {
            waterUnitGroup.check(R.id.unitMl);
        }

        showSavedWaterGoal(savedWaterGoal, savedUnit);

        waterUnitGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                String unit = "ml";

                if (checkedId == R.id.unitL) {
                    unit = "L";
                }

                SharedPreferences.Editor editor = preferences.edit();
                editor.putString("waterUnit", unit);
                editor.apply();

                showSavedWaterGoal(savedWaterGoal, unit);
            }
        });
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
                    try {
                        db.saveGoals(Integer.parseInt(exercise),
                                Integer.parseInt(water),
                                Integer.parseInt(calories));

                        showSavedWaterGoal(savedWaterGoal,
                                preferences.getString("waterUnit", "ml"));

                        Toast.makeText(
                                GoalActivity.this,
                                "Goal information entered successfully",
                                Toast.LENGTH_SHORT
                        ).show();

                    } catch (NumberFormatException e) {
                        Toast.makeText(
                                GoalActivity.this,
                                "Please enter valid numbers",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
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

private void showSavedWaterGoal(TextView text, String unit) {
    int water = db.getWaterGoal();

    if (water <= 0) {
        text.setText("No water goal saved");
    } else if (unit.equals("L")) {
        text.setText("Saved water goal: " + (water / 1000.0) + " L");
    } else {
        text.setText("Saved water goal: " + water + " ml");
    }
}}