package com.example.midtermresultapp;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Login screen. Accepts username & password and role (sent from RoleSelectionActivity).
 */
public class LoginActivity extends AppCompatActivity {
    TextView tvRole;
    EditText etUsername, etPassword;
    Button btnLogin;
    DBHelper db;
    String role;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        role = getIntent().getStringExtra("role");
        tvRole = findViewById(R.id.tvRole);
        tvRole.setText("Login as: " + role);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        db = new DBHelper(this);

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String u = etUsername.getText().toString().trim();
                String p = etPassword.getText().toString().trim();
                if (u.isEmpty() || p.isEmpty()) {
                    Toast.makeText(LoginActivity.this, "Enter username & password", Toast.LENGTH_SHORT).show();
                    return;
                }
                Cursor c = db.getUser(u, p, role);
                if (c.moveToFirst()) {
                    int id = c.getInt(0);
                    String name = c.getString(1);
                    c.close();
                    if ("professor".equals(role)) {
                        Intent i = new Intent(LoginActivity.this, ProfessorMainActivity.class);
                        i.putExtra("profId", id);
                        i.putExtra("profName", name);
                        startActivity(i);
                        finish();
                    } else {
                        Intent i = new Intent(LoginActivity.this, StudentMainActivity.class);
                        i.putExtra("studentId", id);
                        i.putExtra("studentName", name);
                        startActivity(i);
                        finish();
                    }
                } else {
                    Toast.makeText(LoginActivity.this, "Invalid credentials", Toast.LENGTH_SHORT).show();
                    c.close();
                }
            }
        });
    }
}
