package com.example.saurabhendsem;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class TopperActivity extends AppCompatActivity {

    DatabaseHelper db;
    TextView tvToppers;
    Button btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_topper);

        db = new DatabaseHelper(this);
        tvToppers = findViewById(R.id.tvToppers);
        btnBack = findViewById(R.id.btnBackTopper);

        btnBack.setOnClickListener(v -> finish());

        showToppers();
    }

    private void showToppers() {
        StringBuilder result = new StringBuilder();

        result.append("Subject 1 Topper: ").append(getTopperName(DatabaseHelper.COL_4)).append("\n");
        result.append("Subject 2 Topper: ").append(getTopperName(DatabaseHelper.COL_5)).append("\n");
        result.append("Subject 3 Topper: ").append(getTopperName(DatabaseHelper.COL_6)).append("\n");
        result.append("Overall (CGPA) Topper: ").append(getTopperName(DatabaseHelper.COL_7)).append("\n");

        tvToppers.setText(result.toString());
    }

    private String getTopperName(String col) {
        Cursor res = db.getTopper(col);
        if (res != null && res.moveToFirst()) {
            String name = res.getString(1);
            String score = res.getString(res.getColumnIndexOrThrow(col));
            return name + " (" + score + ")";
        }
        return "N/A";
    }
}
