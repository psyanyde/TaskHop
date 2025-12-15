package com.example.taskhop;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashMap;

public class TaskListActivity extends AppCompatActivity {

    private ListView listView;
    private Button btnAdd;
    private CheckBox chkLow;
    private CheckBox chkMedium;
    private CheckBox chkHigh;
    private Spinner spnCategoryFilter;

    private DatabaseHelper db;
    private int userId;
    private ArrayList<Integer> categoryIds;
    private int selectedCategoryFilterId = -1; // -1 means "All Categories"

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_list);

        listView = findViewById(R.id.lstTasks);
        btnAdd = findViewById(R.id.btnAdd);
        chkLow = findViewById(R.id.chkLow);
        chkMedium = findViewById(R.id.chkMedium);
        chkHigh = findViewById(R.id.chkHigh);
        spnCategoryFilter = findViewById(R.id.spnCategoryFilter);

        db = new DatabaseHelper(this);
        userId = getIntent().getIntExtra("userId", -1);

        loadCategoryFilter();
        loadTasks();

        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(TaskListActivity.this, AddEditTaskActivity.class);
                i.putExtra("userId", userId);
                startActivity(i);
            }
        });

        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                @SuppressWarnings("unchecked")
                HashMap<String, String> map = (HashMap<String, String>) parent.getItemAtPosition(position);

                int taskId = Integer.parseInt(map.get("taskId"));

                Intent i = new Intent(TaskListActivity.this, AddEditTaskActivity.class);
                i.putExtra("taskId", taskId);
                i.putExtra("userId", userId);
                startActivity(i);
            }
        });

        // Only allow one filter at a time
        chkLow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (chkLow.isChecked()) {
                    chkMedium.setChecked(false);
                    chkHigh.setChecked(false);
                }
                loadTasks();
            }
        });

        chkMedium.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (chkMedium.isChecked()) {
                    chkLow.setChecked(false);
                    chkHigh.setChecked(false);
                }
                loadTasks();
            }
        });

        chkHigh.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (chkHigh.isChecked()) {
                    chkLow.setChecked(false);
                    chkMedium.setChecked(false);
                }
                loadTasks();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCategoryFilter();
        loadTasks();
    }
    
    private void loadCategoryFilter() {
        // Ensure default category exists
        db.getOrCreateDefaultCategory(userId);
        
        Cursor c = db.getCategoriesForUser(userId);
        ArrayList<String> categoryNames = new ArrayList<>();
        categoryIds = new ArrayList<>();
        
        // Add "All Categories" option
        categoryNames.add("All Categories");
        categoryIds.add(-1);
        
        if (c != null) {
            while (c.moveToNext()) {
                int idIndex = c.getColumnIndexOrThrow(DatabaseHelper.COL_CATEGORY_ID);
                int nameIndex = c.getColumnIndexOrThrow(DatabaseHelper.COL_CATEGORY_NAME);
                
                categoryIds.add(c.getInt(idIndex));
                categoryNames.add(c.getString(nameIndex));
            }
            c.close();
        }
        
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, categoryNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnCategoryFilter.setAdapter(adapter);
        
        spnCategoryFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < categoryIds.size()) {
                    selectedCategoryFilterId = categoryIds.get(position);
                }
                loadTasks();
            }
            
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedCategoryFilterId = -1;
            }
        });
    }

    private void loadTasks() {
        Cursor c = db.getTasksForUser(userId);

        ArrayList<HashMap<String, String>> list = new ArrayList<>();

        String filterEnergy = null;
        if (chkLow.isChecked()) {
            filterEnergy = "Low";
        } else if (chkMedium.isChecked()) {
            filterEnergy = "Medium";
        } else if (chkHigh.isChecked()) {
            filterEnergy = "High";
        }

        if (c != null) {
            while (c.moveToNext()) {
                String energy = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_ENERGY));
                int taskCategoryId = c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_CATEGORY_ID));

                // Apply energy filter if one is selected
                if (filterEnergy != null && !filterEnergy.equals(energy)) {
                    continue;
                }
                
                // Apply category filter if one is selected (not "All Categories")
                if (selectedCategoryFilterId != -1 && taskCategoryId != selectedCategoryFilterId) {
                    continue;
                }

                HashMap<String, String> map = new HashMap<>();

                int id = c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_ID));
                String name = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_NAME));
                int complete = c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_IS_COMPLETE));

                map.put("taskId", String.valueOf(id));
                map.put("name", name);
                map.put("energy", "Energy: " + energy);
                map.put("complete", complete == 1 ? "✓ Completed" : "");

                list.add(map);
            }
            c.close();
        }

        String[] from = {"name", "energy", "complete"};
        int[] to = {R.id.txtRowTaskName, R.id.txtRowEnergy, R.id.txtRowCompleted};

        SimpleAdapter adapter = new SimpleAdapter(
                this,
                list,
                R.layout.row_task,
                from,
                to
        );

        // Color logic + icons for energy + completed label
        adapter.setViewBinder(new SimpleAdapter.ViewBinder() {
            @Override
            public boolean setViewValue(View view, Object data, String textRepresentation) {

                if (view.getId() == R.id.txtRowEnergy) {
                    TextView tv = (TextView) view;

                    String energyText = textRepresentation; // "Energy: Low" etc.
                    String icon = "";

                    if (energyText.contains("Low")) {
                        icon = "🐢";
                        tv.setTextColor(Color.parseColor("#2E7D32")); // green
                    } else if (energyText.contains("Medium")) {
                        icon = "💪";
                        tv.setTextColor(Color.parseColor("#EF6C00")); // orange
                    } else if (energyText.contains("High")) {
                        icon = "🔥";
                        tv.setTextColor(Color.parseColor("#C62828")); // red
                    } else {
                        tv.setTextColor(Color.BLACK);
                    }

                    if (!icon.isEmpty()) {
                        tv.setText(icon + "  " + energyText);
                    } else {
                        tv.setText(energyText);
                    }

                    return true;
                }

                if (view.getId() == R.id.txtRowCompleted) {
                    TextView tv = (TextView) view;
                    String text = textRepresentation;

                    if (text == null || text.isEmpty()) {
                        tv.setVisibility(View.GONE);
                    } else {
                        tv.setVisibility(View.VISIBLE);
                        tv.setText(text);
                        tv.setTextColor(Color.parseColor("#2E7D32")); // green for completed
                    }
                    return true;
                }

                return false;
            }
        });

        listView.setAdapter(adapter);
    }
}
