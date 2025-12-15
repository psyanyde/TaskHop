package com.example.taskhop;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import java.util.ArrayList;

public class AddEditTaskActivity extends AppCompatActivity {

    private EditText edtTaskName;
    private EditText edtNotes;
    private Spinner spnEnergy;
    private Spinner spnCategory;
    private CheckBox chkComplete;
    private Button btnSave;
    private Button btnDelete;

    private DatabaseHelper db;
    private int userId;
    private int taskId = -1;  // -1 means new task
    
    private ArrayList<Integer> categoryIds;
    private int selectedCategoryId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_task);

        db = new DatabaseHelper(this);

        edtTaskName = findViewById(R.id.edtTaskName);
        edtNotes = findViewById(R.id.edtNotes);
        spnEnergy = findViewById(R.id.spnEnergy);
        spnCategory = findViewById(R.id.spnCategory);
        chkComplete = findViewById(R.id.chkComplete);
        btnSave = findViewById(R.id.btnSave);
        btnDelete = findViewById(R.id.btnDelete);

        userId = getIntent().getIntExtra("userId", -1);
        taskId = getIntent().getIntExtra("taskId", -1);

        String[] energies = {"Low", "Medium", "High"};
        ArrayAdapter<String> energyAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, energies);
        energyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnEnergy.setAdapter(energyAdapter);
        
        loadCategories();

        if (taskId != -1) {
            loadTask();
        } else {
            btnDelete.setVisibility(View.GONE);
        }

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveTask();
            }
        });

        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDeleteConfirmDialog();
            }
        });
    }

    private void loadCategories() {
        db.getOrCreateDefaultCategory(userId);
        
        Cursor c = db.getCategoriesForUser(userId);
        ArrayList<String> categoryNames = new ArrayList<>();
        categoryIds = new ArrayList<>();
        
        if (c != null) {
            while (c.moveToNext()) {
                int idIndex = c.getColumnIndexOrThrow(DatabaseHelper.COL_CATEGORY_ID);
                int nameIndex = c.getColumnIndexOrThrow(DatabaseHelper.COL_CATEGORY_NAME);
                
                categoryIds.add(c.getInt(idIndex));
                categoryNames.add(c.getString(nameIndex));
            }
            c.close();
        }
        
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, categoryNames);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnCategory.setAdapter(categoryAdapter);
        
        spnCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < categoryIds.size()) {
                    selectedCategoryId = categoryIds.get(position);
                }
            }
            
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedCategoryId = -1;
            }
        });
        
        if (categoryIds.size() > 0) {
            selectedCategoryId = categoryIds.get(0);
        }
    }
    
    private void loadTask() {
        Cursor c = db.getTaskById(taskId);
        if (c != null && c.moveToFirst()) {
            String name = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_NAME));
            String notes = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_NOTES));
            String energy = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_ENERGY));
            int categoryId = c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_CATEGORY_ID));
            int complete = c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_IS_COMPLETE));

            edtTaskName.setText(name);
            edtNotes.setText(notes);

            int position = 0;
            if ("Medium".equals(energy)) position = 1;
            if ("High".equals(energy)) position = 2;
            spnEnergy.setSelection(position);
            
            int categoryPosition = categoryIds.indexOf(categoryId);
            if (categoryPosition >= 0) {
                spnCategory.setSelection(categoryPosition);
                selectedCategoryId = categoryId;
            }

            chkComplete.setChecked(complete == 1);
        }
        if (c != null) {
            c.close();
        }
    }

    private void saveTask() {
        String name = edtTaskName.getText().toString().trim();
        String notes = edtNotes.getText().toString().trim();
        String energy = spnEnergy.getSelectedItem().toString();
        int complete = chkComplete.isChecked() ? 1 : 0;
        
        int categoryId = selectedCategoryId;
        if (categoryId == -1 && categoryIds.size() > 0) {
            categoryId = categoryIds.get(0);
        }

        if (name.isEmpty()) {
            Toast.makeText(this, "Enter a task name", Toast.LENGTH_SHORT).show();
            return;
        }
        
        if (categoryId == -1) {
            categoryId = db.getOrCreateDefaultCategory(userId);
        }

        if (taskId == -1) {
            long id = db.insertTask(userId, name, notes, energy, categoryId);
            if (id != -1) {
                Toast.makeText(this, "Task added", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Error adding task", Toast.LENGTH_SHORT).show();
            }
        } else {
            int rows = db.updateTask(taskId, name, notes, energy, categoryId, complete);
            if (rows > 0) {
                Toast.makeText(this, "Task updated", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Error updating task", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void showDeleteConfirmDialog() {
        if (taskId == -1) {
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Delete Task");
        builder.setMessage("Are you sure you want to delete this task?");

        builder.setPositiveButton("Yes", (dialog, which) -> {
            deleteTask();
        });

        builder.setNegativeButton("No", (dialog, which) -> {
            dialog.dismiss();
        });

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void deleteTask() {
        int rows = db.deleteTask(taskId);
        if (rows > 0) {
            Toast.makeText(this, "Task deleted", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Error deleting task", Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}
