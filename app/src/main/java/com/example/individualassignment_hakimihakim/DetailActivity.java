package com.example.individualassignment_hakimihakim;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class DetailActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    EditText etUnit, etRebate;
    TextView tvCharges, tvFinalCost;
    Button btnUpdate, btnDelete;
    DatabaseHelper myDb;
    String billId;
    String[] months = {"January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        myDb = new DatabaseHelper(this);
        billId = getIntent().getStringExtra("BILL_ID");

        spinnerMonth = findViewById(R.id.spinnerDetailMonth);
        etUnit = findViewById(R.id.etDetailUnit);
        etRebate = findViewById(R.id.etDetailRebate);
        tvCharges = findViewById(R.id.tvDetailCharges);
        tvFinalCost = findViewById(R.id.tvDetailFinalCost);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, months);
        spinnerMonth.setAdapter(adapter);

        loadBillDetails();

        btnUpdate.setOnClickListener(v -> updateBill());
        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    private void loadBillDetails() {
        Cursor cursor = myDb.getDataById(billId);
        if (cursor.moveToFirst()) {
            String month = cursor.getString(1);
            int unit = cursor.getInt(2);
            double totalCharges = cursor.getDouble(3);
            int rebate = cursor.getInt(4);
            double finalCost = cursor.getDouble(5);

            for (int i = 0; i < months.length; i++) {
                if (months[i].equals(month)) {
                    spinnerMonth.setSelection(i);
                    break;
                }
            }
            etUnit.setText(String.valueOf(unit));
            etRebate.setText(String.valueOf(rebate));
            tvCharges.setText(String.format("Total Charges: RM %.2f", totalCharges));
            tvFinalCost.setText(String.format("Final Cost: RM %.2f", finalCost));
        }
    }

    private void updateBill() {
        String unitStr = etUnit.getText().toString().trim();
        String rebateStr = etRebate.getText().toString().trim();

        if (unitStr.isEmpty() || rebateStr.isEmpty()) {
            Toast.makeText(this, "Fields cannot be empty!", Toast.LENGTH_SHORT).show();
            return;
        }

        int unit = Integer.parseInt(unitStr);
        int rebate = Integer.parseInt(rebateStr);

        if (unit < 1 || unit > 1000) {
            etUnit.setError("Unit must be 1 - 1000 kWh");
            return;
        }
        if (rebate < 0 || rebate > 5) {
            etRebate.setError("Rebate must be 0 - 5%");
            return;
        }

        double totalCharges = MainActivity.calculateTariff(unit);
        double finalCost = totalCharges - (totalCharges * (rebate / 100.0));
        String month = spinnerMonth.getSelectedItem().toString();

        myDb.updateData(billId, month, unit, totalCharges, rebate, finalCost);
        tvCharges.setText(String.format("Total Charges: RM %.2f", totalCharges));
        tvFinalCost.setText(String.format("Final Cost: RM %.2f", finalCost));
        Toast.makeText(this, "Record Updated!", Toast.LENGTH_SHORT).show();
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Record")
                .setMessage("Are you sure you want to delete this bill record?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    myDb.deleteData(billId);
                    Toast.makeText(this, "Record Deleted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("No", null)
                .show();
    }
}