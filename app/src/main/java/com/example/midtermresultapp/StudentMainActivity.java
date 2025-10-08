package com.example.midtermresultapp;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

/**
 * Student dashboard: button to check results. Shows list of enrolled subjects + marks or "Result is to be declared".
 */
public class StudentMainActivity extends AppCompatActivity {
    DBHelper db;
    int studentId;
    TextView tvWelcome;
    Button btnCheck;
    ListView lvResults;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_main);

        db = new DBHelper(this);
        tvWelcome = findViewById(R.id.tvStudentWelcome);
        btnCheck = findViewById(R.id.btnCheckResults);
        lvResults = findViewById(R.id.lvResults);

        studentId = getIntent().getIntExtra("studentId", -1);
        String name = getIntent().getStringExtra("studentName");
        tvWelcome.setText("Welcome, " + name);

        btnCheck.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                loadResults();
            }
        });
    }

    private void loadResults() {
        ArrayList<String> list = new ArrayList<>();
        Cursor c = db.getSubjectsForStudent(studentId);
        if (c.moveToFirst()) {
            do {
                int subjId = c.getInt(0);
                String subjName = c.getString(1);
                Integer marks = db.getMarksForStudentSubject(studentId, subjId);
                if (marks == null) list.add(subjName + " — Result is to be declared");
                else list.add(subjName + " — Marks: " + marks);
            } while (c.moveToNext());
        } else {
            list.add("You are not enrolled in any subject");
        }
        c.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, list);
        lvResults.setAdapter(adapter);
    }
}
