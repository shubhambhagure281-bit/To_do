package com.example.to_do;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class Task extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "Student.db";
    public static final String TABLE_NAME = "student_table";
    public static final String COL_1 = "ID";
    public static final String COL_2 = "NAME";
    public static final String COL_3 = "ROLL";

    private DatabaseReference mDatabase;

    public Task(@Nullable Context context) {
        super(context, DATABASE_NAME, null, 2);
        // Initialize Firebase Realtime Database
        mDatabase = FirebaseDatabase.getInstance().getReference("students");
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("create table " + TABLE_NAME + " (ID INTEGER PRIMARY KEY AUTOINCREMENT, NAME TEXT, ROLL TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    // Local Insert + Firebase Sync
    public boolean insertData(String name, String roll) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_2, name);
        contentValues.put(COL_3, roll);
        long result = db.insert(TABLE_NAME, null, contentValues);
        
        if (result != -1) {
            // Push to Firebase with the same ID
            mDatabase.child(String.valueOf(result)).setValue(new StudentModel(name, roll));
            return true;
        }
        return false;
    }

    // Local Update + Firebase Update
    public boolean updateData(String id, String name, String roll) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_1, id);
        contentValues.put(COL_2, name);
        contentValues.put(COL_3, roll);
        int affected = db.update(TABLE_NAME, contentValues, "ID = ?", new String[]{id});
        
        if (affected > 0) {
            // Update in Firebase
            mDatabase.child(id).setValue(new StudentModel(name, roll));
            return true;
        }
        return false;
    }

    // Local Delete + Firebase Delete
    public Integer deleteData(String id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int deleted = db.delete(TABLE_NAME, "ID = ?", new String[]{id});
        if (deleted > 0) {
            // Remove from Firebase
            mDatabase.child(id).removeValue();
        }
        return deleted;
    }

    public Cursor getAllData() {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.rawQuery("select * from " + TABLE_NAME, null);
    }

    public int getStudentCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_NAME, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    public Cursor searchData(String query) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_NAME + " WHERE NAME LIKE ? OR ROLL LIKE ?", new String[]{"%" + query + "%", "%" + query + "%"});
    }

    // Model class for Firebase
    public static class StudentModel {
        public String name;
        public String roll;

        public StudentModel() {}

        public StudentModel(String name, String roll) {
            this.name = name;
            this.roll = roll;
        }
    }
}
