package com.example.midtermresultapp;

import android.content.DialogInterface;
import android.database.Cursor;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

/**
 * Shows enrolled students for a subject. Tapping a student opens dialog to enter/update marks.
 */
public class SubjectActivity extends AppCompatActivity {
    DBHelper db;
    int subjectId;
    ListView lvStudents;
    TextView tvSubjectName;
    ArrayList<Integer> studentIds;
    ArrayList<String> displayStrings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subject);

        db = new DBHelper(this);
        lvStudents = findViewById(R.id.lvStudents);
        tvSubjectName = findViewById(R.id.tvSubjectName);

        subjectId = getIntent().getIntExtra("subjectId", -1);
        String subjectName = db.getSubjectNameById(subjectId);
        tvSubjectName.setText("Subject: " + subjectName);

        loadStudents();

        lvStudents.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int position, long l) {
                int studentId = studentIds.get(position);
                showMarksDialog(studentId);
            }
        });
    }

    private void loadStudents() {
        studentIds = new ArrayList<>();
        displayStrings = new ArrayList<>();
        Cursor c = db.getStudentsForSubject(subjectId);
        if (c.moveToFirst()) {
            do {
                int sid = c.getInt(0);
                String sname = c.getString(1);
                Integer marks = db.getMarksForStudentSubject(sid, subjectId);
                String display = sname;
                if (marks == null) display += " — [Result is to be declared]";
                else display += " — Marks: " + marks;
                studentIds.add(sid);
                displayStrings.add(display);
            } while (c.moveToNext());
        }
        c.close();

        if (displayStrings.isEmpty()) displayStrings.add("No students enrolled");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, displayStrings);
        lvStudents.setAdapter(adapter);
    }

    private void showMarksDialog(final int studentId) {
        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        Integer existing = db.getMarksForStudentSubject(studentId, subjectId);
        if (existing != null) input.setText(String.valueOf(existing));

        String title = "Enter marks for " + db.getUserNameById(studentId) + " (0-100)";

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setView(input)
                .setPositiveButton("Save", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int whichButton) {
                        String val = input.getText().toString().trim();
                        if (val.isEmpty()) {
                            Toast.makeText(SubjectActivity.this, "Enter marks", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        int marks;
                        try {
                            marks = Integer.parseInt(val);
                        } catch (NumberFormatException e) {
                            Toast.makeText(SubjectActivity.this, "Invalid number", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        if (marks < 0 || marks > 100) {
                            Toast.makeText(SubjectActivity.this, "Marks must be 0-100", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        db.saveMarks(studentId, subjectId, marks);
                        Toast.makeText(SubjectActivity.this, "Saved", Toast.LENGTH_SHORT).show();
                        loadStudents(); // refresh list
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStudents();
    }
}
