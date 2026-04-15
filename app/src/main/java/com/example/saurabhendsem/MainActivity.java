package com.example.saurabhendsem;

import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class MainActivity extends AppCompatActivity {

    DatabaseHelper db;
    EditText etName, etAttendance, etSub1, etSub2, etSub3;
    CheckBox cbSub1, cbSub2, cbSub3;
    LinearLayout attendanceLayout, marksLayout;
    Button btnSaveAttendance, btnSaveMarks;
    TextView tvHint;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        db = new DatabaseHelper(this);

        etName = findViewById(R.id.etStudentName);
        etAttendance = findViewById(R.id.etAttendance);
        etSub1 = findViewById(R.id.etSub1);
        etSub2 = findViewById(R.id.etSub2);
        etSub3 = findViewById(R.id.etSub3);
        cbSub1 = findViewById(R.id.cbSub1);
        cbSub2 = findViewById(R.id.cbSub2);
        cbSub3 = findViewById(R.id.cbSub3);
        attendanceLayout = findViewById(R.id.attendanceLayout);
        marksLayout = findViewById(R.id.marksLayout);
        btnSaveAttendance = findViewById(R.id.btnSaveAttendance);
        btnSaveMarks = findViewById(R.id.btnSaveMarks);
        tvHint = findViewById(R.id.tvHint);

        cbSub1.setOnCheckedChangeListener((buttonView, isChecked) -> etSub1.setVisibility(isChecked ? View.VISIBLE : View.GONE));
        cbSub2.setOnCheckedChangeListener((buttonView, isChecked) -> etSub2.setVisibility(isChecked ? View.VISIBLE : View.GONE));
        cbSub3.setOnCheckedChangeListener((buttonView, isChecked) -> etSub3.setVisibility(isChecked ? View.VISIBLE : View.GONE));

        btnSaveAttendance.setOnClickListener(v -> saveAttendance());
        btnSaveMarks.setOnClickListener(v -> showSaveMarksDialog());
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        tvHint.setVisibility(View.GONE);
        if (id == R.id.enter_attendance) {
            attendanceLayout.setVisibility(View.VISIBLE);
            marksLayout.setVisibility(View.GONE);
            return true;
        } else if (id == R.id.enter_marks) {
            attendanceLayout.setVisibility(View.GONE);
            marksLayout.setVisibility(View.VISIBLE);
            return true;
        } else if (id == R.id.calculate_cgpa) {
            calculateAndStoreCGPA();
            return true;
        } else if (id == R.id.show_topper) {
            startActivity(new Intent(this, TopperActivity.class));
            return true;
        } else if (id == R.id.display_student) {
            startActivity(new Intent(this, DisplayStudentActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void saveAttendance() {
        String name = etName.getText().toString().trim();
        String attStr = etAttendance.getText().toString().trim();
        if (name.isEmpty() || attStr.isEmpty()) {
            Toast.makeText(this, "Enter name and attendance", Toast.LENGTH_SHORT).show();
            return;
        }
        int attendance = Integer.parseInt(attStr);
        
        Cursor res = db.getStudentByName(name);
        if (res.moveToFirst()) {
            String id = res.getString(0);
            db.updateData(id, name, attendance, res.getInt(3), res.getInt(4), res.getInt(5), res.getDouble(6));
            Toast.makeText(this, "Attendance Updated", Toast.LENGTH_SHORT).show();
        } else {
            db.insertData(name, attendance, 0, 0, 0, 0.0);
            Toast.makeText(this, "Attendance Saved", Toast.LENGTH_SHORT).show();
        }
        etAttendance.setText("");
    }

    private void showSaveMarksDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Confirm Save")
                .setMessage("Save marks for " + etName.getText().toString() + "?")
                .setPositiveButton("Yes", (dialog, which) -> saveMarks())
                .setNegativeButton("No", (dialog, which) -> clearMarks())
                .show();
    }

    private void saveMarks() {
        String name = etName.getText().toString().trim();
        if (name.isEmpty()) {
            Toast.makeText(this, "Enter name", Toast.LENGTH_SHORT).show();
            return;
        }
        int s1 = (cbSub1.isChecked() && !etSub1.getText().toString().isEmpty()) ? Integer.parseInt(etSub1.getText().toString()) : 0;
        int s2 = (cbSub2.isChecked() && !etSub2.getText().toString().isEmpty()) ? Integer.parseInt(etSub2.getText().toString()) : 0;
        int s3 = (cbSub3.isChecked() && !etSub3.getText().toString().isEmpty()) ? Integer.parseInt(etSub3.getText().toString()) : 0;

        Cursor res = db.getStudentByName(name);
        if (res.moveToFirst()) {
            String id = res.getString(0);
            db.updateData(id, name, res.getInt(2), s1, s2, s3, res.getDouble(6));
            Toast.makeText(this, "Marks Updated", Toast.LENGTH_SHORT).show();
        } else {
            db.insertData(name, 0, s1, s2, s3, 0.0);
            Toast.makeText(this, "Marks Saved", Toast.LENGTH_SHORT).show();
        }
        clearMarks();
    }

    private void clearMarks() {
        etSub1.setText(""); etSub2.setText(""); etSub3.setText("");
        cbSub1.setChecked(false); cbSub2.setChecked(false); cbSub3.setChecked(false);
    }

    private void calculateAndStoreCGPA() {
        Cursor res = db.getAllData();
        if (res.getCount() == 0) {
            Toast.makeText(this, "No data", Toast.LENGTH_SHORT).show();
            return;
        }
        while (res.moveToNext()) {
            double cgpa = ((res.getInt(3) * 4.0) + (res.getInt(4) * 3.0) + (res.getInt(5) * 3.0)) / 100.0;
            db.updateData(res.getString(0), res.getString(1), res.getInt(2), res.getInt(3), res.getInt(4), res.getInt(5), cgpa);
        }
        Toast.makeText(this, "CGPA Calculated!", Toast.LENGTH_SHORT).show();
    }
}
