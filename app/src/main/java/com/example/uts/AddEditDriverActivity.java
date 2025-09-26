package com.example.uts;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AddEditDriverActivity extends AppCompatActivity {

    EditText etDriverName, etDriverPhone, etDriverRating;
    Spinner spVehicle, spStatus;
    Button btnSaveDriver;

    DatabaseHelper db;
    int driverId = -1;
    String owner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_driver);

        db = new DatabaseHelper(this);

        // ambil username dari session
        SharedPreferences prefs = getSharedPreferences("uts_pref", MODE_PRIVATE);
        owner = prefs.getString("username", "");

        // inisialisasi view
        etDriverName = findViewById(R.id.etDriverName);
        etDriverPhone = findViewById(R.id.etDriverPhone);
        etDriverRating = findViewById(R.id.etDriverRating);
        spVehicle = findViewById(R.id.spVehicle);
        spStatus = findViewById(R.id.spStatus);
        btnSaveDriver = findViewById(R.id.btnSaveDriver);

        // isi spinner vehicle
        String[] vehicles = {"Motor", "Mobil", "Truk", "Bus"};
        ArrayAdapter<String> vehicleAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, vehicles);
        vehicleAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spVehicle.setAdapter(vehicleAdapter);

        // isi spinner status
        String[] statuses = {"online", "offline"};
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, statuses);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spStatus.setAdapter(statusAdapter);

        // ambil data driver jika edit
        driverId = getIntent().getIntExtra("driver_id", -1);

        if (driverId != -1) {
            Driver d = db.getDriverById(driverId, owner);
            if (d != null) {
                etDriverName.setText(d.getName());
                etDriverPhone.setText(d.getPhone());
                etDriverRating.setText(String.valueOf(d.getRating()));

                // set spinner vehicle
                for (int i = 0; i < vehicles.length; i++) {
                    if (vehicles[i].equals(d.getVehicle())) {
                        spVehicle.setSelection(i);
                        break;
                    }
                }

                // set spinner status
                spStatus.setSelection(d.getStatus().equals("online") ? 0 : 1);
            }
        }

        btnSaveDriver.setOnClickListener(v -> {
            String name = etDriverName.getText().toString().trim();
            String phone = etDriverPhone.getText().toString().trim();
            String ratingStr = etDriverRating.getText().toString().trim();
            String vehicle = spVehicle.getSelectedItem().toString();
            String status = spStatus.getSelectedItem().toString();

            if (name.isEmpty() || phone.isEmpty() || ratingStr.isEmpty()) {
                Toast.makeText(this, "Lengkapi semua data", Toast.LENGTH_SHORT).show();
                return;
            }

            float rating = 0;
            try {
                rating = Float.parseFloat(ratingStr);
                if (rating < 0) rating = 0;
                if (rating > 5) rating = 5;
            } catch (Exception e) {
                Toast.makeText(this, "Rating harus angka", Toast.LENGTH_SHORT).show();
                return;
            }

            Driver d = new Driver();
            d.setName(name);
            d.setPhone(phone);
            d.setVehicle(vehicle);
            d.setStatus(status);
            d.setRating(rating);

            boolean success;
            if (driverId == -1) {
                // tambah driver baru
                long id = db.addDriver(d, owner);
                success = id > 0;
            } else {
                d.setId(driverId);
                success = db.updateDriver(d, owner);
            }

            if (success) {
                Toast.makeText(this, "Berhasil disimpan", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "Gagal menyimpan driver", Toast.LENGTH_SHORT).show();
            }
        });
    }
}