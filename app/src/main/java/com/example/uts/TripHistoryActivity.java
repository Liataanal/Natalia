package com.example.uts;

import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.view.Gravity;

import androidx.appcompat.app.AppCompatActivity;

public class TripHistoryActivity extends AppCompatActivity {
    DatabaseHelper db;
    LinearLayout tripContainer;
    Button btnBackMain;
    SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trip_history);

        db = new DatabaseHelper(this);
        prefs = getSharedPreferences("uts_pref", MODE_PRIVATE);

        tripContainer = findViewById(R.id.tripContainer);
        btnBackMain = findViewById(R.id.btnBackMain);

        btnBackMain.setOnClickListener(v -> finish());
        loadTripHistory();
    }

    private void loadTripHistory() {
        String owner = prefs.getString("username", "");
        Cursor cursor = db.getAllTripHistory(owner);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                // Ambil kolom dari query JOIN
                String driverName = cursor.getString(cursor.getColumnIndexOrThrow("driver_name"));
                String startLoc = cursor.getString(cursor.getColumnIndexOrThrow("from_loc"));
                String endLoc = cursor.getString(cursor.getColumnIndexOrThrow("to_loc"));
                String waktu = cursor.getString(cursor.getColumnIndexOrThrow("time"));

                // Tampilkan ke TextView
                TextView tv = new TextView(this);
                tv.setText("Driver: " + driverName +
                        "\nDari: " + startLoc +
                        "\nKe: " + endLoc +
                        "\nWaktu: " + waktu);
                tv.setPadding(16, 16, 16, 16);
                tv.setBackgroundResource(android.R.drawable.dialog_holo_light_frame);
                tv.setGravity(Gravity.START);

                tripContainer.addView(tv);

            } while (cursor.moveToNext());

            cursor.close();
        } else {
            TextView tv = new TextView(this);
            tv.setText("Belum ada riwayat trip.");
            tv.setPadding(16, 16, 16, 16);
            tripContainer.addView(tv);
        }
    }
}
