package com.example.taskhop;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public class HomeActivity extends AppCompatActivity {

    private TextView txtCurrentTask;
    private TextView txtCurrentEnergy;
    private Button btnComplete;
    private Button btnHop;
    private Button btnTaskList;
    private Button btnCategories;
    private Button btnSettings;
    private Button btnStats;
    private Button btnLogout;
    private Switch switchTheme;
    private LinearLayout layoutCenterTask;

    private DatabaseHelper db;
    private int userId;

    private int currentTaskId = -1;
    private String currentEnergy = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        SharedPreferences prefs = getSharedPreferences("settings", MODE_PRIVATE);
        boolean darkModeOn = prefs.getBoolean("darkMode", false);
        if (darkModeOn) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        db = new DatabaseHelper(this);

        txtCurrentTask = findViewById(R.id.txtCurrentTask);
        txtCurrentEnergy = findViewById(R.id.txtCurrentEnergy);
        btnComplete = findViewById(R.id.btnComplete);
        btnHop = findViewById(R.id.btnHop);
        btnTaskList = findViewById(R.id.btnTaskList);
        btnCategories = findViewById(R.id.btnCategories);
        btnSettings = findViewById(R.id.btnSettings);
        btnStats = findViewById(R.id.btnStats);
        btnLogout = findViewById(R.id.btnLogout);
        switchTheme = findViewById(R.id.switchTheme);
        layoutCenterTask = findViewById(R.id.layoutCenterTask);

        userId = getIntent().getIntExtra("userId", -1);

        // Restore current task after recreate (theme toggle)
        if (savedInstanceState != null) {
            currentTaskId = savedInstanceState.getInt("currentTaskId", -1);
            String savedName = savedInstanceState.getString("currentTaskName", "");
            currentEnergy = savedInstanceState.getString("currentTaskEnergy", "");

            if (currentTaskId != -1 && savedName.length() > 0 && currentEnergy.length() > 0) {
                txtCurrentTask.setText(savedName);
                txtCurrentTask.setTextColor(Color.BLACK);
                setEnergyDisplay(currentEnergy);
            } else {
                loadRandomTask();
            }
        } else {
            loadRandomTask();
        }

        // Set switch state to match saved preference
        switchTheme.setChecked(darkModeOn);

        // Theme toggle
        switchTheme.setOnCheckedChangeListener((buttonView, isChecked) -> {
            SharedPreferences.Editor editor = prefs.edit();
            editor.putBoolean("darkMode", isChecked);
            editor.apply();

            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }

            recreate();
        });

        btnHop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadRandomTask();
            }
        });

        btnComplete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                completeCurrentTask();
            }
        });

        btnTaskList.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(HomeActivity.this, TaskListActivity.class);
                i.putExtra("userId", userId);
                startActivity(i);
            }
        });

        btnCategories.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(HomeActivity.this, CategoriesActivity.class);
                i.putExtra("userId", userId);
                startActivity(i);
            }
        });

        btnSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(HomeActivity.this, SettingsActivity.class);
                i.putExtra("userId", userId);
                startActivity(i);
            }
        });

        btnStats.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(HomeActivity.this, StatsActivity.class);
                i.putExtra("userId", userId);
                startActivity(i);
            }
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleLogout();
            }
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);

        outState.putInt("currentTaskId", currentTaskId);
        outState.putString("currentTaskName", txtCurrentTask.getText().toString());
        outState.putString("currentTaskEnergy", currentEnergy);
    }

    private void loadRandomTask() {
        Cursor c = db.getRandomIncompleteTask(userId);

        if (c != null && c.moveToFirst()) {
            int idIndex = c.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_ID);
            int nameIndex = c.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_NAME);
            int energyIndex = c.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_ENERGY);

            currentTaskId = c.getInt(idIndex);
            String name = c.getString(nameIndex);
            String energy = c.getString(energyIndex);

            txtCurrentTask.setText(name);
            txtCurrentTask.setTextColor(Color.BLACK);
            setEnergyDisplay(energy);
        } else {
            currentTaskId = -1;
            currentEnergy = "";

            txtCurrentTask.setText("No incomplete tasks. Add some in the Task List.");
            txtCurrentTask.setTextColor(Color.BLACK);
            txtCurrentEnergy.setText("");

            if (layoutCenterTask != null) {
                layoutCenterTask.setBackgroundColor(Color.parseColor("#EEEEEE"));
            }
        }

        if (c != null) {
            c.close();
        }
    }

    private void setEnergyDisplay(String energy) {
        currentEnergy = energy;

        String icon = "";
        int energyTextColor = Color.BLACK;
        int bgColor = Color.LTGRAY;

        if ("Low".equals(energy)) {
            icon = "🐢";
            energyTextColor = Color.parseColor("#1B5E20");
            bgColor = Color.parseColor("#C8E6C9");
        } else if ("Medium".equals(energy)) {
            icon = "💪";
            energyTextColor = Color.parseColor("#E65100");
            bgColor = Color.parseColor("#FFE0B2");
        } else if ("High".equals(energy)) {
            icon = "🔥";
            energyTextColor = Color.parseColor("#B71C1C");
            bgColor = Color.parseColor("#FFCDD2");
        }

        txtCurrentTask.setTextColor(Color.BLACK);
        txtCurrentEnergy.setText(icon + "  Energy: " + energy);
        txtCurrentEnergy.setTextColor(energyTextColor);

        if (layoutCenterTask != null) {
            layoutCenterTask.setBackgroundColor(bgColor);
        }
    }

    private void completeCurrentTask() {
        if (currentTaskId == -1) {
            Toast.makeText(this, "No task to complete", Toast.LENGTH_SHORT).show();
            return;
        }

        Cursor c = db.getTaskById(currentTaskId);
        if (c != null && c.moveToFirst()) {
            int nameIndex = c.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_NAME);
            int notesIndex = c.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_NOTES);
            int energyIndex = c.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_ENERGY);
            int categoryIdIndex = c.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_CATEGORY_ID);

            String name = c.getString(nameIndex);
            String notes = c.getString(notesIndex);
            String energy = c.getString(energyIndex);
            int categoryId = c.getInt(categoryIdIndex);

            db.updateTask(currentTaskId, name, notes, energy, categoryId, 1);
        }
        if (c != null) {
            c.close();
        }

        Toast.makeText(this, "Task completed", Toast.LENGTH_SHORT).show();
        loadRandomTask();
    }

    private void handleLogout() {
        Intent i = new Intent(HomeActivity.this, MainActivity.class);
        startActivity(i);
        finish();
    }
}
