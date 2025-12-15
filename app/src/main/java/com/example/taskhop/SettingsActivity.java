package com.example.taskhop;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class SettingsActivity extends AppCompatActivity {

    private EditText edtUsername;
    private EditText edtPassword;
    private EditText edtConfirmPassword;
    private Button btnUpdateAccount;
    private Button btnDeleteAccount;

    private DatabaseHelper db;
    private int userId;
    private String currentUsername;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SharedPreferences prefs = getSharedPreferences("settings", MODE_PRIVATE);
        boolean dark = prefs.getBoolean("darkMode", false);
        if (dark) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        db = new DatabaseHelper(this);
        userId = getIntent().getIntExtra("userId", -1);

        edtUsername = findViewById(R.id.edtUsername);
        edtPassword = findViewById(R.id.edtPassword);
        edtConfirmPassword = findViewById(R.id.edtConfirmPassword);
        btnUpdateAccount = findViewById(R.id.btnUpdateAccount);
        btnDeleteAccount = findViewById(R.id.btnDeleteAccount);

        loadCurrentUserInfo();

        btnUpdateAccount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateAccount();
            }
        });

        btnDeleteAccount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDeleteAccountDialog();
            }
        });
    }

    private void loadCurrentUserInfo() {
        Cursor c = db.getUserById(userId);

        if (c != null && c.moveToFirst()) {
            currentUsername = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_USERNAME));
            edtUsername.setText(currentUsername);
            c.close();
        }
    }

    private void updateAccount() {
        String username = edtUsername.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();
        String confirmPassword = edtConfirmPassword.getText().toString().trim();

        if (username.isEmpty()) {
            Toast.makeText(this, "Username cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        if (username.length() < 3) {
            Toast.makeText(this, "Username must be at least 3 characters", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.isEmpty() || !confirmPassword.isEmpty()) {
            if (password.length() < 4) {
                Toast.makeText(this, "Password must be at least 4 characters", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!password.equals(confirmPassword)) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        if (!username.equals(currentUsername)) {
            if (db.usernameExists(username, userId)) {
                Toast.makeText(this, "Username already exists", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        if (password.isEmpty()) {
            Toast.makeText(this, "Please enter a new password", Toast.LENGTH_SHORT).show();
            return;
        }

        int rows = db.updateUser(userId, username, password);
        if (rows > 0) {
            Toast.makeText(this, "Account updated successfully", Toast.LENGTH_SHORT).show();
            currentUsername = username;
            edtPassword.setText("");
            edtConfirmPassword.setText("");
        } else {
            Toast.makeText(this, "Error updating account", Toast.LENGTH_SHORT).show();
        }
    }

    private void showDeleteAccountDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Delete Account");
        builder.setMessage("Are you sure you want to delete your account? This will permanently delete:\n\n" +
                "• Your account\n" +
                "• All your tasks\n" +
                "• All your categories\n\n" +
                "This action cannot be undone.");

        builder.setPositiveButton("Delete", (dialog, which) -> {
            deleteAccount();
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> {
            dialog.dismiss();
        });

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void deleteAccount() {
        int rows = db.deleteUser(userId);
        if (rows > 0) {
            Toast.makeText(this, "Account deleted", Toast.LENGTH_SHORT).show();
            Intent i = new Intent(SettingsActivity.this, MainActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            finish();
        } else {
            Toast.makeText(this, "Error deleting account", Toast.LENGTH_SHORT).show();
        }
    }
}

