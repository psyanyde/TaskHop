package com.example.taskhop;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "taskhop.db";
    public static final int DATABASE_VERSION = 3;

    // Users table
    public static final String TABLE_USERS = "Users";
    public static final String COL_USER_ID = "userId";
    public static final String COL_USERNAME = "username";
    public static final String COL_PASSWORD = "password";

    // Tasks table
    public static final String TABLE_TASKS = "Tasks";
    public static final String COL_TASK_ID = "taskId";
    public static final String COL_TASK_USER_ID = "userId";
    public static final String COL_TASK_NAME = "name";
    public static final String COL_TASK_NOTES = "notes";
    public static final String COL_TASK_ENERGY = "energy";          // "Low", "Medium", "High"
    public static final String COL_TASK_CATEGORY_ID = "categoryId"; // FK to Categories
    public static final String COL_TASK_IS_COMPLETE = "isComplete"; // 0 or 1
    public static final String COL_TASK_CREATED = "createdDate";
    public static final String COL_TASK_COMPLETED = "completionDate";

    // Categories table (3rd table)
    public static final String TABLE_CATEGORIES = "Categories";
    public static final String COL_CATEGORY_ID = "categoryId";
    public static final String COL_CATEGORY_USER_ID = "userId";
    public static final String COL_CATEGORY_NAME = "categoryName";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String sqlUsers = "CREATE TABLE " + TABLE_USERS + " (" +
                COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USERNAME + " TEXT UNIQUE, " +
                COL_PASSWORD + " TEXT)";

        String sqlCategories = "CREATE TABLE " + TABLE_CATEGORIES + " (" +
                COL_CATEGORY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_CATEGORY_USER_ID + " INTEGER, " +
                COL_CATEGORY_NAME + " TEXT, " +
                "FOREIGN KEY(" + COL_CATEGORY_USER_ID + ") REFERENCES " +
                TABLE_USERS + "(" + COL_USER_ID + "))";

        String sqlTasks = "CREATE TABLE " + TABLE_TASKS + " (" +
                COL_TASK_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TASK_USER_ID + " INTEGER, " +
                COL_TASK_NAME + " TEXT, " +
                COL_TASK_NOTES + " TEXT, " +
                COL_TASK_ENERGY + " TEXT, " +
                COL_TASK_CATEGORY_ID + " INTEGER, " +
                COL_TASK_IS_COMPLETE + " INTEGER DEFAULT 0, " +
                COL_TASK_CREATED + " TEXT DEFAULT CURRENT_TIMESTAMP, " +
                COL_TASK_COMPLETED + " TEXT, " +
                "FOREIGN KEY(" + COL_TASK_USER_ID + ") REFERENCES " +
                TABLE_USERS + "(" + COL_USER_ID + "), " +
                "FOREIGN KEY(" + COL_TASK_CATEGORY_ID + ") REFERENCES " +
                TABLE_CATEGORIES + "(" + COL_CATEGORY_ID + "))";

        db.execSQL(sqlUsers);
        db.execSQL(sqlCategories);
        db.execSQL(sqlTasks);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TASKS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CATEGORIES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // ---------------------------
    // USER METHODS
    // ---------------------------

    public boolean registerUser(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues cv = new ContentValues();
        cv.put(COL_USERNAME, username);
        cv.put(COL_PASSWORD, password);

        long result;
        try {
            result = db.insertOrThrow(TABLE_USERS, null, cv);
        } catch (Exception e) {
            return false;
        }

        return result != -1;
    }

    public int checkLogin(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();

        String sql = "SELECT " + COL_USER_ID +
                " FROM " + TABLE_USERS +
                " WHERE " + COL_USERNAME + "=? AND " + COL_PASSWORD + "=?";

        Cursor c = db.rawQuery(sql, new String[]{username, password});

        if (c != null && c.moveToFirst()) {
            int id = c.getInt(0);
            c.close();
            return id;
        }

        if (c != null) {
            c.close();
        }

        return -1;
    }

    public Cursor getUserById(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(
                TABLE_USERS,
                null,
                COL_USER_ID + "=?",
                new String[]{String.valueOf(userId)},
                null, null, null
        );
    }

    public boolean usernameExists(String username, int excludeUserId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT " + COL_USER_ID +
                " FROM " + TABLE_USERS +
                " WHERE " + COL_USERNAME + "=? AND " + COL_USER_ID + "!=?",
                new String[]{username, String.valueOf(excludeUserId)}
        );

        boolean exists = c != null && c.moveToFirst();
        if (c != null) {
            c.close();
        }
        return exists;
    }

    public int updateUser(int userId, String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues cv = new ContentValues();
        cv.put(COL_USERNAME, username);
        cv.put(COL_PASSWORD, password);

        return db.update(TABLE_USERS, cv, COL_USER_ID + "=?",
                new String[]{ String.valueOf(userId) });
    }

    public int deleteUser(int userId) {
        SQLiteDatabase db = this.getWritableDatabase();

        db.delete(TABLE_TASKS, COL_TASK_USER_ID + "=?",
                new String[]{ String.valueOf(userId) });

        db.delete(TABLE_CATEGORIES, COL_CATEGORY_USER_ID + "=?",
                new String[]{ String.valueOf(userId) });

        return db.delete(TABLE_USERS, COL_USER_ID + "=?",
                new String[]{ String.valueOf(userId) });
    }

    // ---------------------------
    // TASK METHODS
    // ---------------------------

    public long insertTask(int userId, String name, String notes, String energy, int categoryId) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues cv = new ContentValues();
        cv.put(COL_TASK_USER_ID, userId);
        cv.put(COL_TASK_NAME, name);
        cv.put(COL_TASK_NOTES, notes);
        cv.put(COL_TASK_ENERGY, energy);
        cv.put(COL_TASK_CATEGORY_ID, categoryId);
        cv.put(COL_TASK_IS_COMPLETE, 0);
        cv.put(COL_TASK_COMPLETED, (String) null);

        return db.insert(TABLE_TASKS, null, cv);
    }

    public Cursor getTaskById(int taskId) {
        SQLiteDatabase db = this.getReadableDatabase();

        return db.query(
                TABLE_TASKS,
                null,
                COL_TASK_ID + "=?",
                new String[]{String.valueOf(taskId)},
                null, null, null
        );
    }

    public int updateTask(int taskId, String name, String notes, String energy, int categoryId, int isComplete) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues cv = new ContentValues();
        cv.put(COL_TASK_NAME, name);
        cv.put(COL_TASK_NOTES, notes);
        cv.put(COL_TASK_ENERGY, energy);
        cv.put(COL_TASK_CATEGORY_ID, categoryId);
        cv.put(COL_TASK_IS_COMPLETE, isComplete);

        if (isComplete == 1) {
            cv.put(COL_TASK_COMPLETED, String.valueOf(System.currentTimeMillis()));
        }

        return db.update(TABLE_TASKS, cv, COL_TASK_ID + "=?",
                new String[]{String.valueOf(taskId)});
    }

    public int deleteTask(int taskId) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_TASKS, COL_TASK_ID + "=?",
                new String[]{String.valueOf(taskId)});
    }

    public Cursor getTasksForUser(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();

        String[] columns = {
                COL_TASK_ID,
                COL_TASK_NAME,
                COL_TASK_ENERGY,
                COL_TASK_CATEGORY_ID,
                COL_TASK_IS_COMPLETE
        };

        String selection = COL_TASK_USER_ID + "=?";
        String[] selectionArgs = { String.valueOf(userId) };

        String orderBy =
                COL_TASK_IS_COMPLETE + " ASC, " +
                        "CASE " + COL_TASK_ENERGY +
                        " WHEN 'Low' THEN 0" +
                        " WHEN 'Medium' THEN 1" +
                        " WHEN 'High' THEN 2" +
                        " ELSE 3 END ASC, " +
                        COL_TASK_CREATED + " DESC";

        return db.query(TABLE_TASKS, columns, selection,
                selectionArgs, null, null, orderBy);
    }

    public Cursor getRandomIncompleteTask(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();

        String sql =
                "SELECT " +
                        COL_TASK_ID + ", " +
                        COL_TASK_NAME + ", " +
                        COL_TASK_ENERGY +
                        " FROM " + TABLE_TASKS +
                        " WHERE " + COL_TASK_USER_ID + "=? AND " +
                        COL_TASK_IS_COMPLETE + "=0 " +
                        " ORDER BY RANDOM() LIMIT 1";

        String[] args = { String.valueOf(userId) };
        return db.rawQuery(sql, args);
    }

    // ---------------------------
    // CATEGORY METHODS (3rd table CRUD)
    // ---------------------------

    public long insertCategory(int userId, String categoryName) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues cv = new ContentValues();
        cv.put(COL_CATEGORY_USER_ID, userId);
        cv.put(COL_CATEGORY_NAME, categoryName);

        return db.insert(TABLE_CATEGORIES, null, cv);
    }

    public Cursor getCategoriesForUser(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();

        String sql =
                "SELECT " + COL_CATEGORY_ID + ", " + COL_CATEGORY_NAME +
                        " FROM " + TABLE_CATEGORIES +
                        " WHERE " + COL_CATEGORY_USER_ID + "=? " +
                        " ORDER BY " + COL_CATEGORY_NAME + " ASC";

        return db.rawQuery(sql, new String[]{ String.valueOf(userId) });
    }

    public int updateCategory(int categoryId, String categoryName) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues cv = new ContentValues();
        cv.put(COL_CATEGORY_NAME, categoryName);

        return db.update(TABLE_CATEGORIES, cv, COL_CATEGORY_ID + "=?",
                new String[]{ String.valueOf(categoryId) });
    }

    public int deleteCategory(int categoryId) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_CATEGORIES, COL_CATEGORY_ID + "=?",
                new String[]{ String.valueOf(categoryId) });
    }

    // Get or create default "task" category for a user
    public int getOrCreateDefaultCategory(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        
        // Try to find existing "task" category
        String sql = "SELECT " + COL_CATEGORY_ID +
                " FROM " + TABLE_CATEGORIES +
                " WHERE " + COL_CATEGORY_USER_ID + "=? AND " +
                COL_CATEGORY_NAME + "=?";
        
        Cursor c = db.rawQuery(sql, new String[]{ String.valueOf(userId), "task" });
        
        if (c != null && c.moveToFirst()) {
            int categoryId = c.getInt(0);
            c.close();
            return categoryId;
        }
        
        if (c != null) {
            c.close();
        }
        
        // Category doesn't exist, create it
        db = this.getWritableDatabase();
        long result = insertCategory(userId, "task");
        return (int) result;
    }

    // ---------------------------
    // STATS QUERIES
    // ---------------------------

    public Cursor getCompletedTodayCount(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();

        String sql =
                "SELECT COUNT(*) FROM " + TABLE_TASKS +
                        " WHERE " + COL_TASK_USER_ID + "=? AND " +
                        COL_TASK_IS_COMPLETE + "=1";

        return db.rawQuery(sql, new String[]{ String.valueOf(userId) });
    }

    public Cursor getCompletedLifetime(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();

        String sql =
                "SELECT COUNT(*) FROM " + TABLE_TASKS +
                        " WHERE " + COL_TASK_USER_ID + "=? AND " +
                        COL_TASK_IS_COMPLETE + "=1";

        return db.rawQuery(sql, new String[]{ String.valueOf(userId) });
    }

    public Cursor getEnergyBreakdown(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();

        String sql =
                "SELECT " + COL_TASK_ENERGY + ", COUNT(*) " +
                        "FROM " + TABLE_TASKS +
                        " WHERE " + COL_TASK_USER_ID + "=? " +
                        "GROUP BY " + COL_TASK_ENERGY;

        return db.rawQuery(sql, new String[]{ String.valueOf(userId) });
    }
}
