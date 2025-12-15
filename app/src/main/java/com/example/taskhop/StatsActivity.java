package com.example.taskhop;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;

public class StatsActivity extends AppCompatActivity {

    private TextView txtCompletedToday;
    private TextView txtCompletedLifetime;
    private TextView txtEnergyLow;
    private TextView txtEnergyMedium;
    private TextView txtEnergyHigh;

    private DatabaseHelper db;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        // Load saved theme first
        SharedPreferences prefs = getSharedPreferences("settings", MODE_PRIVATE);
        boolean dark = prefs.getBoolean("darkMode", false);
        if (dark) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);

        db = new DatabaseHelper(this);

        txtCompletedToday = findViewById(R.id.txtCompletedToday);
        txtCompletedLifetime = findViewById(R.id.txtCompletedLifetime);
        txtEnergyLow = findViewById(R.id.txtEnergyLow);
        txtEnergyMedium = findViewById(R.id.txtEnergyMedium);
        txtEnergyHigh = findViewById(R.id.txtEnergyHigh);

        userId = getIntent().getIntExtra("userId", -1);

        loadStats();
    }

    private void loadStats() {

        // Completed today (for this project: total completed)
        Cursor c1 = db.getCompletedTodayCount(userId);
        if (c1 != null && c1.moveToFirst()) {
            int count = c1.getInt(0);
            txtCompletedToday.setText("Completed Today: " + count);
        }
        if (c1 != null) {
            c1.close();
        }

        // Completed lifetime
        Cursor cLife = db.getCompletedLifetime(userId);
        if (cLife != null && cLife.moveToFirst()) {
            int lifetime = cLife.getInt(0);
            txtCompletedLifetime.setText("Completed Lifetime: " + lifetime);
        }
        if (cLife != null) {
            cLife.close();
        }

        // Energy breakdown
        Cursor c2 = db.getEnergyBreakdown(userId);

        int low = 0;
        int med = 0;
        int high = 0;

        if (c2 != null) {
            while (c2.moveToNext()) {
                String energy = c2.getString(0);
                int count = c2.getInt(1);

                if ("Low".equals(energy)) {
                    low = count;
                } else if ("Medium".equals(energy)) {
                    med = count;
                } else if ("High".equals(energy)) {
                    high = count;
                }
            }
            c2.close();
        }

        txtEnergyLow.setText("🐢  Low Energy Tasks: " + low);
        txtEnergyLow.setTextColor(Color.parseColor("#2E7D32")); // green

        txtEnergyMedium.setText("💪  Medium Energy Tasks: " + med);
        txtEnergyMedium.setTextColor(Color.parseColor("#EF6C00")); // orange

        txtEnergyHigh.setText("🔥  High Energy Tasks: " + high);
        txtEnergyHigh.setTextColor(Color.parseColor("#C62828")); // red);
    }
}
