package com.example.taskhop;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import java.util.ArrayList;

public class CategoriesActivity extends AppCompatActivity {

    private ListView lstCategories;
    private Button btnAddCategory;

    private DatabaseHelper db;
    private int userId;

    private ArrayList<String> categoryNames;
    private ArrayList<Integer> categoryIds;
    private ArrayAdapter<String> adapter;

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
        setContentView(R.layout.activity_categories);

        db = new DatabaseHelper(this);

        userId = getIntent().getIntExtra("userId", -1);

        lstCategories = findViewById(R.id.lstCategories);
        btnAddCategory = findViewById(R.id.btnAddCategory);

        categoryNames = new ArrayList<>();
        categoryIds = new ArrayList<>();

        adapter = new ArrayAdapter<>(this, R.layout.row_category, R.id.txtCategoryRow, categoryNames);
        lstCategories.setAdapter(adapter);

        loadCategories();

        btnAddCategory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddDialog();
            }
        });

        // tap = edit
        lstCategories.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                int categoryId = categoryIds.get(position);
                String oldName = categoryNames.get(position);
                showEditDialog(categoryId, oldName);
            }
        });

        // long press = delete
        lstCategories.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                int categoryId = categoryIds.get(position);
                String name = categoryNames.get(position);
                showDeleteDialog(categoryId, name);
                return true;
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCategories();
    }

    private void loadCategories() {
        categoryNames.clear();
        categoryIds.clear();

        Cursor c = db.getCategoriesForUser(userId);
        if (c != null) {
            while (c.moveToNext()) {
                int idIndex = c.getColumnIndexOrThrow(DatabaseHelper.COL_CATEGORY_ID);
                int nameIndex = c.getColumnIndexOrThrow(DatabaseHelper.COL_CATEGORY_NAME);

                int categoryId = c.getInt(idIndex);
                String categoryName = c.getString(nameIndex);

                categoryIds.add(categoryId);
                categoryNames.add(categoryName);
            }
            c.close();
        }

        adapter.notifyDataSetChanged();
    }

    private void showAddDialog() {
        EditText input = new EditText(this);
        input.setHint("Category name");

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add Category");
        builder.setView(input);

        builder.setPositiveButton("Add", (dialog, which) -> {
            String name = input.getText().toString().trim();

            if (name.length() == 0) {
                Toast.makeText(this, "Enter a category name", Toast.LENGTH_SHORT).show();
                return;
            }

            db.insertCategory(userId, name);
            loadCategories();
            Toast.makeText(this, "Category added", Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void showEditDialog(int categoryId, String oldName) {
        EditText input = new EditText(this);
        input.setText(oldName);

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Edit Category");
        builder.setView(input);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String newName = input.getText().toString().trim();

            if (newName.length() == 0) {
                Toast.makeText(this, "Enter a category name", Toast.LENGTH_SHORT).show();
                return;
            }

            db.updateCategory(categoryId, newName);
            loadCategories();
            Toast.makeText(this, "Category updated", Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void showDeleteDialog(int categoryId, String name) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Delete Category");
        builder.setMessage("Delete \"" + name + "\"?");

        builder.setPositiveButton("Delete", (dialog, which) -> {
            db.deleteCategory(categoryId);
            loadCategories();
            Toast.makeText(this, "Category deleted", Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
}
