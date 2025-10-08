package com.example.midtermresultapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import androidx.annotation.Nullable;

/**
 * Simple SQLite DB helper. Prepopulates users, subjects, enrollments.
 * Tables: users, subjects, enrollments, marks
 */
public class DBHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "midterm.db";
    private static final int DB_VERSION = 1;

    public DBHelper(@Nullable Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_USERS = "CREATE TABLE users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT, username TEXT UNIQUE, password TEXT, role TEXT)";
        String CREATE_SUBJECTS = "CREATE TABLE subjects (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, professor_id INTEGER)";
        String CREATE_ENROLLMENTS = "CREATE TABLE enrollments (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, student_id INTEGER, subject_id INTEGER)";
        String CREATE_MARKS = "CREATE TABLE marks (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, student_id INTEGER, subject_id INTEGER, marks INTEGER)";

        db.execSQL(CREATE_USERS);
        db.execSQL(CREATE_SUBJECTS);
        db.execSQL(CREATE_ENROLLMENTS);
        db.execSQL(CREATE_MARKS);

        // Preload users: 1 professor + 4 students
        db.execSQL("INSERT INTO users (name, username, password, role) VALUES ('Dr. Raj Patel', 'prof1', 'profpass', 'professor')");
        db.execSQL("INSERT INTO users (name, username, password, role) VALUES ('Alice Kumar', 's1', 's1pass', 'student')");
        db.execSQL("INSERT INTO users (name, username, password, role) VALUES ('Bob Mehta', 's2', 's2pass', 'student')");
        db.execSQL("INSERT INTO users (name, username, password, role) VALUES ('Charlie Shah', 's3', 's3pass', 'student')");
        db.execSQL("INSERT INTO users (name, username, password, role) VALUES ('David Joshi', 's4', 's4pass', 'student')");

        // get professor id (we inserted professor first)
        long profId = -1;
        Cursor cur = db.rawQuery("SELECT id FROM users WHERE username = 'prof1'", null);
        if (cur.moveToFirst()) profId = cur.getLong(0);
        cur.close();

        // Create two subjects assigned to prof (max 2)
        db.execSQL("INSERT INTO subjects (name, professor_id) VALUES ('Mobile App Development', " + profId + ")");
        db.execSQL("INSERT INTO subjects (name, professor_id) VALUES ('Data Structures', " + profId + ")");

        // Get subject IDs
        long subj1 = -1, subj2 = -1;
        cur = db.rawQuery("SELECT id,name FROM subjects", null);
        while (cur.moveToNext()) {
            long id = cur.getLong(0);
            String name = cur.getString(1);
            if ("Mobile App Development".equals(name)) subj1 = id;
            if ("Data Structures".equals(name)) subj2 = id;
        }
        cur.close();

        // Get student ids
        long s1 = getUserIdByUsername(db, "s1");
        long s2 = getUserIdByUsername(db, "s2");
        long s3 = getUserIdByUsername(db, "s3");
        long s4 = getUserIdByUsername(db, "s4");

        // Enroll students: subject1 -> s1,s2,s3 ; subject2 -> s2,s3,s4 (both <=5)
        if (subj1 != -1) {
            db.execSQL("INSERT INTO enrollments (student_id, subject_id) VALUES (" + s1 + ", " + subj1 + ")");
            db.execSQL("INSERT INTO enrollments (student_id, subject_id) VALUES (" + s2 + ", " + subj1 + ")");
            db.execSQL("INSERT INTO enrollments (student_id, subject_id) VALUES (" + s3 + ", " + subj1 + ")");
        }
        if (subj2 != -1) {
            db.execSQL("INSERT INTO enrollments (student_id, subject_id) VALUES (" + s2 + ", " + subj2 + ")");
            db.execSQL("INSERT INTO enrollments (student_id, subject_id) VALUES (" + s3 + ", " + subj2 + ")");
            db.execSQL("INSERT INTO enrollments (student_id, subject_id) VALUES (" + s4 + ", " + subj2 + ")");
        }
    }

    private long getUserIdByUsername(SQLiteDatabase db, String username) {
        Cursor c = db.rawQuery("SELECT id FROM users WHERE username = ?", new String[]{username});
        long id = -1;
        if (c.moveToFirst()) id = c.getLong(0);
        c.close();
        return id;
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // simple drop & recreate
        db.execSQL("DROP TABLE IF EXISTS marks");
        db.execSQL("DROP TABLE IF EXISTS enrollments");
        db.execSQL("DROP TABLE IF EXISTS subjects");
        db.execSQL("DROP TABLE IF EXISTS users");
        onCreate(db);
    }

    // lookup user by username/password/role; returns Cursor (id, name) if match
    public Cursor getUser(String username, String password, String role) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT id, name FROM users WHERE username=? AND password=? AND role=?",
                new String[]{username, password, role});
    }

    // subjects for professor -> SELECT id, name FROM subjects WHERE professor_id=?
    public Cursor getSubjectsForProfessor(long professorId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT id, name FROM subjects WHERE professor_id = ?",
                new String[]{String.valueOf(professorId)});
    }

    // students enrolled in subject -> returns user id & name
    public Cursor getStudentsForSubject(long subjectId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT u.id, u.name FROM users u JOIN enrollments e ON u.id = e.student_id WHERE e.subject_id = ?",
                new String[]{String.valueOf(subjectId)});
    }

    // get marks for given student & subject. Returns Integer or null if not present
    public Integer getMarksForStudentSubject(int studentId, int subjectId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT marks FROM marks WHERE student_id = ? AND subject_id = ?",
                new String[]{String.valueOf(studentId), String.valueOf(subjectId)});
        Integer res = null;
        if (c.moveToFirst()) {
            res = c.getInt(0);
        }
        c.close();
        return res;
    }

    // save or update marks
    public void saveMarks(int studentId, int subjectId, int marks) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor c = db.rawQuery("SELECT id FROM marks WHERE student_id = ? AND subject_id = ?",
                new String[]{String.valueOf(studentId), String.valueOf(subjectId)});
        ContentValues cv = new ContentValues();
        cv.put("marks", marks);
        if (c.moveToFirst()) {
            // update
            int id = c.getInt(0);
            db.update("marks", cv, "id = ?", new String[]{String.valueOf(id)});
        } else {
            // insert
            cv.put("student_id", studentId);
            cv.put("subject_id", subjectId);
            db.insert("marks", null, cv);
        }
        c.close();
    }

    // subjects a student is enrolled in
    public Cursor getSubjectsForStudent(int studentId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT s.id, s.name FROM subjects s JOIN enrollments e ON s.id = e.subject_id WHERE e.student_id = ?",
                new String[]{String.valueOf(studentId)});
    }

    // helper to get username/name by id
    public String getUserNameById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT name FROM users WHERE id = ?", new String[]{String.valueOf(id)});
        String name = null;
        if (c.moveToFirst()) name = c.getString(0);
        c.close();
        return name;
    }

    // helper to get subject name by id
    public String getSubjectNameById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT name FROM subjects WHERE id = ?", new String[]{String.valueOf(id)});
        String name = null;
        if (c.moveToFirst()) name = c.getString(0);
        c.close();
        return name;
    }
}
