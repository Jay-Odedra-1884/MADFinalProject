package com.example.midtermresultapp;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

/**
 * Professor dashboard: shows subjects assigned to this professor.
 * Clicking a subject opens SubjectActivity to enter marks.
 */
public class ProfessorMainActivity extends AppCompatActivity {
    DBHelper db;
    ListView lvSubjects;
    ArrayList<Integer> subjectIds;
    ArrayList<String> subjectNames;
    int profId;
    TextView tvWelcome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_professor_main);

        db = new DBHelper(this);
        lvSubjects = findViewById(R.id.lvSubjects);
        tvWelcome = findViewById(R.id.tvProfWelcome);

        profId = getIntent().getIntExtra("profId", -1);
        String profName = getIntent().getStringExtra("profName");
        tvWelcome.setText("Welcome, " + profName);

        loadSubjects();

        lvSubjects.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int position, long l) {
                if (subjectIds.size() == 0) {
                    Toast.makeText(ProfessorMainActivity.this, "No subjects assigned", Toast.LENGTH_SHORT).show();
                    return;
                }
                int subjectId = subjectIds.get(position);
                Intent i = new Intent(ProfessorMainActivity.this, SubjectActivity.class);
                i.putExtra("subjectId", subjectId);
                startActivity(i);
            }
        });
    }

    private void loadSubjects() {
        subjectIds = new ArrayList<>();
        subjectNames = new ArrayList<>();
        Cursor c = db.getSubjectsForProfessor(profId);
        if (c.moveToFirst()) {
            do {
                subjectIds.add(c.getInt(0));
                subjectNames.add(c.getString(1));
            } while (c.moveToNext());
        }
        c.close();

        if (subjectNames.isEmpty()) {
            subjectNames.add("No subjects assigned");
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, subjectNames);
        lvSubjects.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadSubjects(); // refresh when coming back (if needed)
    }
}
