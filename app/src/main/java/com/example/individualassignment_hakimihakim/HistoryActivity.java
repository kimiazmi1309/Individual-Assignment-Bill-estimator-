package com.example.individualassignment_hakimihakim;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class HistoryActivity extends AppCompatActivity {

    ListView listViewBills;
    DatabaseHelper myDb;
    ArrayList<String> listDisplay;
    ArrayList<String> listIds;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        listViewBills = findViewById(R.id.listViewBills);
        myDb = new DatabaseHelper(this);
        listDisplay = new ArrayList<>();
        listIds = new ArrayList<>();

        loadData();

        listViewBills.setOnItemClickListener((parent, view, position, id) -> {
            String selectedId = listIds.get(position);
            Intent intent = new Intent(HistoryActivity.this, DetailActivity.class);
            intent.putExtra("BILL_ID", selectedId);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData(); // Refresh list selepas Edit atau Delete
    }

    private void loadData() {
        listDisplay.clear();
        listIds.clear();
        Cursor cursor = myDb.getAllData();

        if (cursor.getCount() == 0) {
            Toast.makeText(this, "No bill records found.", Toast.LENGTH_SHORT).show();
        } else {
            while (cursor.moveToNext()) {
                String id = cursor.getString(0);
                String month = cursor.getString(1);
                double finalCost = cursor.getDouble(5);

                listIds.add(id);
                // Syarat: Papar Month dan Final cost sahaja
                listDisplay.add(month + "  -  RM " + String.format("%.2f", finalCost));
            }
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, listDisplay);
        listViewBills.setAdapter(adapter);
    }
}