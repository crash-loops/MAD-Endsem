package com.example.saurabhendsem;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class DisplayStudentActivity extends AppCompatActivity {

    DatabaseHelper db;
    EditText etSearchId, etName, etAtt, etS1, etS2, etS3;
    TextView tvDisplay;
    Button btnFetch, btnEdit, btnDelete, btnBack, btnViewAll;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_display_student);

        db = new DatabaseHelper(this);
        
        etSearchId = findViewById(R.id.etSearchId);
        etName = findViewById(R.id.etEditName);
        etAtt = findViewById(R.id.etEditAtt);
        etS1 = findViewById(R.id.etEditS1);
        etS2 = findViewById(R.id.etEditS2);
        etS3 = findViewById(R.id.etEditS3);
        
        tvDisplay = findViewById(R.id.tvDisplay);
        btnFetch = findViewById(R.id.btnFetch);
        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);
        btnBack = findViewById(R.id.btnBackDisplay);
        btnViewAll = findViewById(R.id.btnViewAll);

        btnBack.setOnClickListener(v -> finish());
        
        btnFetch.setOnClickListener(v -> {
            String id = etSearchId.getText().toString();
            if(id.isEmpty()) return;
            Cursor res = db.getStudentById(id);
            if(res != null && res.moveToFirst()) {
                etName.setText(res.getString(1));
                etAtt.setText(res.getString(2));
                etS1.setText(res.getString(3));
                etS2.setText(res.getString(4));
                etS3.setText(res.getString(5));
            } else {
                Toast.makeText(this, "ID not found", Toast.LENGTH_SHORT).show();
            }
        });

        btnEdit.setOnClickListener(v -> {
            String id = etSearchId.getText().toString();
            if(id.isEmpty()) {
                Toast.makeText(this, "Fetch by ID first", Toast.LENGTH_SHORT).show();
                return;
            }
            boolean isUpdate = db.updateData(id, 
                    etName.getText().toString(),
                    Integer.parseInt(etAtt.getText().toString().isEmpty() ? "0" : etAtt.getText().toString()),
                    Integer.parseInt(etS1.getText().toString().isEmpty() ? "0" : etS1.getText().toString()),
                    Integer.parseInt(etS2.getText().toString().isEmpty() ? "0" : etS2.getText().toString()),
                    Integer.parseInt(etS3.getText().toString().isEmpty() ? "0" : etS3.getText().toString()),
                    0.0 // CGPA will be recalculated by menu option
            );
            if(isUpdate) Toast.makeText(this, "Updated!", Toast.LENGTH_SHORT).show();
            viewAll();
        });

        btnDelete.setOnClickListener(v -> {
            String id = etSearchId.getText().toString();
            if(id.isEmpty()) return;
            db.deleteData(id);
            Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show();
            viewAll();
        });

        btnViewAll.setOnClickListener(v -> viewAll());
    }

    private void viewAll() {
        Cursor res = db.getAllData();
        if (res.getCount() == 0) {
            tvDisplay.setText("Empty Database");
            return;
        }
        StringBuilder buffer = new StringBuilder();
        while (res.moveToNext()) {
            buffer.append("ID: ").append(res.getString(0)).append(" | Name: ").append(res.getString(1)).append("\n");
            buffer.append("Att: ").append(res.getString(2)).append(" | Marks: ").append(res.getInt(3)).append(", ").append(res.getInt(4)).append(", ").append(res.getInt(5)).append("\n");
            buffer.append("CGPA: ").append(res.getString(6)).append("\n------------------\n");
        }
        tvDisplay.setText(buffer.toString());
    }
}
