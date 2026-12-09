package com.example.mobileappproject_fitnesstracker;

import android.app.DatePickerDialog;
import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;
import java.util.Locale;

public class WorkoutActivity extends AppCompatActivity {

    private Spinner spinnerType;
    private EditText etDuration, etDate;
    private Button btnSave;
    private ImageView btnBack;

    // NEW: timer views
    private TextView tvTimer;
    private Button btnStart, btnStop;

    // NEW: timer state (the timer runs inside an AsyncTask)
    private TimerTask timerTask;
    private int seconds = 0;

    private DatabaseHelper db;

    private final String[] months = {
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_workout);

        // Connect to SQLite database
        db = new DatabaseHelper(this);

        // Connect XML elements
        spinnerType = findViewById(R.id.spinnerType);
        etDuration = findViewById(R.id.etDuration);
        etDate = findViewById(R.id.etDate);
        btnSave = findViewById(R.id.btnSave);
        btnBack = findViewById(R.id.btnBack);

        // timer elements
        tvTimer = findViewById(R.id.tvTimer);
        btnStart = findViewById(R.id.btnStart);
        btnStop = findViewById(R.id.btnStop);

        // Workout types
        String[] types = {
                "Running", "Walking", "Cycling",
                "Swimming", "Gym", "Yoga"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                types
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerType.setAdapter(adapter);

        // Set today's date
        Calendar today = Calendar.getInstance();

        etDate.setText(
                months[today.get(Calendar.MONTH)] + " "
                        + today.get(Calendar.DAY_OF_MONTH) + ", "
                        + today.get(Calendar.YEAR)
        );

        // Back button
        btnBack.setOnClickListener(v -> finish());

        // Date picker
        etDate.setOnClickListener(v -> {

            Calendar c = Calendar.getInstance();

            DatePickerDialog dialog = new DatePickerDialog(
                    WorkoutActivity.this,

                    new DatePickerDialog.OnDateSetListener() {
                        @Override
                        public void onDateSet(
                                DatePicker view,
                                int year,
                                int month,
                                int day
                        ) {
                            etDate.setText(
                                    months[month] + " " + day + ", " + year
                            );
                        }
                    },

                    c.get(Calendar.YEAR),
                    c.get(Calendar.MONTH),
                    c.get(Calendar.DAY_OF_MONTH)
            );

            dialog.show();
        });

        //Start / Stop buttons
        btnStart.setOnClickListener(v -> startTimer());
        btnStop.setOnClickListener(v -> stopTimer());
        btnStop.setEnabled(false);
        updateTimerText();

        // Save workout
        btnSave.setOnClickListener(v -> saveWorkout());
    }

    //start the timer (runs in the background with AsyncTask)
    private void startTimer() {
        seconds = 0;
        updateTimerText();
        timerTask = new TimerTask();
        timerTask.execute();
        btnStart.setEnabled(false);
        btnStop.setEnabled(true);
    }

    //stop the timer and put the duration (in minutes) in the field
    private void stopTimer() {
        if (timerTask != null) {
            timerTask.cancel(true);
            timerTask = null;
        }
        btnStart.setEnabled(true);
        btnStop.setEnabled(false);

        // round to the nearest minute, minimum 1
        int minutes = Math.max(1, Math.round(seconds / 60f));
        etDuration.setText(String.valueOf(minutes));
        // the timer keeps showing the exact time (e.g. 01:05)
    }

    //show the timer as MM:SS
    private void updateTimerText() {
        int m = seconds / 60;
        int s = seconds % 60;
        tvTimer.setText(String.format(Locale.US, "%02d:%02d", m, s));
    }

    private void saveWorkout() {

        String type = spinnerType.getSelectedItem().toString();

        String durationStr = etDuration.getText().toString().trim();

        String date = etDate.getText().toString().trim();

        if (durationStr.isEmpty() || date.isEmpty()) {

            Toast.makeText(this,
                    "Please fill all fields",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        try {

            int duration = Integer.parseInt(durationStr);

            if (duration <= 0) {

                Toast.makeText(this,
                        "Please enter a valid duration",
                        Toast.LENGTH_SHORT).show();

                return;
            }

            //save workout to SQLite in the background using AsyncTask
            new SaveWorkoutTask(type, duration, date).execute();

        } catch (NumberFormatException e) {

            Toast.makeText(this,
                    "Please enter a valid number",
                    Toast.LENGTH_SHORT).show();
        }
    }

    //AsyncTask #1 - counts seconds in the background
    private class TimerTask extends AsyncTask<Void, Integer, Void> {

        @Override
        protected Void doInBackground(Void... params) {
            int count = 0;
            while (!isCancelled()) {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    break;
                }
                count++;
                publishProgress(count); // sends the new value to the UI thread
            }
            return null;
        }

        @Override
        protected void onProgressUpdate(Integer... values) {
            if (!isCancelled()) {
                seconds = values[0];
                updateTimerText();
            }
        }
    }

    // AsyncTask #2 - saves the workout to SQLite in the background
    private class SaveWorkoutTask extends AsyncTask<Void, Void, Boolean> {

        private final String type;
        private final int duration;
        private final String date;

        SaveWorkoutTask(String type, int duration, String date) {
            this.type = type;
            this.duration = duration;
            this.date = date;
        }

        @Override
        protected void onPreExecute() {
            btnSave.setEnabled(false); // prevent double taps
        }

        @Override
        protected Boolean doInBackground(Void... params) {
            try {
                db.addWorkout(type, duration, date);
                return true;
            } catch (Exception e) {
                return false;
            }
        }

        @Override
        protected void onPostExecute(Boolean success) {
            if (success) {
                Toast.makeText(WorkoutActivity.this,
                        "Workout saved successfully!",
                        Toast.LENGTH_SHORT).show();
                etDuration.setText("");
                finish();
            } else {
                btnSave.setEnabled(true);
                Toast.makeText(WorkoutActivity.this,
                        "Failed to save workout",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }

    // stop the timer if the activity is closed
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timerTask != null) {
            timerTask.cancel(true);
        }
    }
}