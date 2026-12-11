package com.example.mobileappproject_fitnesstracker;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class WeeklyProgressFragment extends Fragment {

    ProgressBar workoutBar, waterBar, caloriesBar;
    TextView workoutText, waterText, caloriesText;
    TextView workoutPercent, waterPercent, caloriesPercent;
    TextView messageTitle, messageText;
    Button shareButton;
    String shareMessage = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_weekly_progress, container, false);

        workoutBar = view.findViewById(R.id.workoutBar);
        waterBar = view.findViewById(R.id.waterBar);
        caloriesBar = view.findViewById(R.id.caloriesBar);

        workoutText = view.findViewById(R.id.workoutText);
        waterText = view.findViewById(R.id.waterText);
        caloriesText = view.findViewById(R.id.caloriesText);

        workoutPercent = view.findViewById(R.id.workoutPercent);
        waterPercent = view.findViewById(R.id.waterPercent);
        caloriesPercent = view.findViewById(R.id.caloriesPercent);

        messageTitle = view.findViewById(R.id.messageTitle);
        messageText = view.findViewById(R.id.messageText);

        shareButton = view.findViewById(R.id.shareButton);
        shareButton.setOnClickListener(v -> shareProgress());

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadProgress();
    }

    private void loadProgress() {
        DatabaseHelper db = new DatabaseHelper(requireContext());

        new Thread(() -> {
            int workoutDone = db.getWeekWorkoutMinutes();
            int waterDone = db.getWeekWater();
            int caloriesDone = db.getWeekCalories();

            int workoutGoal = db.getWorkoutGoal() * 7;
            int waterGoal = db.getWaterGoal() * 7;
            int caloriesGoal = db.getCalorieGoal() * 7;

            db.close();

            if (getActivity() != null) {
                getActivity().runOnUiThread(() ->
                        showResults(workoutDone, workoutGoal, waterDone, waterGoal,
                                caloriesDone, caloriesGoal));
            }
        }).start();
    }

    private void showResults(int workoutDone, int workoutGoal, int waterDone, int waterGoal,
                             int caloriesDone, int caloriesGoal) {
        int goalsReached = 0;
        if (showRow(workoutBar, workoutText, workoutPercent,
                workoutDone, workoutGoal, "min") >= 100) goalsReached++;
        if (showRow(waterBar, waterText, waterPercent,
                waterDone, waterGoal, "ml") >= 100) goalsReached++;
        if (showRow(caloriesBar, caloriesText, caloriesPercent,
                caloriesDone, caloriesGoal, "kcal") >= 100) goalsReached++;

        if (goalsReached == 3) {
            messageTitle.setText("Great Job!");
            messageText.setText("You reached all your weekly goals.");
        } else {
            messageTitle.setText("Keep Going!");
            messageText.setText(goalsReached + " of 3 goals reached this week.");
        }

        shareMessage = "My fitness progress this week 💪\n"
                + "Workout: " + workoutDone + " / " + workoutGoal + " min\n"
                + "Water: " + waterDone + " / " + waterGoal + " ml\n"
                + "Calories: " + caloriesDone + " / " + caloriesGoal + " kcal";
    }

    private int showRow(ProgressBar bar, TextView text, TextView percentText,
                        int done, int goal, String unit) {
        int percent = (goal > 0) ? Math.min(100, done * 100 / goal) : 0;
        bar.setProgress(percent);
        text.setText(done + " / " + goal + " " + unit);
        percentText.setText(percent + "%");
        return percent;
    }

    private void shareProgress() {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, shareMessage);
        startActivity(Intent.createChooser(intent, "Share your progress"));
    }
}
