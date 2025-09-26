package com.example.uts;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements DriverAdapter.DriverListener {
    RecyclerView recyclerDrivers;
    Button btnAdd, btnTrips, btnLogout;
    DatabaseHelper db;
    DriverAdapter adapter;
    ArrayList<Driver> list;
    SharedPreferences prefs;
    String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHelper(this);
        prefs = getSharedPreferences("uts_pref", MODE_PRIVATE);
        username = prefs.getString("username", "");

        recyclerDrivers = findViewById(R.id.recyclerDrivers);
        btnAdd = findViewById(R.id.btnAddDriver);
        btnTrips = findViewById(R.id.btnTripHistory);
        btnLogout = findViewById(R.id.btnLogout);

        recyclerDrivers.setLayoutManager(new LinearLayoutManager(this));

        list = new ArrayList<>();
        adapter = new DriverAdapter(list, this);
        recyclerDrivers.setAdapter(adapter);

        loadDrivers();

        btnAdd.setOnClickListener(v -> {
            Intent i = new Intent(this, AddEditDriverActivity.class);
            startActivityForResult(i, 100);
        });

        btnTrips.setOnClickListener(v -> {
            startActivity(new Intent(this, TripHistoryActivity.class));
        });

        btnLogout.setOnClickListener(v -> {
            prefs.edit().clear().apply();
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void loadDrivers() {
        list.clear();
        list.addAll(db.getAllDrivers(username));
        adapter.notifyDataSetChanged();
    }

    @Override
    public void onEdit(Driver d) {
        Intent i = new Intent(this, AddEditDriverActivity.class);
        i.putExtra("driver_id", d.getId());
        startActivityForResult(i, 101);
    }

    @Override
    public void onDelete(Driver d) {
        new AlertDialog.Builder(this)
                .setTitle("Hapus Driver")
                .setMessage("Apakah anda yakin ingin menghapus driver " + d.getName() + "?")
                .setPositiveButton("Ya", (dialog, which) -> {
                    boolean ok = db.deleteDriver(d.getId(), username);
                    if (ok) {
                        Toast.makeText(this, "Driver dihapus", Toast.LENGTH_SHORT).show();
                        loadDrivers();
                    } else {
                        Toast.makeText(this, "Gagal hapus driver", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    @Override
    public void onStartTrip(Driver d) {
        String from = "Lokasi A";
        String to = "Lokasi B";
        String waktu = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
        long id = db.addTrip(d.getId(), from, to, waktu, username);
        if (id > 0) {
            Toast.makeText(this, "Trip dicatat untuk " + d.getName(), Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Gagal mencatat trip", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            loadDrivers();
        }
    }
}