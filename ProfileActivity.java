package com.example.dbtemplate;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class ProfileActivity extends AppCompatActivity {
    DatabaseHelper db;
    TextView tvId;
    EditText etUsername, etPassword, etEmail;
    String currentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Setup Toolbar to make the menu visible
        Toolbar toolbar = findViewById(R.id.my_toolbar);
        setSupportActionBar(toolbar);

        db = new DatabaseHelper(this);
        tvId = findViewById(R.id.tvId);
        etUsername = findViewById(R.id.etUpUsername);
        etPassword = findViewById(R.id.etUpPassword);
        etEmail = findViewById(R.id.etUpEmail);

        String username = getIntent().getStringExtra("USERNAME");
        fetchData(username);
    }

    private void fetchData(String username) {
        Cursor res = db.getUserData(username);
        if (res.getCount() == 0) {
            Toast.makeText(this, "No data found", Toast.LENGTH_SHORT).show();
            return;
        }

        if (res.moveToFirst()) {
            currentId = res.getString(0);
            tvId.setText("ID: " + currentId);
            etUsername.setText(res.getString(1));
            etPassword.setText(res.getString(2));
            etEmail.setText(res.getString(3));
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        
        if (id == R.id.action_update) {
            boolean isUpdate = db.updateData(currentId,
                    etUsername.getText().toString(),
                    etPassword.getText().toString(),
                    etEmail.getText().toString());
            if (isUpdate) {
                Toast.makeText(this, "Data Updated", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Data Not Updated", Toast.LENGTH_SHORT).show();
            }
            return true;
        } else if (id == R.id.action_delete) {
            Integer deletedRows = db.deleteData(currentId);
            if (deletedRows > 0) {
                Toast.makeText(this, "Data Deleted", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Data Not Deleted", Toast.LENGTH_SHORT).show();
            }
            return true;
        } else if (id == R.id.action_logout) {
            Toast.makeText(this, "Logging out", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            return true;
        }
        
        return super.onOptionsItemSelected(item);
    }
}
